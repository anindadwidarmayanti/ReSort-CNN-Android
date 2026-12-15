package darmayanti.aninda.uaskb

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class MainActivity : AppCompatActivity() {

    private val generalTips = listOf(
        "Bilas wadah plastik dan kaleng sebelum dibuang agar mudah didaur ulang.",
        "Simpan kardus dan kertas dalam keadaan kering, karena yang basah sulit didaur ulang.",
        "Sisa makanan bisa diolah menjadi kompos atau pakan maggot.",
        "Pisahkan sampah organik dan anorganik sejak dari rumah.",
        "Botol kaca yang masih utuh bisa dipakai ulang sebelum didaur ulang.",
        "Bawa tas belanja dan botol minum sendiri untuk mengurangi sampah plastik."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        // Paksa tema terang supaya warna selalu konsisten
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<View>(R.id.btnScan).setOnClickListener {
            startActivity(Intent(this, ScanActivity::class.java))
        }
        findViewById<View>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        findViewById<View>(R.id.btnStats).setOnClickListener {
            startActivity(Intent(this, StatsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val counts = ScanDb(this).countPerLabel()
        val total = counts.values.sum()
        findViewById<TextView>(R.id.textTotal).text = "$total scan tersimpan"

        // Tips mengikuti kategori yang paling sering dipindai, atau tips umum kalau belum ada riwayat
        val topGuide = counts.maxByOrNull { it.value }?.key?.let { GuideData.get(it) }
        if (topGuide != null) {
            findViewById<TextView>(R.id.textTipTitle).text =
                "Tips untukmu (paling sering: ${topGuide.title})"
            findViewById<TextView>(R.id.textTip).text = topGuide.tip
        } else {
            findViewById<TextView>(R.id.textTipTitle).text = "Tips hari ini"
            findViewById<TextView>(R.id.textTip).text = generalTips.random()
        }
    }
}