package darmayanti.aninda.uaskb

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream

class ScanActivity : AppCompatActivity() {

    companion object {
        const val CONFIDENCE_THRESHOLD = 0.60f
    }

    private lateinit var classifier: WasteClassifier
    private lateinit var db: ScanDb
    private lateinit var layoutEmpty: View
    private lateinit var layoutResult: View
    private lateinit var imagePreview: ImageView
    private lateinit var textLabel: TextView
    private lateinit var textConfidence: TextView
    private lateinit var barConfidence: ProgressBar
    private lateinit var textWarning: TextView
    private lateinit var rowActions: View
    private lateinit var buttonSave: Button
    private lateinit var buttonShare: Button
    private lateinit var buttonAsk: Button
    private lateinit var cardGuide: View
    private var cameraUri: Uri? = null

    // Hasil scan terakhir (dipakai tombol Simpan, Bagikan, dan Tanya AI)
    private var currentBitmap: Bitmap? = null
    private var currentLabel: String? = null
    private var currentConfidence = 0f

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) handleImage(uri) }

    private val takePicture = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) cameraUri?.let { handleImage(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan)

        classifier = WasteClassifier(this)
        db = ScanDb(this)
        layoutEmpty = findViewById(R.id.layoutEmpty)
        layoutResult = findViewById(R.id.layoutResult)
        imagePreview = findViewById(R.id.imagePreview)
        textLabel = findViewById(R.id.textLabel)
        textConfidence = findViewById(R.id.textConfidence)
        barConfidence = findViewById(R.id.barConfidence)
        textWarning = findViewById(R.id.textWarning)
        rowActions = findViewById(R.id.rowActions)
        buttonSave = findViewById(R.id.buttonSave)
        buttonShare = findViewById(R.id.buttonShare)
        buttonAsk = findViewById(R.id.buttonAsk)
        cardGuide = findViewById(R.id.cardGuide)

        findViewById<Button>(R.id.buttonGallery).setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        findViewById<Button>(R.id.buttonCamera).setOnClickListener {
            val file = File(cacheDir, "scan_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            cameraUri = uri
            takePicture.launch(uri)
        }
        buttonSave.setOnClickListener { saveScan() }
        buttonShare.setOnClickListener { shareResult() }
        buttonAsk.setOnClickListener {
            startActivity(
                Intent(this, ChatActivity::class.java)
                    .putExtra(ChatActivity.EXTRA_LABEL, currentLabel)
                    .putExtra(ChatActivity.EXTRA_CONF, currentConfidence)
            )
        }
    }

    private fun handleImage(uri: Uri) {
        val bitmap = loadBitmap(uri)
        if (bitmap == null) {
            Toast.makeText(this, "Gagal membuka gambar", Toast.LENGTH_SHORT).show()
            return
        }
        layoutEmpty.visibility = View.GONE
        layoutResult.visibility = View.VISIBLE
        imagePreview.setImageBitmap(bitmap)

        val (label, confidence) = classifier.classify(bitmap)
        val guide = GuideData.get(label)

        currentBitmap = bitmap
        currentLabel = label
        currentConfidence = confidence

        textLabel.text = guide?.title ?: label
        textConfidence.text = "Confidence: ${"%.1f".format(confidence * 100)}%"
        barConfidence.progress = (confidence * 100).toInt()

        if (confidence < CONFIDENCE_THRESHOLD) {
            barConfidence.progressTintList = ColorStateList.valueOf(Color.parseColor("#C62828"))
            textWarning.text = "Hasil kurang meyakinkan. Coba foto ulang dengan " +
                    "pencahayaan lebih baik dan satu objek saja."
            textWarning.visibility = View.VISIBLE
            cardGuide.visibility = View.GONE
            rowActions.visibility = View.GONE
            buttonAsk.visibility = View.GONE
        } else {
            barConfidence.progressTintList = ColorStateList.valueOf(Color.parseColor("#2E7D32"))
            textWarning.visibility = View.GONE
            rowActions.visibility = View.VISIBLE
            buttonAsk.visibility = View.VISIBLE
            buttonSave.isEnabled = true
            buttonSave.text = "Simpan ke riwayat"

            if (guide != null) {
                GuideBinder.bind(cardGuide, guide)
                cardGuide.visibility = View.VISIBLE
            }
        }
    }

    private fun saveScan() {
        val bmp = currentBitmap ?: return
        val label = currentLabel ?: return

        // Kecilkan foto (maks. 800 px) agar hemat penyimpanan
        val maxSide = maxOf(bmp.width, bmp.height)
        val scaled = if (maxSide > 800) {
            val ratio = 800f / maxSide
            Bitmap.createScaledBitmap(
                bmp, (bmp.width * ratio).toInt(), (bmp.height * ratio).toInt(), true
            )
        } else bmp

        val now = System.currentTimeMillis()
        val file = File(filesDir, "scan_$now.jpg")
        FileOutputStream(file).use { scaled.compress(Bitmap.CompressFormat.JPEG, 85, it) }

        db.insert(label, currentConfidence, file.absolutePath, now)
        buttonSave.isEnabled = false
        buttonSave.text = "Tersimpan"
        Toast.makeText(this, "Disimpan ke riwayat", Toast.LENGTH_SHORT).show()
    }

    private fun shareResult() {
        val label = currentLabel ?: return
        val guide = GuideData.get(label) ?: return
        val text = "Hasil ReSort: ${guide.title} " +
                "(${"%.1f".format(currentConfidence * 100)}%)\n" +
                "Jenis: ${guide.type}\n" +
                "Tempat sampah: ${guide.bin}\n" +
                "Langkah:\n" +
                guide.recycleSteps.mapIndexed { i, s -> "${i + 1}. $s" }.joinToString("\n")
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Bagikan hasil"))
    }

    // Decode gambar (dikecilkan) lalu putar sesuai data EXIF supaya tidak miring
    private fun loadBitmap(uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > 2000 || bounds.outHeight / sample > 2000) sample *= 2

        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        } ?: return null

        val orientation = contentResolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bmp
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
    }
}