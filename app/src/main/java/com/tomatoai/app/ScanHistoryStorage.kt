package com.tomatoai.app

import android.content.Context
import android.graphics.Bitmap
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class ScanHistoryStorage(private val context: Context) {

    companion object {
        private const val MAX_SCANS = 100
    }

    private val prefs = context.getSharedPreferences(
        "tomato_scan_history",
        Context.MODE_PRIVATE
    )

    private val thumbsDir = File(context.filesDir, "scan_thumbs")

    fun saveScan(scan: ScanHistory, thumbnail: Bitmap? = null) {
        val path = thumbnail?.let { saveThumbnail(scan.id, it) }
        val toSave = if (path != null) scan.copy(thumbnailPath = path) else scan

        val scans = getScans().toMutableList()
        scans.add(0, toSave)

        while (scans.size > MAX_SCANS) {
            deleteThumbnail(scans.removeAt(scans.lastIndex))
        }

        write(scans)
    }

    fun deleteScan(id: Long) {
        val scans = getScans().toMutableList()
        scans.filter { it.id == id }.forEach { deleteThumbnail(it) }
        scans.removeAll { it.id == id }
        write(scans)
    }

    fun getScans(): List<ScanHistory> {
        val json = prefs.getString("scans", "[]") ?: "[]"
        val result = mutableListOf<ScanHistory>()

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)

                val diseases = mutableMapOf<Int, Int>()
                obj.optJSONObject("diseases")?.let { d ->
                    d.keys().forEach { key ->
                        key.toIntOrNull()?.let { diseases[it] = d.optInt(key) }
                    }
                }

                val thumb = if (obj.has("thumbnailPath") &&
                    !obj.isNull("thumbnailPath")
                ) obj.getString("thumbnailPath") else null

                result.add(
                    ScanHistory(
                        id = obj.getLong("id"),
                        date = obj.getString("date"),
                        time = obj.getString("time"),
                        healthyCount = obj.getInt("healthyCount"),
                        sickCount = obj.getInt("sickCount"),
                        totalCount = obj.getInt("totalCount"),
                        diseases = diseases,
                        source = obj.optString(
                            "source",
                            ScanHistory.SOURCE_CAMERA
                        ),
                        thumbnailPath = thumb
                    )
                )
            }
        } catch (e: Exception) {
            // Return whatever could be read instead of crashing the screen.
        }

        return result
    }

    fun clearHistory() {
        thumbsDir.deleteRecursively()
        prefs.edit().remove("scans").apply()
    }

    private fun write(scans: List<ScanHistory>) {
        val array = JSONArray()

        scans.forEach { item ->
            val diseases = JSONObject()
            item.diseases.forEach { (classId, count) ->
                diseases.put(classId.toString(), count)
            }

            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("date", item.date)
                    put("time", item.time)
                    put("healthyCount", item.healthyCount)
                    put("sickCount", item.sickCount)
                    put("totalCount", item.totalCount)
                    put("diseases", diseases)
                    put("source", item.source)
                    if (item.thumbnailPath != null) {
                        put("thumbnailPath", item.thumbnailPath)
                    }
                }
            )
        }

        prefs.edit().putString("scans", array.toString()).apply()
    }

    private fun saveThumbnail(id: Long, bitmap: Bitmap): String? {
        return try {
            thumbsDir.mkdirs()
            val file = File(thumbsDir, "$id.jpg")
            FileOutputStream(file).use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, it)
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    private fun deleteThumbnail(scan: ScanHistory) {
        scan.thumbnailPath?.let { File(it).delete() }
    }
}
