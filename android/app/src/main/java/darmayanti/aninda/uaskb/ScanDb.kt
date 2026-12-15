package darmayanti.aninda.uaskb

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class ScanRecord(
    val id: Long,
    val label: String,
    val confidence: Float,
    val imagePath: String,
    val timestamp: Long
)

class ScanDb(context: Context) : SQLiteOpenHelper(context, "resort.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE scans (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "label TEXT NOT NULL, " +
                    "confidence REAL NOT NULL, " +
                    "image_path TEXT NOT NULL, " +
                    "timestamp INTEGER NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS scans")
        onCreate(db)
    }

    fun insert(label: String, confidence: Float, imagePath: String, timestamp: Long) {
        val values = ContentValues().apply {
            put("label", label)
            put("confidence", confidence)
            put("image_path", imagePath)
            put("timestamp", timestamp)
        }
        writableDatabase.insert("scans", null, values)
    }

    fun getAll(): List<ScanRecord> {
        val list = mutableListOf<ScanRecord>()
        readableDatabase.rawQuery(
            "SELECT id, label, confidence, image_path, timestamp " +
                    "FROM scans ORDER BY timestamp DESC", null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    ScanRecord(
                        c.getLong(0), c.getString(1), c.getFloat(2),
                        c.getString(3), c.getLong(4)
                    )
                )
            }
        }
        return list
    }

    fun delete(id: Long) {
        writableDatabase.delete("scans", "id = ?", arrayOf(id.toString()))
    }

    // Untuk halaman statistik nanti (tahap 5E)
    fun countPerLabel(): Map<String, Int> {
        val map = linkedMapOf<String, Int>()
        readableDatabase.rawQuery(
            "SELECT label, COUNT(*) FROM scans GROUP BY label", null
        ).use { c ->
            while (c.moveToNext()) map[c.getString(0)] = c.getInt(1)
        }
        return map
    }
}