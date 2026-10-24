package com.ceylonexplorer.tourism.core.camera

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CameraUtils {

    fun createTempImageUri(context: Context): Pair<File, Uri> {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = File(context.cacheDir, "images").apply {
            if (!exists()) mkdirs()
        }

        val tempFile = File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )

        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(
            context,
            authority,
            tempFile
        )

        return Pair(tempFile, uri)
    }
}
