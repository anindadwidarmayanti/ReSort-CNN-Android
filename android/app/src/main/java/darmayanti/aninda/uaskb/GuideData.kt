package darmayanti.aninda.uaskb

data class Guide(
    val title: String,
    val description: String,
    val type: String,            // Organik / Anorganik
    val bin: String,             // warna tempat sampah
    val decompose: String,       // perkiraan waktu terurai
    val steps: List<String>,     // persiapan sebelum dibuang
    val recycleTitle: String,    // judul bagian langkah pengelolaan
    val recycleSteps: List<String>,
    val tip: String              // dipakai di Beranda
)

object GuideData {

    private val guides = mapOf(
        "cardboard" to Guide(
            title = "Kardus",
            description = "Kemasan berbahan serat kertas tebal, seperti kotak paket dan dus makanan.",
            type = "Anorganik (dapat didaur ulang)",
            bin = "Kuning (anorganik / daur ulang)",
            decompose = "Sekitar 2-3 bulan",
            steps = listOf(
                "Lepaskan lakban dan stiker plastik jika memungkinkan.",
                "Jaga tetap kering dan jauhkan dari sampah basah.",
                "Pisahkan dari sampah organik."
            ),
            recycleTitle = "Langkah daur ulang",
            recycleSteps = listOf(
                "Kumpulkan kardus yang kering dan bersih di satu tempat.",
                "Lepas lakban, stiker, dan plastik pembungkus.",
                "Ratakan atau lipat kardus, lalu ikat agar rapi.",
                "Setor ke bank sampah atau pengepul kertas.",
                "Kardus yang masih bagus bisa dipakai ulang sebagai wadah penyimpanan atau bahan kerajinan."
            ),
            tip = "Kardus yang basah atau berminyak sulit didaur ulang, jadi simpan dalam keadaan kering."
        ),
        "food_organics" to Guide(
            title = "Sisa Makanan",
            description = "Sampah organik yang mudah membusuk, seperti sisa nasi, kulit buah, dan sayuran.",
            type = "Organik",
            bin = "Hijau (organik)",
            decompose = "Sekitar 2-4 minggu",
            steps = listOf(
                "Pisahkan dari plastik dan kemasan.",
                "Tiriskan kelebihan air.",
                "Simpan di wadah tertutup agar tidak berbau."
            ),
            recycleTitle = "Langkah pengolahan",
            recycleSteps = listOf(
                "Pisahkan dari plastik, tulang besar, dan sisa yang terlalu berminyak.",
                "Cacah kecil-kecil agar lebih cepat terurai.",
                "Campur dengan bahan kering (daun kering atau serbuk kayu) di wadah kompos.",
                "Aduk beberapa hari sekali dan jaga tetap lembap, tidak becek.",
                "Kompos matang dalam kurang lebih 1-2 bulan. Alternatifnya lubang biopori atau pakan maggot."
            ),
            tip = "Sisa makanan yang dikomposkan bisa menjadi pupuk untuk tanaman di rumah."
        ),
        "glass" to Guide(
            title = "Kaca",
            description = "Botol, toples, dan wadah berbahan kaca.",
            type = "Anorganik (dapat didaur ulang)",
            bin = "Kuning (anorganik / daur ulang)",
            decompose = "Sangat lama, bisa ribuan tahun (perkiraan)",
            steps = listOf(
                "Kosongkan isinya dan bilas hingga bersih.",
                "Lepaskan tutup logam atau plastik.",
                "Jika pecah, bungkus dengan kertas tebal agar aman."
            ),
            recycleTitle = "Langkah daur ulang",
            recycleSteps = listOf(
                "Kosongkan dan bilas hingga bersih.",
                "Lepas tutup dan label jika mudah.",
                "Kumpulkan, pisahkan menurut warna (bening, hijau, cokelat) bila pengepul meminta.",
                "Setor ke bank sampah atau pengepul kaca.",
                "Botol atau toples yang utuh bisa dipakai ulang sebagai wadah atau vas."
            ),
            tip = "Kaca bisa didaur ulang berkali-kali tanpa menurunkan kualitasnya."
        ),
        "metal" to Guide(
            title = "Logam",
            description = "Kaleng minuman, kaleng makanan, dan benda logam lainnya.",
            type = "Anorganik (dapat didaur ulang)",
            bin = "Kuning (anorganik / daur ulang)",
            decompose = "Puluhan hingga ratusan tahun (perkiraan)",
            steps = listOf(
                "Kosongkan isinya dan bilas.",
                "Hati-hati dengan tepi yang tajam.",
                "Pisahkan dari sampah organik."
            ),
            recycleTitle = "Langkah daur ulang",
            recycleSteps = listOf(
                "Kosongkan dan bilas kaleng.",
                "Pisahkan jenisnya jika bisa: aluminium (ringan, tidak menempel magnet) dan besi (menempel magnet).",
                "Kumpulkan di wadah tertutup agar aman dari tepi tajam.",
                "Setor ke bank sampah atau pengepul logam.",
                "Kaleng yang masih utuh bisa dijadikan pot kecil atau tempat pensil."
            ),
            tip = "Logam seperti aluminium bisa didaur ulang berulang kali dan hemat energi dibanding membuat bahan baru."
        ),
        "paper" to Guide(
            title = "Kertas",
            description = "Koran, kertas HVS, buku bekas, dan kertas bungkus.",
            type = "Anorganik (dapat didaur ulang)",
            bin = "Kuning (anorganik / daur ulang)",
            decompose = "Beberapa minggu hingga beberapa bulan",
            steps = listOf(
                "Jaga tetap kering dan bersih.",
                "Pisahkan kertas yang berminyak atau basah.",
                "Lepaskan staples atau klip jika mudah."
            ),
            recycleTitle = "Langkah daur ulang",
            recycleSteps = listOf(
                "Pisahkan kertas bersih dan kering dari yang berminyak atau berlapis plastik.",
                "Lepas staples, klip, dan sampul plastik.",
                "Tumpuk rapi lalu ikat.",
                "Setor ke bank sampah atau pengepul kertas.",
                "Kertas yang masih kosong di satu sisi bisa dipakai lagi sebagai kertas coretan."
            ),
            tip = "Kertas bekas yang bersih dan kering punya nilai jual di pengepul."
        ),
        "plastic" to Guide(
            title = "Plastik",
            description = "Botol, gelas, kantong, dan kemasan berbahan plastik.",
            type = "Anorganik (dapat didaur ulang)",
            bin = "Kuning (anorganik / daur ulang)",
            decompose = "Puluhan hingga ratusan tahun (perkiraan)",
            steps = listOf(
                "Kosongkan sisa cairan dalam wadah.",
                "Bilas jika kotor.",
                "Pisahkan dari sampah organik."
            ),
            recycleTitle = "Langkah daur ulang",
            recycleSteps = listOf(
                "Kosongkan dan bilas hingga bersih.",
                "Lepas tutup dan label jika mudah. Pisahkan menurut kode segitiga 1-7 bila memungkinkan.",
                "Keringkan, lalu pipihkan botol agar hemat tempat.",
                "Setor ke bank sampah atau fasilitas daur ulang yang menerima jenis plastik tersebut.",
                "Plastik tipis atau kemasan berlapis tidak selalu diterima, jadi tanyakan dulu ke pengepul."
            ),
            tip = "Cek kode segitiga di dasar kemasan. Botol minuman (kode 1) umumnya paling mudah didaur ulang."
        )
    )

    fun get(label: String): Guide? = guides[label]
}