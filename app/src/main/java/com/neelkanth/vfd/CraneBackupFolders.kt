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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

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
        labels.add("☁ CLOUD SYNC / ACCOUNT")
        AlertDialog.Builder(activity).setTitle("HARYVO • CRANE BACKUPS")
            .setItems(labels.toTypedArray()) { _, which ->
                if (which == folders.length()) create()
                else if (which == folders.length() + 1) cloudMenu()
                else open(which, onSaveCurrent)
            }.setNegativeButton("CLOSE", null).show()
    }

    private fun cloudMenu() {
        val auth = FirebaseAuth.getInstance()
        val actions = if (auth.currentUser == null) arrayOf("CREATE CLOUD ACCOUNT", "SIGN IN") else arrayOf("UPLOAD LOCAL BACKUPS TO CLOUD", "DOWNLOAD CLOUD BACKUPS", "SIGN OUT")
        AlertDialog.Builder(activity).setTitle("HARYVO • CLOUD SYNC")
            .setMessage(if (auth.currentUser == null) "Create or sign in with the same email account on every phone." else "Signed in as: " + (auth.currentUser?.email ?: "HARYVO account"))
            .setItems(actions) { _, which ->
                if (auth.currentUser == null) showAuthDialog(which == 0)
                else when (which) {
                    0 -> uploadCloud()
                    1 -> downloadCloud()
                    2 -> { auth.signOut(); Toast.makeText(activity, "Signed out", Toast.LENGTH_SHORT).show() }
                }
            }.setNegativeButton("CLOSE", null).show()
    }

    private fun showAuthDialog(create: Boolean) {
        val box = android.widget.LinearLayout(activity).apply { orientation = android.widget.LinearLayout.VERTICAL; setPadding(36, 12, 36, 4) }
        val email = EditText(activity).apply { hint = "Email address"; inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS; setSingleLine(true) }
        val password = EditText(activity).apply { hint = "Password (minimum 6 characters)"; inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD; setSingleLine(true) }
        box.addView(email); box.addView(password)
        val dialog = AlertDialog.Builder(activity).setTitle(if (create) "CREATE HARYVO CLOUD ACCOUNT" else "SIGN IN TO HARYVO CLOUD")
            .setMessage("Use the same email and password on your other devices.")
            .setView(box).setNegativeButton("CANCEL", null).setPositiveButton(if (create) "CREATE" else "SIGN IN", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val e = email.text.toString().trim()
                val p = password.text.toString()
                if (e.isBlank() || p.length < 6) {
                    Toast.makeText(activity, "Enter a valid email and password (6+ characters)", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                val task = if (create) FirebaseAuth.getInstance().createUserWithEmailAndPassword(e, p) else FirebaseAuth.getInstance().signInWithEmailAndPassword(e, p)
                task.addOnSuccessListener {
                    dialog.dismiss()
                    Toast.makeText(activity, "Cloud account ready. Now choose Upload or Download.", Toast.LENGTH_LONG).show()
                    cloudMenu()
                }.addOnFailureListener { Toast.makeText(activity, it.localizedMessage ?: "Cloud account error", Toast.LENGTH_LONG).show() }
            }
        }
        dialog.show()
    }

    private fun syncIfSignedIn() { if (FirebaseAuth.getInstance().currentUser != null) uploadCloud() }

    private fun uploadCloud() {
        val user = FirebaseAuth.getInstance().currentUser ?: run { Toast.makeText(activity, "Sign in first", Toast.LENGTH_SHORT).show(); return }
        val payload = hashMapOf<String, Any>("foldersJson" to load().toString(), "updatedAt" to FieldValue.serverTimestamp())
        FirebaseFirestore.getInstance().collection("haryvoUsers").document(user.uid).collection("backups").document("craneFolders").set(payload)
            .addOnSuccessListener { Toast.makeText(activity, "Cloud upload successful", Toast.LENGTH_LONG).show() }
            .addOnFailureListener { Toast.makeText(activity, "Upload failed: " + (it.localizedMessage ?: "Check Firestore setup"), Toast.LENGTH_LONG).show() }
    }

    private fun downloadCloud() {
        val user = FirebaseAuth.getInstance().currentUser ?: run { Toast.makeText(activity, "Sign in first", Toast.LENGTH_SHORT).show(); return }
        FirebaseFirestore.getInstance().collection("haryvoUsers").document(user.uid).collection("backups").document("craneFolders").get()
            .addOnSuccessListener { doc ->
                val raw = doc.getString("foldersJson")
                if (raw.isNullOrBlank()) Toast.makeText(activity, "No cloud backup found for this account", Toast.LENGTH_LONG).show()
                else try {
                    save(JSONArray(raw))
                    Toast.makeText(activity, "Cloud backups restored to this phone", Toast.LENGTH_LONG).show()
                } catch (_: Exception) { Toast.makeText(activity, "Cloud backup data could not be read", Toast.LENGTH_LONG).show() }
            }.addOnFailureListener { Toast.makeText(activity, "Download failed: " + (it.localizedMessage ?: "Check Firestore setup"), Toast.LENGTH_LONG).show() }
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
                        syncIfSignedIn()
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
                    syncIfSignedIn()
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