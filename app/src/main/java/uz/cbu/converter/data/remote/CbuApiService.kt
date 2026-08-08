package uz.cbu.converter.data.remote

import retrofit2.http.GET
import uz.cbu.converter.data.model.Currency

interface CbuApiService {
    @GET("uz/arkhiv-kursov-valyut/json/")
    suspend fun getCurrencies(): List<Currency>
}
