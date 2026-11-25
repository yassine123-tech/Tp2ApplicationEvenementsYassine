package com.example.tp2applicationevenementsyassine.data

import retrofit2.http.GET
import retrofit2.http.Query

interface TicketMasterApi {

    @GET("discovery/v2/events.json")
    suspend fun obtenirEvenements(
        @Query("apikey") apiKey: String,
        @Query("countryCode") countryCode: String,
        @Query("classificationName") classificationName: String?,
        @Query("locale") locale: String?,
        @Query("city") city: String?,
        @Query("startDateTime") startDateTime: String?,
        @Query("endDateTime") endDateTime: String?,
        @Query("keyword") keyword: String?,
        @Query("size") size: Int = 50,
        @Query("page") page: Int = 0
    ): ReponseTicketMaster
}