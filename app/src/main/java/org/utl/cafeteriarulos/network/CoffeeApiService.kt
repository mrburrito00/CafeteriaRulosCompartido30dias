package org.utl.cafeteriarulos.network

import org.utl.cafeteriarulos.models.DrinkApiResponse
import org.utl.cafeteriarulos.models.MealApiResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url

interface CoffeeApiService {
    @GET("search.php?s=coffee")
    suspend fun getCoffees(): DrinkApiResponse

    @GET("search.php?s=chocolate")
    suspend fun getChocolates(): DrinkApiResponse

    @GET
    suspend fun getDesserts(@Url url: String = "https://www.themealdb.com/api/json/v1/1/search.php?s=cake"): MealApiResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://www.thecocktaildb.com/api/json/v1/1/"

    val api: CoffeeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CoffeeApiService::class.java)
    }
}