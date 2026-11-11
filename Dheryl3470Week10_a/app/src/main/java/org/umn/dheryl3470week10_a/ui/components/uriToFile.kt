package org.umn.dheryl3470week10_a.ui.components

import android.content.Context
import android.net.Uri
import java.io.File

fun uriToFile(
    context: Context,
    uri: Uri
): File {

    val file = File(
        context.cacheDir,
        "product_${System.currentTimeMillis()}.jpg"
    )

    context.contentResolver.openInputStream(uri).use { input ->

        requireNotNull(input) {
            "Unable to read the image"
        }

        file.outputStream().use { output ->
            input.copyTo(output)
        }
    }
    return file
}