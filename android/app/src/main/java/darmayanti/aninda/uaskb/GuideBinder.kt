package darmayanti.aninda.uaskb

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.widget.TextView

object GuideBinder {
    fun bind(root: View, guide: Guide) {
        root.findViewById<TextView>(R.id.textGuideTitle).text = "Kategori: ${guide.title}"
        root.findViewById<TextView>(R.id.textGuideDesc).text = guide.description

        val chip = root.findViewById<TextView>(R.id.textGuideType)
        chip.text = guide.type
        val organic = guide.type.startsWith("Organik")
        chip.backgroundTintList = ColorStateList.valueOf(
            Color.parseColor(if (organic) "#2E7D32" else "#1565C0")
        )

        root.findViewById<TextView>(R.id.textGuideInfo).text =
            "Tempat sampah: ${guide.bin}\nPerkiraan terurai: ${guide.decompose}"

        root.findViewById<TextView>(R.id.textGuideSteps).text =
            guide.steps.mapIndexed { i, s -> "${i + 1}. $s" }.joinToString("\n")

        root.findViewById<TextView>(R.id.textGuideRecycleTitle).text = guide.recycleTitle
        root.findViewById<TextView>(R.id.textGuideRecycle).text =
            guide.recycleSteps.mapIndexed { i, s -> "${i + 1}. $s" }.joinToString("\n")
    }
}