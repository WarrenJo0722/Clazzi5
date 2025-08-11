package com.example.clazzi5.util

import android.content.Context
import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseStorageHelper {

    private val storageRef = FirebaseStorage.getInstance().reference

    suspend fun uploadImageAndGetUrl(context: Context, imageUri: Uri): String {
        val imageRef = storageRef.child("images/${UUID.randomUUID()}.jpg")

        val inputStream = context.contentResolver.openInputStream(imageUri)
            ?: throw IllegalArgumentException("Invalid imageUri")

        // 업로드 수행
        imageRef.putStream(inputStream).await()

        // 업로드 후 다운로드 URL 반환
        return imageRef.downloadUrl.await().toString()
    }
}