package uz.cbu.converter.ui.currency

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uz.cbu.converter.data.local.AppDatabase
import uz.cbu.converter.data.local.CurrencyEntity
import uz.cbu.converter.data.remote.RetrofitClient
import uz.cbu.converter.data.repository.CurrencyRepository
import uz.cbu.converter.util.Resource

class CurrencyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CurrencyRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _currencies = MutableStateFlow<Resource<List<CurrencyEntity>>>(Resource.Loading())

    init {
        val currencyDao = AppDatabase.getDatabase(application).currencyDao()
        repository = CurrencyRepository(RetrofitClient.api, currencyDao)
        refreshCurrencies()
    }
    
    val currencies: StateFlow<Resource<List<CurrencyEntity>>> = _currencies.combine(_searchQuery) { resource, query ->
        when (resource) {
            is Resource.Success -> {
                val filtered = resource.data?.filter {
                    it.ccy.contains(query, ignoreCase = true) ||
                    it.ccyNmUz.contains(query, ignoreCase = true) ||
                    it.ccyNmEn.contains(query, ignoreCase = true)
                } ?: emptyList()
                Resource.Success(filtered)
            }
            else -> resource
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, Resource.Loading())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun refreshCurrencies() {
        viewModelScope.launch {
            repository.getCurrencies().collect {
                _currencies.value = it
            }
        }
    }
}
