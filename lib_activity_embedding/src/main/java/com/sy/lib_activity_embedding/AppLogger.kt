package com.sy.lib_activity_embedding

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.pm.ApplicationInfo
import android.database.Cursor
import android.net.Uri
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object AppLogger {
    private const val TAG = "AppLogger"
    private const val MAX_FILE_SIZE = 2 * 1024 * 1024
    private const val LOG_DIR_NAME = "logs"

    private lateinit var appContext: Context

    var debugMode: Boolean = false
    var uploader: LogUploader? = null
        set(value) {
            field = value
            if (value != null) {
                schedulePeriodicUpload()
            }
        }

    private var isWorkScheduled = false

    private val logScope = CoroutineScope(Executors.newSingleThreadExecutor().asCoroutineDispatcher() + SupervisorJob())

    fun init(context: Context) {
        if (::appContext.isInitialized) return
        appContext = context.applicationContext

        debugMode = isAppDebug(appContext)

        setupCrashHandler()
        schedulePeriodicUpload()
    }

    private fun isAppDebug(context: Context): Boolean {
        return try {
            val ai: ApplicationInfo = context.packageManager.getApplicationInfo(context.packageName, 0)
            (ai.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun d(tag: String = TAG, msg: String) {
        if (debugMode) Log.d(tag, msg)
        writeToFile("DEBUG/$tag: $msg")
    }

    fun w(tag: String = TAG, msg: String) {
        if (debugMode) Log.w(tag, msg)
        writeToFile("WARN/$tag: $msg")
    }

    fun i(tag: String = TAG, msg: String) {
        if (debugMode) Log.i(tag, msg)
        writeToFile("INFO/$tag: $msg")
    }

    fun e(tag: String = TAG, msg: String, throwable: Throwable? = null) {
        if (debugMode) Log.e(tag, msg, throwable)
        writeToFile("ERROR/$tag: $msg ${throwable?.stackTraceToString().orEmpty()}")
    }

    private fun writeToFile(log: String) {
        if (!::appContext.isInitialized) return
        logScope.launch {
            val logFile = getTodayLogFile()
            if (logFile.exists() && logFile.length() > MAX_FILE_SIZE) {
                logFile.writeText("")
            }
            logFile.appendText("${now()} - $log\n")
        }
    }

    private fun now(): String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    private fun getTodayLogFile(): File {
        val logDir = File(appContext.filesDir, LOG_DIR_NAME)
        if (!logDir.exists()) logDir.mkdirs()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return File(logDir, "$today.log")
    }

    fun getRecentLogFiles(days: Int = 3): List<File> {
        val logDir = File(appContext.filesDir, LOG_DIR_NAME)
        if (!logDir.exists()) return emptyList()
        return logDir.listFiles()
            ?.sortedByDescending { it.name }
            ?.take(days)
            ?: emptyList()
    }

    private fun zipRecentLogs(days: Int = 3): File? {
        val filesToZip = getRecentLogFiles(days)
        if (filesToZip.isEmpty()) return null

        val zipDir = File(appContext.filesDir, "logs_zip")
        if (!zipDir.exists()) zipDir.mkdirs()

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val zipFile = File(zipDir, "logs_$timestamp.zip")

        ZipOutputStream(FileOutputStream(zipFile)).use { zipOut ->
            for (file in filesToZip) {
                if (!file.exists()) continue
                file.inputStream().use { fis ->
                    val entry = ZipEntry(file.name)
                    zipOut.putNextEntry(entry)
                    fis.copyTo(zipOut)
                    zipOut.closeEntry()
                }
            }
        }
        return zipFile
    }

    suspend fun uploadLogs(days: Int = 3): Boolean = withContext(Dispatchers.IO) {
        val zipFile = zipRecentLogs(days) ?: return@withContext false
        val uploaderImpl = uploader ?: return@withContext false

        return@withContext try {
            val success = uploaderImpl.upload(zipFile)
            if (success) {
                zipFile.delete()
                getRecentLogFiles(days).forEach { it.writeText("") }
            }
            success
        } catch (e: Exception) {
            Log.e(TAG, "日志上传失败", e)
            false
        }
    }

    private fun schedulePeriodicUpload() {
        if (!::appContext.isInitialized || isWorkScheduled) return
        isWorkScheduled = true

        val request = PeriodicWorkRequestBuilder<LogUploadWorker>(6, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(appContext).enqueueUniquePeriodicWork("LogUploadWork", ExistingPeriodicWorkPolicy.KEEP, request)
    }

    private fun setupCrashHandler() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            e(TAG, "Uncaught Exception in thread ${t.name}", e)
            if (::appContext.isInitialized) {
                val request = OneTimeWorkRequestBuilder<LogUploadWorker>().build()
                WorkManager.getInstance(appContext).enqueue(request)
            }
            defaultHandler?.uncaughtException(t, e)
        }
    }
}

fun interface LogUploader {
    suspend fun upload(file: File): Boolean
}

class AppLoggerInitProvider : ContentProvider() {

    override fun onCreate(): Boolean {
        context?.let { AppLogger.init(it) }
        return true
    }

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}

class LogUploadWorker(appContext: Context, workerParams: WorkerParameters) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val success = AppLogger.uploadLogs()
        return if (success) Result.success() else Result.retry()
    }
}