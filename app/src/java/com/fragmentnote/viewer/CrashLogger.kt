package com.fragmentnote.viewer

import android.content.Context
import android.os.Environment
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashLogger {

    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                val report = buildString {
                    appendLine("TIME: $timestamp")
                    appendLine("THREAD: ${thread.name}")
                    appendLine(sw.toString())
                }

                File(appContext.filesDir, "last_crash.txt").writeText(report)

                val publicDir = File(Environment.getExternalStorageDirectory(), "Download/Hasil_Fragments")
                if (publicDir.exists() || publicDir.mkdirs()) {
                    File(publicDir, "crash_log.txt").writeText(report)
                }
            } catch (_: Throwable) {
            } finally {
                previous?.uncaughtException(thread, throwable)
            }
        }
    }

    fun readLastCrash(context: Context): String? {
        val publicFile = File(Environment.getExternalStorageDirectory(), "Download/Hasil_Fragments/crash_log.txt")
        if (publicFile.exists()) return publicFile.readText()

        val internalFile = File(context.applicationContext.filesDir, "last_crash.txt")
        return if (internalFile.exists()) internalFile.readText() else null
    }
}
