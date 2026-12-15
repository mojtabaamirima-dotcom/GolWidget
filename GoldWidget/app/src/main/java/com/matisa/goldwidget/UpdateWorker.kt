package com.matisa.goldwidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class UpdateWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            Log.d("UpdateWorker", "Background update started")
            
            val intent = Intent(applicationContext, GoldWidgetProvider::class.java).apply {
                action = "com.matisa.goldwidget.UPDATE_WIDGET"
            }
            applicationContext.sendBroadcast(intent)
            
            Log.d("UpdateWorker", "Background update completed")
            Result.success()
        } catch (e: Exception) {
            Log.e("UpdateWorker", "Background update failed", e)
            Result.retry()
        }
    }
}
