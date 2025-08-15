package org.riezki.record.core.data.repository

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.room.withTransaction
import com.sentuh.spres_robin.data.mapper.mimeType
import com.sentuh.spres_robin.data.mapper.sizeInMb
import org.riezki.record.main.utils.FileUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.riezki.record.BuildConfig
import org.riezki.record.core.data.local.db.SenpressDb
import org.riezki.record.core.data.local.entity.LogActivityEntity
import org.riezki.record.core.data.local.entity.VideoFileEntity
import org.riezki.record.core.domain.model.DownloadContentCmsDomain
import org.riezki.record.core.domain.model.FileInfoDomain
import org.riezki.record.core.domain.model.WebSocketDomain
import org.riezki.record.core.domain.repository.SenpressRepository
import java.io.File
import java.io.IOException
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.URL
import javax.inject.Inject
import kotlin.system.measureTimeMillis

/**
 * @author riezky maisyar
 */

class SenpressRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: SenpressDb,
) : SenpressRepository {

    private val downloadManager by lazy {
        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    }

    private var downloadId by mutableLongStateOf(-1L)

    override fun getLogActivity(): Flow<List<LogActivityEntity>> {
        return db.logActivityDao().getAll()
    }

    override suspend fun insertLogActivity(logActivityEntity: LogActivityEntity) {
        db.logActivityDao().upsert(logActivityEntity)
    }

    override suspend fun deleteLogActivity(id: Int) {
        return db.logActivityDao().delete(id)
    }

    override fun downloadAndInstallApk(apkUrl: String, onFinishUpdate: () -> Unit) {
        val fileName = FILENAME_UPDATE
//        val destination = "${Environment.DIRECTORY_DOWNLOADS}/$fileName"

        // Jika file sudah ada, hapus terlebih dahulu
        val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
        if (file.exists()) {
            file.delete()
        }

        // Mengatur DownloadManager untuk mengunduh file APK
        val request = DownloadManager.Request(Uri.parse(apkUrl)).apply {
            setMimeType("application/vnd.android.package-archive")
            setTitle("Mengunduh Pembaruan")
            setDescription("Harap tunggu hingga unduhan selesai.")
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        }
        Log.e(TAG, "downloadAndInstallApk: Download Progress")

        downloadId = downloadManager.enqueue(request)

        // Mendaftarkan BroadcastReceiver untuk memproses instalasi setelah unduhan selesai
        val onComplete = object : BroadcastReceiver() {
            override fun onReceive(ctxt: Context, intent: Intent) {
                val uri = downloadManager.getUriForDownloadedFile(downloadId)
                if (uri != null) {
                    println("uri download apk: $uri")
                    Toast.makeText(context, "Download Finished", Toast.LENGTH_SHORT).show()
                    installApk(uri)
                    Log.e(TAG, "downloadAndInstallApk: Download Finished")
                    onFinishUpdate()
                } else {
                    Toast.makeText(context, "Gagal mengunduh pembaruan", Toast.LENGTH_SHORT).show()
                }
                context.unregisterReceiver(this)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(
                onComplete,
                IntentFilter(
                    DownloadManager.ACTION_DOWNLOAD_COMPLETE
                ),
                Context.RECEIVER_EXPORTED,
            )
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(
                onComplete,
                IntentFilter(
                    DownloadManager.ACTION_DOWNLOAD_COMPLETE
                ),
            )
        }
    }

    private fun installApk(apkUri: Uri) {
        // Menggunakan FileProvider jika dibutuhkan (untuk Android 7.0+)
        val apkFile = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            FILENAME_UPDATE
        )

        if (!apkFile.exists()) {
            Toast.makeText(context, "File APK tidak ditemukan!", Toast.LENGTH_LONG).show()
            return
        }

        val apkUriForInstall = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            apkFile
        )

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        }

        installIntent.setDataAndType(apkUriForInstall, "application/vnd.android.package-archive")
        installIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        installIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        installIntent.putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
        installIntent.data = apkUriForInstall

        try {
            Log.e(TAG, "installApk: Memanggil install apk")
            context.startActivity(installIntent)
            Log.e(TAG, "APK Path: ${apkFile.absolutePath}")
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Gagal membuka file untuk instalasi.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun getAllVideoFiles(): Flow<List<FileInfoDomain>> {
        return db.senpressFileDao().getAllVideoFiles().map { result -> result.map { it.toDomain() } }
    }

    override suspend fun insertVideoFiles(files: List<File>) {
        val fileEntities = files.map { file ->
            VideoFileEntity(
                name = file.name,
                type = file.mimeType(),
                size = file.sizeInMb.toString().take(4) + " Mb",
                path = file.absolutePath,
                lastModified = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    FileUtils.getLastModifiedFile(file)
                } else {
                    FileUtils.getLastModified(file.absolutePath)
                }
            )
        }

        db.withTransaction {
            deleteAllVideoFiles()
            db.senpressFileDao().insertAllVideoFiles(fileEntities)
        }
    }

    override suspend fun deleteAllVideoFiles() = db.senpressFileDao().deleteAll()

    override suspend fun insertDataSocketToEntity(data: WebSocketDomain, idDevice: String) {
        val entity = data.toEntity(idDevice.toInt())
        db.senpressCmsDao().upsertWebSocketEntity(entity)
    }

    override fun getWebSocketEntity(idDevice: String): Flow<WebSocketDomain?> =
        db.senpressCmsDao().getWebSocketEntity(idDevice.toInt()).map { it?.toDomain() }

    override suspend fun insertContentDownloadCms(content: DownloadContentCmsDomain, idDevice: String) {
        try {
            db.senpressCmsDao().upsertDownloadContentCms(content.toEntity(idDevice))
            Log.d(TAG, "insertContentDownloadCms: Success insert content download")
        } catch (e: IOException) {
            e.printStackTrace()
            Log.e(TAG, "insertContentDownloadCms: Failed insert content download")
        }
    }

    override fun getDownloadContentFromLocal(idDevice: String): Flow<DownloadContentCmsDomain?> {
        return db.senpressCmsDao().getContentCmsEntity(idDevice).map { it?.toDomain() }
    }

    override suspend fun checkBandwithDownload(): Double {
            val url = "https://signage.sentuhdigital.id/testing/200kb.jpg" // Replace with any test file URL
            val buffer = ByteArray(1024 * 1024) // 1 MB buffer

            return withContext(Dispatchers.IO) {
                try {
                    val connection = URL(url).openConnection()
                    connection.connect()

                    val inputStream = connection.getInputStream()
                    var totalBytesRead = 0L
                    val elapsedTimeMillis = measureTimeMillis {
                        while (true) {
                            val bytesRead = inputStream.read(buffer)
                            if (bytesRead == -1) break
                            totalBytesRead += bytesRead
                        }
                    }
                    inputStream.close()

                    // Calculate speed in Mbps (megabits per second)
                    val speedMbps = (totalBytesRead * 8.0) / (elapsedTimeMillis / 1000.0) / (1024 * 1024)
                    speedMbps
                } catch (e: Exception) {
                    e.printStackTrace()
                    0.0
                }
            }
    }

    override suspend fun getPublicIpAddress(): String? {
        return withContext(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                val request = Request.Builder()
                    .url("https://api64.ipify.org?format=text")
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    response.body?.string()
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }

    override fun getIpLocalAddress(): String? {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            for (networkInterface in interfaces) {
                val addresses = networkInterface.inetAddresses
                for (address in addresses) {
                    if (!address.isLoopbackAddress && address is Inet4Address) {
                        return address.hostAddress
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    companion object {
        const val TAG = "SenpressRepositoryImpl"
        const val FILENAME_UPDATE = "senpress_update.apk"

        const val TIME_INTERVAL_GET_LOCATION = (3 * 60 * 1000).toLong()
    }
}