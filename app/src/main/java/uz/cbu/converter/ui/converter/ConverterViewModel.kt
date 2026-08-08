package uz.cbu.converter.ui.converter

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import uz.cbu.converter.data.local.AppDatabase
import uz.cbu.converter.data.local.CurrencyEntity
import uz.cbu.converter.data.remote.RetrofitClient
import uz.cbu.converter.data.repository.CurrencyRepository

class ConverterViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CurrencyRepository

    private val _sourceCurrency = MutableStateFlow("USD")
    val sourceCurrency: StateFlow<String> = _sourceCurrency

    private val _targetCurrency = MutableStateFlow("UZS")
    val targetCurrency: StateFlow<String> = _targetCurrency

    private val _amount = MutableStateFlow("1")
    val amount: StateFlow<String> = _amount

    init {
        val currencyDao = AppDatabase.getDatabase(application).currencyDao()
        repository = CurrencyRepository(RetrofitClient.api, currencyDao)
    }

    val currencies: StateFlow<List<CurrencyEntity>> = repository.getCachedCurrencies().stateIn(
        viewModelScope, SharingStarted.Lazily, emptyList()
    )

    val convertedAmount: StateFlow<String> = combine(
        _amount, _sourceCurrency, _targetCurrency, currencies
    ) { amt, src, tgt, list ->
        if (amt.isBlank()) return@combine "0.00"
        val amountValue = amt.toDoubleOrNull() ?: 0.0

        var sourceRate = 1.0
        var sourceNominal = 1.0
        if (src != "UZS") {
            val sourceCcy = list.find { it.ccy == src }
            if (sourceCcy != null) {
                sourceRate = sourceCcy.rate.toDoubleOrNull() ?: 1.0
                sourceNominal = sourceCcy.nominal.toDoubleOrNull() ?: 1.0
            }
        }

        var targetRate = 1.0
        var targetNominal = 1.0
        if (tgt != "UZS") {
            val targetCcy = list.find { it.ccy == tgt }
            if (targetCcy != null) {
                targetRate = targetCcy.rate.toDoubleOrNull() ?: 1.0
                targetNominal = targetCcy.nominal.toDoubleOrNull() ?: 1.0
            }
        }

        val amountInUzs = amountValue * (sourceRate / sourceNominal)
        val result = amountInUzs / (targetRate / targetNominal)

        String.format("%.2f", result)
    }.stateIn(viewModelScope, SharingStarted.Lazily, "0.00")

    fun setSourceCurrency(currency: String) {
        _sourceCurrency.value = currency
    }

    fun setTargetCurrency(currency: String) {
        _targetCurrency.value = currency
    }

    fun setAmount(newAmount: String) {
        _amount.value = newAmount
    }

    fun swapCurrencies() {
        val temp = _sourceCurrency.value
        _sourceCurrency.value = _targetCurrency.value
        _targetCurrency.value = temp
    }
}
