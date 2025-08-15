package org.riezki.record.core.data.http_share

import android.content.Context
import fi.iki.elonen.NanoHTTPD
import java.io.File
import java.io.FileInputStream
import java.io.IOException

/**
 * @author riezky maisyar
 */

class FileHttpServer(
    private val context: Context,
    private val port: Int,
    private val pathFile: String
) : NanoHTTPD(port) {

    override fun serve(session: IHTTPSession?): Response {
        val file = File(pathFile)
        println("FileHttpServer: pathFile: $pathFile")
        return if (file.exists()) {
            try {
                val filename = file.name
                val fileInputStream = FileInputStream(file)
                val response = newChunkedResponse(Response.Status.OK, "application/octet-stream", fileInputStream)
                response.addHeader("Content-Disposition", "attachment; filename=$filename")

                response
            } catch (e: IOException) {
                newFixedLengthResponse(Response.Status.INTERNAL_ERROR, MIME_PLAINTEXT, "Internal Server Error")
            }
        } else {
            newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "File Not Found")
        }
    }
}