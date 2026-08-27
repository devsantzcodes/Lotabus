package com.example.data.api

import com.example.data.model.BusOccupancyResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface BusApiService {

    @GET("api/public/lotacao")
    suspend fun getLotacao(): BusOccupancyResponse

    @POST("api/public/lotacao")
    suspend fun postLotacao(
        @Body payload: BusOccupancyResponse
    ): Response<Unit>
}
