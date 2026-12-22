package com.neelkanth.vfd

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.EditText
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CraneBackupFolders(private val activity: Activity) {
    private fun load(): JSONArray {
        val raw = activity.getSharedPreferences("haryvo_crane_backups", Context.MODE_PRIVATE).getString("folders", "[]") ?: "[]"
        return try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
    }
    private fun save(data: JSONArray) {
        activity.getSharedPreferences("haryvo_crane_backups", Context.MODE_PRIVATE).edit().putString("folders", data.toString()).apply()
    }
    fun show(onSaveCurrent: (() -> Pair<String, String>)? = null) {
        val folders = load()
        val labels = (0 until folders.length()).map { i ->
            val f = folders.getJSONObject(i)
            "CRANE SR " + f.optString("sr") + " • " + (f.optJSONArray("backups")?.length() ?: 0) + " backups"
        }.toMutableList()
        labels.add("＋ CREATE NEW CRANE FOLDER")
        AlertDialog.Builder(activity).setTitle("HARYVO • CRANE BACKUPS")
            .setItems(labels.toTypedArray()) { _, which ->
                if (which == folders.length()) create()
                else open(which, onSaveCurrent)
            }.setNegativeButton("CLOSE", null).show()
    }
    private fun create() {
        val input = EditText(activity).apply { hint = "Crane SR Number"; setSingleLine(true); setPadding(32, 20, 32, 20) }
        AlertDialog.Builder(activity).setTitle("NEW CRANE FOLDER")
            .setMessage("Enter the unique crane SR number.")
            .setView(input).setNegativeButton("CANCEL", null)
            .setPositiveButton("CREATE") { _, _ ->
                val sr = input.text.toString().trim()
                if (sr.isBlank()) Toast.makeText(activity, "Enter crane SR number", Toast.LENGTH_SHORT).show()
                else {
                    val all = load()
                    val exists = (0 until all.length()).any { all.getJSONObject(it).optString("sr").equals(sr, true) }
                    if (exists) Toast.makeText(activity, "This SR folder already exists", Toast.LENGTH_SHORT).show()
                    else {
                        all.put(JSONObject().put("sr", sr).put("backups", JSONArray()))
                        save(all)
                        Toast.makeText(activity, "Crane folder created", Toast.LENGTH_SHORT).show()
                        show()
                    }
                }
            }.show()
    }
    private fun open(index: Int, onSaveCurrent: (() -> Pair<String, String>)?) {
        val all = load()
        val folder = all.getJSONObject(index)
        val backups = folder.optJSONArray("backups") ?: JSONArray()
        val labels = (0 until backups.length()).map { i ->
            val b = backups.getJSONObject(i)
            b.optString("model") + " • " + b.optString("date")
        }.toMutableList()
        labels.add("＋ SAVE CURRENT PARAMETERS")
        AlertDialog.Builder(activity).setTitle("CRANE SR: " + folder.optString("sr"))
            .setItems(labels.toTypedArray()) { _, which ->
                if (which == backups.length()) {
                    if (onSaveCurrent == null) return@setItems
                    val data = onSaveCurrent.invoke()
                    backups.put(JSONObject().put("model", data.first).put("date", SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())).put("text", data.second))
                    folder.put("backups", backups)
                    save(all)
                    Toast.makeText(activity, "Backup saved in SR " + folder.optString("sr"), Toast.LENGTH_LONG).show()
                } else {
                    val text = backups.getJSONObject(which).optString("text")
                    AlertDialog.Builder(activity).setTitle(labels[which]).setMessage(text)
                        .setPositiveButton("COPY") { _, _ ->
                            val cm = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("HARYVO crane backup", text))
                            Toast.makeText(activity, "Backup copied", Toast.LENGTH_SHORT).show()
                        }
                        .setNeutralButton("SHARE") { _, _ ->
                            val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
                            activity.startActivity(Intent.createChooser(send, "Share backup"))
                        }.setNegativeButton("CLOSE", null).show()
                }
            }.setNegativeButton("BACK", null).show()
    }
}