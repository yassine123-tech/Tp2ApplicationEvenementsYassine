package com.example.tp2applicationevenementsyassine.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object InstanceRetrofit {

    private const val BASE_URL =
        "https://app.ticketmaster.com/"

    val api: TicketMasterApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TicketMasterApi::class.java)
    }
}