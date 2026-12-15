package darmayanti.aninda.uaskb

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class StatsActivity : AppCompatActivity() {

    private val order = listOf("cardboard", "food_organics", "glass", "metal", "paper", "plastic")
    private val categoryColors = mapOf(
        "cardboard" to "#8D6E63", "food_organics" to "#2E7D32", "glass" to "#0097A7",
        "metal" to "#546E7A", "paper" to "#F9A825", "plastic" to "#1565C0"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)
    }

    override fun onResume() {
        super.onResume()
        val counts = ScanDb(this).countPerLabel()
        val total = counts.values.sum()
        val organik = counts["food_organics"] ?: 0
        val anorganik = total - organik
        val top = counts.maxByOrNull { it.value }

        findViewById<TextView>(R.id.tileTotal).text = total.toString()
        findViewById<TextView>(R.id.tileTop).text =
            if (top != null) GuideData.get(top.key)?.title ?: top.key else "-"
        findViewById<TextView>(R.id.tileOrganic).text =
            if (total > 0) "${organik * 100 / total}%" else "-"
        findViewById<View>(R.id.textEmpty).visibility = if (total == 0) View.VISIBLE else View.GONE

        // Bar komposisi organik vs anorganik
        val radius = 8 * resources.displayMetrics.density
        val viewOrganic = findViewById<View>(R.id.viewOrganic)
        val viewInorganic = findViewById<View>(R.id.viewInorganic)
        val pOrg = if (total > 0) organik * 100f / total else 0f
        viewOrganic.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, pOrg)
        viewInorganic.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 100f - pOrg)
        viewOrganic.background = GradientDrawable().apply {
            cornerRadius = radius; setColor(Color.parseColor("#2E7D32"))
        }
        viewInorganic.background = GradientDrawable().apply {
            cornerRadius = radius; setColor(Color.parseColor("#1565C0"))
        }
        if (total == 0) {
            viewOrganic.visibility = View.GONE
            viewInorganic.visibility = View.GONE
        } else {
            viewOrganic.visibility = View.VISIBLE
            viewInorganic.visibility = View.VISIBLE
        }
        findViewById<TextView>(R.id.textSplit).text =
            "Organik: $organik scan  •  Anorganik: $anorganik scan"

        // Baris per kategori
        val rows = findViewById<LinearLayout>(R.id.layoutRows)
        rows.removeAllViews()
        order.forEach { key ->
            val count = counts[key] ?: 0
            val pct = if (total > 0) count * 100f / total else 0f
            val row = layoutInflater.inflate(R.layout.item_stat_row, rows, false)

            row.findViewById<TextView>(R.id.statName).text = GuideData.get(key)?.title ?: key
            row.findViewById<TextView>(R.id.statCount).text =
                "$count scan  (${"%.0f".format(pct)}%)"

            val fill = row.findViewById<View>(R.id.statFill)
            fill.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, pct)
            fill.background = GradientDrawable().apply {
                cornerRadius = 5 * resources.displayMetrics.density
                setColor(Color.parseColor(categoryColors[key] ?: "#2E7D32"))
            }
            rows.addView(row)
        }
    }
}