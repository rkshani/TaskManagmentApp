package com.shani.taskmanagmentapp.data.remote

import android.content.ContentResolver
import android.net.Uri
import com.shani.taskmanagmentapp.data.remote.api.StorageApiService
import com.shani.taskmanagmentapp.utils.Constants
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import javax.inject.Inject

class ImageUploader @Inject constructor(
    private val storageApi: StorageApiService
) {
    suspend fun uploadImage(
        contentResolver: ContentResolver,
        uri: Uri
    ): String {
        val mime = contentResolver.getType(uri) ?: "image/*"
        val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw Exception("Unable to read image")

        val ext = when (mime) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }

        val fileName = "${UUID.randomUUID()}.$ext"
        val bucket = "task-images"
        val path = fileName

        val body = bytes.toRequestBody(mime.toMediaTypeOrNull())

        val res = storageApi.upload(
            bucket = bucket,
            path = path,
            body = body,
            contentType = mime
        )

        if (!res.isSuccessful) {
            throw Exception("Image upload failed: ${res.code()}")
        }

        return "${Constants.SUPABASE_URL}storage/v1/object/public/$bucket/$path"
    }
}
