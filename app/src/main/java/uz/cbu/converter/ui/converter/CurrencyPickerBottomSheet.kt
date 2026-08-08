package uz.cbu.converter.ui.converter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import uz.cbu.converter.data.local.CurrencyEntity
import uz.cbu.converter.databinding.DialogCurrencyPickerBinding
import uz.cbu.converter.databinding.ItemCurrencyPickerBinding
import uz.cbu.converter.util.CurrencyFlags

class CurrencyPickerBottomSheet : BottomSheetDialogFragment() {

    private var _binding: DialogCurrencyPickerBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ConverterViewModel
    private lateinit var allAdapter: PickerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogCurrencyPickerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val parentView = view.parent as? View
        parentView?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.peekHeight = 1200
        }

        viewModel = ViewModelProvider(requireParentFragment())[ConverterViewModel::class.java]

        allAdapter = PickerAdapter { code ->
            setFragmentResult("currencySelected", bundleOf(
                "code" to code,
                "isSource" to (arguments?.getBoolean(ARG_IS_SOURCE) ?: true)
            ))
            dismiss()
        }

        binding.recyclerAll.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerAll.adapter = allAdapter

        binding.recyclerPopular.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.currencies.collect { list ->
                    val uzs = CurrencyEntity(
                        id = 0, code = "860", ccy = "UZS",
                        ccyNmRu = "Узбекский сум", ccyNmUz = "O'zbek so'mi",
                        ccyNmUzc = "Ўзбек сўми", ccyNmEn = "Uzbek Sum",
                        nominal = "1", rate = "1", diff = "0", date = ""
                    )
                    val fullList = mutableListOf(uzs)
                    fullList.addAll(list)
                    allAdapter.submitList(fullList)
                    allAdapter.fullList = fullList
                }
            }
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                allAdapter.filter(s?.toString())
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_SELECTED_CODE = "selected_code"
        private const val ARG_IS_SOURCE = "is_source"

        fun newInstance(selectedCode: String, isSource: Boolean) = CurrencyPickerBottomSheet().apply {
            arguments = bundleOf(
                ARG_SELECTED_CODE to selectedCode,
                ARG_IS_SOURCE to isSource
            )
        }
    }

    inner class PickerAdapter(private val onClick: (String) -> Unit) :
        ListAdapter<CurrencyEntity, PickerAdapter.ViewHolder>(PickerDiffCallback()) {

        var fullList: List<CurrencyEntity> = emptyList()

        fun filter(query: String?) {
            if (query.isNullOrBlank()) {
                submitList(fullList)
            } else {
                val q = query.lowercase()
                submitList(fullList.filter {
                    it.ccy.lowercase().contains(q) ||
                    it.ccyNmUz.lowercase().contains(q) ||
                    it.ccyNmEn.lowercase().contains(q)
                })
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemCurrencyPickerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(getItem(position))
        }

        inner class ViewHolder(private val binding: ItemCurrencyPickerBinding) : RecyclerView.ViewHolder(binding.root) {
            fun bind(currency: CurrencyEntity) {
                binding.root.setOnClickListener { onClick(currency.ccy) }
                binding.tvCode.text = currency.ccy
                binding.tvName.text = currency.ccyNmUz
                binding.tvFlag.text = if (currency.ccy == "UZS") "\uD83C\uDDFA\uD83C\uDDFF" else CurrencyFlags.getFlag(currency.ccy)

                val selectedCode = arguments?.getString(ARG_SELECTED_CODE)
                binding.ivCheck.visibility = if (currency.ccy == selectedCode) View.VISIBLE else View.GONE
            }
        }
    }

    class PickerDiffCallback : DiffUtil.ItemCallback<CurrencyEntity>() {
        override fun areItemsTheSame(oldItem: CurrencyEntity, newItem: CurrencyEntity) = oldItem.ccy == newItem.ccy
        override fun areContentsTheSame(oldItem: CurrencyEntity, newItem: CurrencyEntity) = oldItem == newItem
    }
}
