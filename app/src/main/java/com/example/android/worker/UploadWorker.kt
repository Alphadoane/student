package com.example.android.worker

import android.content.Context
import android.net.Uri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf

import com.example.android.util.EmailService

import java.io.File

class UploadWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val assignmentId = inputData.getString("assignmentId") ?: return Result.failure()
        val fileUriString = inputData.getString("fileUri") ?: return Result.failure()
        val userId = inputData.getString("userId") ?: return Result.failure()
        val assignmentTitle = inputData.getString("title") ?: "Unknown Assignment"

        return try {
            // val storageRef = Firebase.storage.reference
            // val fileRef = storageRef.child("assignments/$userId/$assignmentId/${System.currentTimeMillis()}_submission.pdf")
            // val fileUri = Uri.parse(fileUriString)

            // Upload
            // fileRef.putFile(fileUri).await()
            android.util.Log.d("UploadWorker", "Stub: Uploading $fileUriString for $userId")
            
            // Assume success for now until Backend Upload is ready

            // Send Confirmation Email (Write to Firestore)
            // EmailService.sendSubmissionConfirmation("student@kcau.ac.ke", assignmentTitle)

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
             if (runAttemptCount > 3) {
                Result.failure()
            } else {
                Result.retry()
            }
        }
    }
}
