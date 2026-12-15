package darmayanti.aninda.uaskb

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "id"
        const val EXTRA_LABEL = "label"
        const val EXTRA_CONF = "confidence"
        const val EXTRA_PATH = "path"
        const val EXTRA_TIME = "time"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val id = intent.getLongExtra(EXTRA_ID, -1L)
        val label = intent.getStringExtra(EXTRA_LABEL) ?: ""
        val confidence = intent.getFloatExtra(EXTRA_CONF, 0f)
        val path = intent.getStringExtra(EXTRA_PATH) ?: ""
        val time = intent.getLongExtra(EXTRA_TIME, 0L)
        val guide = GuideData.get(label)

        findViewById<ImageView>(R.id.imageDetail).setImageBitmap(BitmapFactory.decodeFile(path))
        findViewById<TextView>(R.id.textLabel).text = guide?.title ?: label
        findViewById<TextView>(R.id.textConfidence).text =
            "Confidence: ${"%.1f".format(confidence * 100)}%"
        findViewById<ProgressBar>(R.id.barConfidence).progress = (confidence * 100).toInt()
        findViewById<TextView>(R.id.textDate).text =
            "Dipindai pada " + SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))
                .format(Date(time))

        if (guide != null) {
            val card = findViewById<View>(R.id.cardGuide)
            GuideBinder.bind(card, guide)
            card.visibility = View.VISIBLE
        }

        findViewById<Button>(R.id.buttonAsk).setOnClickListener {
            startActivity(
                Intent(this, ChatActivity::class.java)
                    .putExtra(ChatActivity.EXTRA_LABEL, label)
                    .putExtra(ChatActivity.EXTRA_CONF, confidence)
            )
        }

        findViewById<Button>(R.id.buttonDelete).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus dari riwayat?")
                .setMessage("Foto dan hasil pemindaian ini akan dihapus.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus") { _, _ ->
                    File(path).delete()
                    ScanDb(this).delete(id)
                    finish()
                }
                .show()
        }
    }
}