package com.tdth.spectrum

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface TdthApiService {
    @GET("api/spectrum")
    suspend fun getSpectrum(
        @Query("lon") lon: Double,
        @Query("lat") lat: Double,
        @Query("soil") soil: String,
        @Query("level") level: String
    ): SpectrumResponse

    companion object {
        private const val BASE_URL = "https://tdth.afad.gov.tr/"

        fun create(): TdthApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("Accept", "application/json")
                        .header("User-Agent", "TDTHSpectrumAndroid/1.0")
                        .build()
                    chain.proceed(request)
                }
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TdthApiService::class.java)
        }
    }
}
