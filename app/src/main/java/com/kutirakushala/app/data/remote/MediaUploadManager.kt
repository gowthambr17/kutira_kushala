package com.kutirakushala.app.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

@Singleton
class MediaUploadManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val storage: FirebaseStorage?,
) {
    suspend fun prepareImageUrls(imageUrls: List<String>, folder: String): List<String> {
        return imageUrls.map { uriString ->
            if (!uriString.startsWith("content://") || storage == null) {
                uriString
            } else {
                uploadCompressed(uriString, folder)
            }
        }
    }

    private suspend fun uploadCompressed(uriString: String, folder: String): String {
        val uri = Uri.parse(uriString)
        val stream = ByteArrayOutputStream()
        decodeBitmap(uri).compress(Bitmap.CompressFormat.JPEG, 82, stream)
        val reference = storage!!.reference.child("$folder/${System.currentTimeMillis()}_${uri.lastPathSegment ?: "image"}.jpg")
        reference.putBytes(stream.toByteArray()).await()
        return reference.downloadUrl.await().toString()
    }

    @Suppress("DEPRECATION")
    private fun decodeBitmap(uri: Uri): Bitmap {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    }
}
