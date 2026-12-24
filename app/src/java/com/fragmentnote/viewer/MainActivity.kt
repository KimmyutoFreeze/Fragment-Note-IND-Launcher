package com.fragmentnote.viewer

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashLogger.install(this)

        val lastCrash = CrashLogger.readLastCrash(this)
        if (!lastCrash.isNullOrBlank()) {
            AlertDialog.Builder(this)
                .setTitle("Log Crash Terakhir")
                .setMessage(lastCrash)
                .setCancelable(false)
                .setPositiveButton("Hapus & Lanjut") { _, _ ->
                    clearCrashLogs()
                    continueNormalFlow()
                }
                .setNegativeButton("Tutup") { _, _ -> finish() }
                .show()
            return
        }

        continueNormalFlow()
    }

    private fun continueNormalFlow() {
        recycler = RecyclerView(this).apply {
            layoutManager = GridLayoutManager(this@MainActivity, 3)
        }
        setContentView(recycler)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
            return
        }

        loadFragments()
    }

    private fun clearCrashLogs() {
        File(applicationContext.filesDir, "last_crash.txt").delete()
        File(Environment.getExternalStorageDirectory(), "Download/Hasil_Fragments/crash_log.txt").delete()
    }

    override fun onResume() {
        super.onResume()
        if (CrashLogger.readLastCrash(this) != null) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager()) {
            loadFragments()
        }
    }

    private fun loadFragments() {
        val baseDir = File("/storage/emulated/0/Download/Hasil_Fragments")
        val targetDir = listOf("00_Retina", "00_3GS")
            .map { File(baseDir, it) }
            .firstOrNull { it.exists() && it.isDirectory }

        if (targetDir == null) {
            Toast.makeText(this, "Folder 00_Retina / 00_3GS tidak ditemukan", Toast.LENGTH_LONG).show()
            return
        }

        val files = targetDir.listFiles { f ->
            f.isFile && isDecodableImage(f)
        }?.sortedBy { it.name.lowercase() } ?: emptyList()

        recycler.adapter = ImageGridAdapter(files) { file ->
            startActivity(
                Intent(this, ImageViewerActivity::class.java)
                    .putExtra("path", file.absolutePath)
            )
        }
    }

    private fun isDecodableImage(file: File): Boolean {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, opts)
        return opts.outWidth > 0 && opts.outHeight > 0
    }
}
