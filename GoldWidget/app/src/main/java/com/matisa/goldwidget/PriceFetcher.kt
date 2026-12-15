package com.matisa.goldwidget

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.util.concurrent.TimeUnit

data class GoldPrice(
    val price: Long,
    val formattedPrice: String,
    val trend: PriceTrend
)

enum class PriceTrend {
    UP, DOWN, NEUTRAL
}

class PriceFetcher {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private var lastPrice: Long = 0

    suspend fun fetchGoldPrice(): GoldPrice? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://matisagoldgallery.com/tablo")
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e("PriceFetcher", "Response not successful: ${response.code}")
                return@withContext null
            }

            val html = response.body?.string() ?: return@withContext null
            val doc = Jsoup.parse(html)

            // پیدا کردن المنت قیمت طلای 18 عیار
            val priceElement = doc.select("#YekGram18").first()
            val priceStr = priceElement?.attr("data-price") ?: return@withContext null
            
            val currentPrice = priceStr.toLongOrNull() ?: return@withContext null

            // تشخیص روند قیمت (سبز یا قرمز)
            val trend = when {
                lastPrice == 0L -> PriceTrend.NEUTRAL
                currentPrice > lastPrice -> PriceTrend.UP
                currentPrice < lastPrice -> PriceTrend.DOWN
                else -> PriceTrend.NEUTRAL
            }

            lastPrice = currentPrice

            // فرمت قیمت: از 24,339,000 به 24/339
            val formatted = formatPrice(currentPrice)

            Log.d("PriceFetcher", "Price: $currentPrice, Formatted: $formatted, Trend: $trend")

            GoldPrice(currentPrice, formatted, trend)

        } catch (e: Exception) {
            Log.e("PriceFetcher", "Error fetching price", e)
            null
        }
    }

    private fun formatPrice(price: Long): String {
        // تبدیل 24339000 به 24/339
        val millions = price / 1000000
        val thousands = (price % 1000000) / 1000
        return "$millions/${thousands.toString().padStart(3, '0')}"
    }

    companion object {
        @Volatile
        private var instance: PriceFetcher? = null

        fun getInstance(): PriceFetcher {
            return instance ?: synchronized(this) {
                instance ?: PriceFetcher().also { instance = it }
            }
        }
    }
}
