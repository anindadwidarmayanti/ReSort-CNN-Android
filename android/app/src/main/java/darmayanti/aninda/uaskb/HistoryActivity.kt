package darmayanti.aninda.uaskb

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var db: ScanDb
    private lateinit var listView: ListView
    private lateinit var textEmpty: TextView
    private val records = mutableListOf<ScanRecord>()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))

    private val adapter = object : BaseAdapter() {
        override fun getCount() = records.size
        override fun getItem(position: Int) = records[position]
        override fun getItemId(position: Int) = records[position].id

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView
                ?: layoutInflater.inflate(R.layout.item_history, parent, false)
            val r = records[position]
            val guide = GuideData.get(r.label)

            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            view.findViewById<ImageView>(R.id.itemImage)
                .setImageBitmap(BitmapFactory.decodeFile(r.imagePath, opts))
            view.findViewById<TextView>(R.id.itemTitle).text = guide?.title ?: r.label

            val type = view.findViewById<TextView>(R.id.itemType)
            val organic = guide?.type?.startsWith("Organik") == true
            type.text = if (organic) "Organik" else "Anorganik"
            type.setTextColor(Color.parseColor(if (organic) "#2E7D32" else "#1565C0"))

            view.findViewById<TextView>(R.id.itemSub).text =
                "${"%.1f".format(r.confidence * 100)}%  •  ${dateFormat.format(Date(r.timestamp))}"
            return view
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        db = ScanDb(this)
        listView = findViewById(R.id.listHistory)
        textEmpty = findViewById(R.id.textEmpty)
        listView.adapter = adapter
        listView.setOnItemClickListener { _, _, position, _ ->
            val r = records[position]
            startActivity(
                Intent(this, DetailActivity::class.java)
                    .putExtra(DetailActivity.EXTRA_ID, r.id)
                    .putExtra(DetailActivity.EXTRA_LABEL, r.label)
                    .putExtra(DetailActivity.EXTRA_CONF, r.confidence)
                    .putExtra(DetailActivity.EXTRA_PATH, r.imagePath)
                    .putExtra(DetailActivity.EXTRA_TIME, r.timestamp)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        records.clear()
        records.addAll(db.getAll())
        adapter.notifyDataSetChanged()
        textEmpty.visibility = if (records.isEmpty()) View.VISIBLE else View.GONE
    }
}