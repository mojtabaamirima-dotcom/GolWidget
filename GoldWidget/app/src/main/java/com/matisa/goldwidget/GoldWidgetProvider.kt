package com.matisa.goldwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.Log
import android.widget.RemoteViews
import androidx.work.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class GoldWidgetProvider : AppWidgetProvider() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        Log.d("GoldWidget", "onUpdate called for ${appWidgetIds.size} widgets")
        
        // شروع بروزرسانی دوره‌ای
        schedulePeriodicUpdate(context)
        
        // بروزرسانی فوری
        updateAllWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        if (intent.action == "com.matisa.goldwidget.UPDATE_WIDGET") {
            Log.d("GoldWidget", "Manual update triggered")
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(
                ComponentName(context, GoldWidgetProvider::class.java)
            )
            updateAllWidgets(context, appWidgetManager, ids)
        }
    }

    private fun updateAllWidgets(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        scope.launch {
            val fetcher = PriceFetcher.getInstance()
            val goldPrice = fetcher.fetchGoldPrice()

            appWidgetIds.forEach { widgetId ->
                updateWidget(context, appWidgetManager, widgetId, goldPrice)
            }
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        widgetId: Int,
        goldPrice: GoldPrice?
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)

        if (goldPrice != null) {
            views.setTextViewText(R.id.widget_price, goldPrice.formattedPrice)
            
            // تنظیم رنگ بر اساس روند
            val color = when (goldPrice.trend) {
                PriceTrend.UP -> Color.rgb(0, 255, 0)      // سبز
                PriceTrend.DOWN -> Color.rgb(255, 0, 0)    // قرمز
                PriceTrend.NEUTRAL -> Color.rgb(255, 255, 255) // سفید
            }
            views.setTextColor(R.id.widget_price, color)
            
            Log.d("GoldWidget", "Widget updated: ${goldPrice.formattedPrice}, Color: ${goldPrice.trend}")
        } else {
            views.setTextViewText(R.id.widget_price, "--/---")
            views.setTextColor(R.id.widget_price, Color.rgb(255, 255, 255))
            Log.e("GoldWidget", "Failed to fetch price")
        }

        // اضافه کردن قابلیت کلیک برای بروزرسانی دستی
        val intent = Intent(context, GoldWidgetProvider::class.java).apply {
            action = "com.matisa.goldwidget.UPDATE_WIDGET"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_price, pendingIntent)

        appWidgetManager.updateAppWidget(widgetId, views)
    }

    private fun schedulePeriodicUpdate(context: Context) {
        val updateRequest = PeriodicWorkRequestBuilder<UpdateWorker>(
            30, TimeUnit.SECONDS,
            15, TimeUnit.SECONDS
        ).setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "GoldPriceUpdate",
            ExistingPeriodicWorkPolicy.KEEP,
            updateRequest
        )
        
        Log.d("GoldWidget", "Periodic update scheduled")
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        Log.d("GoldWidget", "Widget enabled")
        schedulePeriodicUpdate(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        Log.d("GoldWidget", "Widget disabled")
        WorkManager.getInstance(context).cancelUniqueWork("GoldPriceUpdate")
    }
}
