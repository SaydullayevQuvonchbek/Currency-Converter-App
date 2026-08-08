package uz.cbu.converter.ui.converter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import uz.cbu.converter.databinding.FragmentConverterBinding
import uz.cbu.converter.util.CurrencyFlags
import uz.cbu.converter.util.NumberFormatter

class ConverterFragment : Fragment() {

    private var _binding: FragmentConverterBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ConverterViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConverterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[ConverterViewModel::class.java]

        arguments?.getString("currencyCode")?.let { code ->
            viewModel.setSourceCurrency(code)
            arguments?.remove("currencyCode")
        }

        binding.etSourceAmount.setText("1")

        binding.etSourceAmount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.setAmount(s?.toString() ?: "")
            }
        })

        binding.btnSwap.setOnClickListener {
            it.animate().rotationBy(180f).setDuration(300).start()
            viewModel.swapCurrencies()
        }

        binding.btnSourceCurrency.setOnClickListener {
            val bottomSheet = CurrencyPickerBottomSheet.newInstance(viewModel.sourceCurrency.value, true)
            bottomSheet.show(childFragmentManager, "SourcePicker")
        }

        binding.btnTargetCurrency.setOnClickListener {
            val bottomSheet = CurrencyPickerBottomSheet.newInstance(viewModel.targetCurrency.value, false)
            bottomSheet.show(childFragmentManager, "TargetPicker")
        }

        childFragmentManager.setFragmentResultListener("currencySelected", viewLifecycleOwner) { _, bundle ->
            val code = bundle.getString("code") ?: return@setFragmentResultListener
            val isSource = bundle.getBoolean("isSource")
            if (isSource) viewModel.setSourceCurrency(code)
            else viewModel.setTargetCurrency(code)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.sourceCurrency.collect { code ->
                        binding.tvSourceCode.text = code
                        binding.tvSourceFlag.text = if (code == "UZS") "\uD83C\uDDFA\uD83C\uDDFF" else CurrencyFlags.getFlag(code)
                        updateExchangeRateInfo()
                    }
                }
                launch {
                    viewModel.targetCurrency.collect { code ->
                        binding.tvTargetCode.text = code
                        binding.tvTargetFlag.text = if (code == "UZS") "\uD83C\uDDFA\uD83C\uDDFF" else CurrencyFlags.getFlag(code)
                        updateExchangeRateInfo()
                    }
                }
                launch {
                    viewModel.convertedAmount.collect { result ->
                        binding.tvTargetAmount.text = result
                    }
                }
            }
        }
    }

    private fun updateExchangeRateInfo() {
        val src = viewModel.sourceCurrency.value
        val tgt = viewModel.targetCurrency.value
        val list = viewModel.currencies.value

        var sourceRate = 1.0
        var sourceNominal = 1.0
        var date = ""
        if (src != "UZS") {
            val srcCcy = list.find { it.ccy == src }
            if (srcCcy != null) {
                sourceRate = srcCcy.rate.toDoubleOrNull() ?: 1.0
                sourceNominal = srcCcy.nominal.toDoubleOrNull() ?: 1.0
                date = srcCcy.date
            }
        }

        var targetRate = 1.0
        var targetNominal = 1.0
        if (tgt != "UZS") {
            val tgtCcy = list.find { it.ccy == tgt }
            if (tgtCcy != null) {
                targetRate = tgtCcy.rate.toDoubleOrNull() ?: 1.0
                targetNominal = tgtCcy.nominal.toDoubleOrNull() ?: 1.0
                if (date.isEmpty()) date = tgtCcy.date
            }
        }

        if (src == "UZS" && tgt == "UZS") return

        val rate = (sourceRate / sourceNominal) / (targetRate / targetNominal)
        binding.tvExchangeRateInfo.text = "1 $src = ${NumberFormatter.formatRate(rate.toString())} $tgt"
        if (date.isNotEmpty()) {
            binding.tvLastUpdate.text = "${getString(uz.cbu.converter.R.string.last_update)}: $date"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
