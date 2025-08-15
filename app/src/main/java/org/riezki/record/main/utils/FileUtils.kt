package org.riezki.record.main.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.graphics.createBitmap
import com.sentuh.spres_robin.data.mapper.mimeType
import com.sentuh.spres_robin.data.mapper.sizeInMb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.riezki.record.core.domain.model.FileInfoDomain
import java.io.File
import java.nio.file.Files
import kotlin.system.exitProcess
import androidx.core.net.toUri

object FileUtils {

    private val baseRoot: File =
        Environment.getExternalStorageDirectory() // File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SentuhOS")
    val dirSentuhOsFolder =
        baseRoot.absolutePath + File.separator + Environment.DIRECTORY_DOWNLOADS + File.separator + "SentuhOS"

    val dirResource = dirSentuhOsFolder + File.separator + "Resource"
    val dirViews = dirSentuhOsFolder + File.separator + "Views"
    val dirConfig = dirSentuhOsFolder + File.separator + "Config"
    val dirSystem = dirSentuhOsFolder + File.separator + "System"
    val dirGps = dirSentuhOsFolder + File.separator + "Gps"

    const val SENTUH_FOLDER = "SentuhRecorder"

    fun getFilesInDirectory(directory: File): List<File> {
        if (!directory.exists() || !directory.isDirectory) {
            return emptyList()
        }

        return directory.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
    }
    
    fun getTotalFilesInDirectory(directory: File): Int {
        if (!directory.exists() || !directory.isDirectory) {
            return 0
        }
        
        return directory.listFiles()?.size ?: 0
    }

    /**
     * Get total size of all files inside a directory in Megabytes (MB).
     * @param directory The target directory.
     * @param includeSubDirs Whether to include sizes from sub-directories recursively. Default true.
     * @return Total size in MB as Double. Returns 0.0 if directory doesn't exist or is not a directory.
     */
    fun getTotalSizeInDirectoryMb(directory: File, includeSubDirs: Boolean = true): Double {
        if (!directory.exists() || !directory.isDirectory) return 0.0

        fun sumBytes(dir: File): Long {
            val files = dir.listFiles() ?: return 0L
            var total = 0L
            for (f in files) {
                total += if (f.isFile) {
                    f.length()
                } else if (f.isDirectory && includeSubDirs) {
                    sumBytes(f)
                } else {
                    0L
                }
            }
            return total
        }

        val totalBytes = sumBytes(directory)
        return totalBytes / (1024.0 * 1024.0)
    }

    fun openOtherAppAndCloseCurrent(context: Context, targetPackage: String) {
        try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(targetPackage)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
            } else {
                // Jika aplikasi target tidak terinstall
                val playStoreIntent = Intent(Intent.ACTION_VIEW).apply {
                    data = "market://details?id=$targetPackage".toUri()
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(playStoreIntent)
            }

            // 2️⃣ Clear & tutup aplikasi kita
            if (context is Activity) {
                context.finishAffinity() // Menutup semua activity
            }
            exitProcess(0) // Kill proses aplikasi
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val dirSentuhRecorder = File(
        Environment.getExternalStorageDirectory().absolutePath + File.separator +
                Environment.DIRECTORY_MOVIES + File.separator + SENTUH_FOLDER
    )

    fun getLastModifiedFile(file: File): Long {
        return Files.getLastModifiedTime(file.toPath()).toMillis()
    }

    fun getLastModified(path: String): Long {

        val directory = File(path)
        val dirTS = directory.lastModified()

        val listFilesAndSubDirs = directory.listFiles()
        if (listFilesAndSubDirs?.isEmpty() == true){
            return dirTS
        }

        listFilesAndSubDirs?.let {
            for (file in listFilesAndSubDirs) {
                val itemTS = if (file.isDirectory) {
                    getLastModified(file.path)
                } else {
                    file.lastModified()
                }

                if (itemTS > dirTS){
                    return itemTS
                }
            }
        }

        return dirTS
    }

    private fun getFilesInDirectoryAfterMapping(directory: File): List<FileInfoDomain> {
        return getFilesInDirectory(dirSentuhRecorder).map {
            FileInfoDomain(
                name = it.name,
                path = it.path,
                size = it.sizeInMb.toString(),
                type = it.mimeType(),
                lastModified = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    getLastModifiedFile(it)
                } else {
                    getLastModified(it.absolutePath)
                },
            )
        }
    }

    /**
     * Creates a bitmap thumbnail from video uri of the scheme type content://
     */
    suspend fun createVideoThumb(context: Context, uri: Uri): Bitmap? {
        return try {
            withContext(Dispatchers.IO) {
                val mediaMetadataRetriever = MediaMetadataRetriever()
                mediaMetadataRetriever.setDataSource(context, uri)
                mediaMetadataRetriever.frameAtTime
            }
        } catch (ex: Exception) {
            withContext(Dispatchers.Main) {
                /*Toast
                    .makeText(context, "Gagal memuat thumbnail video", Toast.LENGTH_SHORT)
                    .show()*/
            }
            createBitmap(1, 1)
        }
    }

    suspend fun initInternalStorageSentuhFolder() = withContext(Dispatchers.IO) {
        val file = File(dirSentuhOsFolder)
        if (!file.exists()) {
            file.mkdirs()
        }

        val fileResource = File(dirResource)
        if (!fileResource.exists()) {
            fileResource.mkdirs()
        }

        val fileViews = File(dirViews)
        if (!fileViews.exists()) {
            fileViews.mkdirs()
        }

        val fileConfig = File(dirConfig)
        if (!fileConfig.exists()) {
            fileConfig.mkdirs()
        }

        val fileSystem = File(dirSystem)
        if (!fileSystem.exists()) {
            fileSystem.mkdirs()
        }

        val fileGps = File(dirGps)
        if (!fileGps.exists()) {
            fileGps.mkdirs()
        }
    }
}