package org.riezki.record.main.utils

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import java.io.File
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * @author riezky maisyar
 */

@Composable
fun rememberFileResource(nameFile: String) : File? {
    val fileResource = File(FileUtils.dirResource, nameFile)
    return if (fileResource.exists()) rememberSaveable { fileResource } else null
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun String.convertFromTimeToSeconds(): Int {
    val formatter = DateTimeFormatter.ofPattern("mm:ss")
    val time = LocalTime.parse(this, formatter)
    return remember(this) { time.minute * 60 + time.second }
}