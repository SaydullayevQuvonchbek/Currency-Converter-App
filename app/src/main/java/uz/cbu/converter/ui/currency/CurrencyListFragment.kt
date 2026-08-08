package uz.cbu.converter.ui.currency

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
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import uz.cbu.converter.R
import uz.cbu.converter.databinding.FragmentCurrencyListBinding
import uz.cbu.converter.util.Resource

class CurrencyListFragment : Fragment() {

    private var _binding: FragmentCurrencyListBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: CurrencyViewModel
    private lateinit var adapter: CurrencyAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCurrencyListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[CurrencyViewModel::class.java]

        adapter = CurrencyAdapter()
        binding.recyclerCurrencies.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCurrencies.adapter = adapter

        adapter.onClickListener = { currency ->
            val bundle = Bundle().apply {
                putString("currencyCode", currency.ccy)
            }
            findNavController().navigate(R.id.nav_converter, bundle)
        }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshCurrencies()
        }
        binding.swipeRefresh.setColorSchemeColors(0xFF58A6FF.toInt())

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.updateSearchQuery(s?.toString().orEmpty())
            }
        })

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.currencies.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.shimmerLayout.visibility = View.VISIBLE
                            binding.recyclerCurrencies.visibility = View.GONE
                            if (!binding.swipeRefresh.isRefreshing) {
                                binding.shimmerLayout.startShimmer()
                            }
                        }
                        is Resource.Success -> {
                            binding.swipeRefresh.isRefreshing = false
                            binding.shimmerLayout.stopShimmer()
                            binding.shimmerLayout.visibility = View.GONE
                            binding.recyclerCurrencies.visibility = View.VISIBLE
                            adapter.submitList(resource.data)
                        }
                        is Resource.Error -> {
                            binding.swipeRefresh.isRefreshing = false
                            binding.shimmerLayout.stopShimmer()
                            binding.shimmerLayout.visibility = View.GONE
                            binding.recyclerCurrencies.visibility = View.VISIBLE
                            resource.data?.let { adapter.submitList(it) }
                            Snackbar.make(binding.root, resource.message ?: "Xatolik", Snackbar.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
