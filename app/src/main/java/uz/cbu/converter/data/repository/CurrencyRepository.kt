package uz.cbu.converter.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.first
import uz.cbu.converter.data.local.CurrencyDao
import uz.cbu.converter.data.local.CurrencyEntity
import uz.cbu.converter.data.remote.CbuApiService
import uz.cbu.converter.util.Resource

class CurrencyRepository(
    private val api: CbuApiService,
    private val dao: CurrencyDao
) {
    fun getCurrencies(): Flow<Resource<List<CurrencyEntity>>> = flow {
        emit(Resource.Loading())
        try {
            val remoteCurrencies = api.getCurrencies()
            val entities = remoteCurrencies.map { CurrencyEntity.fromCurrency(it) }
            dao.deleteAll()
            dao.insertAll(entities)
            emit(Resource.Success(entities))
        } catch (e: Exception) {
            val cachedData = dao.getAllCurrencies().first()
            emit(Resource.Error(e.message ?: "An error occurred", cachedData))
        }
    }

    fun getCachedCurrencies(): Flow<List<CurrencyEntity>> = dao.getAllCurrencies()

    suspend fun refreshCurrencies() {
        try {
            val remoteCurrencies = api.getCurrencies()
            val entities = remoteCurrencies.map { CurrencyEntity.fromCurrency(it) }
            dao.deleteAll()
            dao.insertAll(entities)
        } catch (e: Exception) {
        }
    }
}
