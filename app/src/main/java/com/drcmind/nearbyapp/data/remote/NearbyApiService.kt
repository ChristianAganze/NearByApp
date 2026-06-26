package com.drcmind.nearbyapp.data.remote

import com.drcmind.nearbyapp.data.remote.dto.OverpassResponse
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Headers
import retrofit2.http.POST

interface NearbyApiService {
    @Headers(
        "User-Agent: NearbyPlacesApp/1.0 (Android; Academic Project; contact: your-email@example.com)"
    )
    @FormUrlEncoded
    @POST("api/interpreter")
    suspend fun getNearbyPlaces(
        @Field("data") query: String
    ): OverpassResponse
}
