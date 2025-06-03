package com.elitesoft.salessystem.restAPI

import android.content.Context
import com.elitesoft.salessystem.common.MyApplication
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit


object ApiClient {

    private var retrofit: Retrofit? = null

    fun getClient(context: Context): ApiInterface {

        val client = OkHttpClient.Builder()
            .connectTimeout(30000, TimeUnit.SECONDS)
            .addInterceptor(ConnectivityInterceptor(context))
            .readTimeout(30000, TimeUnit.SECONDS).build()

        val gson = GsonBuilder()
            .setLenient()
            .create()
        if (retrofit == null) {
            val logging = HttpLoggingInterceptor()
            logging.level = HttpLoggingInterceptor.Level.BODY
            val httpClient = OkHttpClient.Builder()
            httpClient.addInterceptor(logging) // <-- this is the important line!
            retrofit = Retrofit.Builder()
                .baseUrl(MyApplication.BASE_URL)
                //.addConverterFactory(GsonConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(client)
                .build()
        }

        return retrofit!!.create(ApiInterface::class.java)
    }

/*
    fun getService(): ApiInterface? {
        if (service == null) {
            service = getClient()!!.create<ApiInterface>(ApiInterface::class.java)
        }
        return service
    }
*/

}