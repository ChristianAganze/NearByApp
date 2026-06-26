package com.drcmind.nearbyapp.di

import com.google.android.gms.location.LocationServices
import com.drcmind.nearbyapp.data.location.LocationTrackerImpl
import com.drcmind.nearbyapp.domain.location.LocationTracker
import com.drcmind.nearbyapp.data.remote.NearbyApiService
import com.drcmind.nearbyapp.data.repository.NearbyRepositoryImpl
import com.drcmind.nearbyapp.domain.repository.NearbyRepository
import com.drcmind.nearbyapp.ui.NearbyViewModel
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

val appModule = module {
    // Location
    single { LocationServices.getFusedLocationProviderClient(androidContext()) }
    single<LocationTracker> { LocationTrackerImpl(get(), androidContext()) }

    // Network
    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }
    single {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    // Un User-Agent simple et sans fioritures
                    .header("User-Agent", "NearbyApp/1.0")
                    .build()
                chain.proceed(request)
            }
            .build()
            
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .baseUrl("https://overpass-api.de/api/")
            .client(client)
            .addConverterFactory(get<Json>().asConverterFactory(contentType))
            .build()
    }
    single { get<Retrofit>().create(NearbyApiService::class.java) }

    // Repository
    single<NearbyRepository> { NearbyRepositoryImpl(get()) }

    // ViewModel
    viewModel { NearbyViewModel(get(), get()) }
}
