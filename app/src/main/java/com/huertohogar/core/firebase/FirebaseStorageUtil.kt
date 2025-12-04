package com.huertohogar.core.firebase

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Utility class for Firebase Storage operations
 */
object FirebaseStorageUtil {

    private val storage: FirebaseStorage by lazy {
        FirebaseStorage.getInstance()
    }

    /**
     * Get a reference to Firebase Storage
     */
    fun getStorageReference(): StorageReference {
        return storage.reference
    }

    /**
     * Upload an image file to Firebase Storage
     * @param fileUri URI of the local file
     * @param folder Folder name in storage (e.g., "products", "users")
     * @param customFileName Optional custom filename, generates UUID if null
     * @return URL of the uploaded file
     */
    suspend fun uploadImage(
        fileUri: Uri,
        folder: String = "products",
        customFileName: String? = null
    ): Result<String> {
        return try {
            val fileName = customFileName ?: "${UUID.randomUUID()}.jpg"
            val storageRef = storage.reference.child("$folder/$fileName")

            // Upload the file
            storageRef.putFile(fileUri).await()

            // Get the download URL
            val downloadUrl = storageRef.downloadUrl.await()
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Upload image from byte array
     * @param data Byte array of the image
     * @param folder Folder name in storage
     * @param fileName File name
     * @return URL of the uploaded file
     */
    suspend fun uploadImageFromBytes(
        data: ByteArray,
        folder: String = "products",
        fileName: String = "${UUID.randomUUID()}.jpg"
    ): Result<String> {
        return try {
            val storageRef = storage.reference.child("$folder/$fileName")

            // Upload the byte array
            storageRef.putBytes(data).await()

            // Get the download URL
            val downloadUrl = storageRef.downloadUrl.await()
            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete an image from Firebase Storage
     * @param imageUrl Full URL of the image to delete
     */
    suspend fun deleteImage(imageUrl: String): Result<Unit> {
        return try {
            val storageRef = storage.getReferenceFromUrl(imageUrl)
            storageRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get list of all files in a folder
     * @param folder Folder path
     * @return List of storage references
     */
    suspend fun listFiles(folder: String): Result<List<StorageReference>> {
        return try {
            val storageRef = storage.reference.child(folder)
            val listResult = storageRef.listAll().await()
            Result.success(listResult.items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
