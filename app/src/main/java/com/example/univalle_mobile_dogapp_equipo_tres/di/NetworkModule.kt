package com.example.univalle_mobile_dogapp_equipo_tres.di

import com.example.univalle_mobile_dogapp_equipo_tres.data.DogApi
import com.example.univalle_mobile_dogapp_equipo_tres.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

// Le indica a Hilt cómo crear Retrofit y la API de Dog CEO (reemplaza al antiguo RetrofitClient)
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(Constants.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun provideDogApi(retrofit: Retrofit): DogApi = retrofit.create(DogApi::class.java)
}
