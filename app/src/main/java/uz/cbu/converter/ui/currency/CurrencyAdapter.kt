package uz.cbu.converter.ui.currency

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import uz.cbu.converter.R
import uz.cbu.converter.data.local.CurrencyEntity
import uz.cbu.converter.databinding.ItemCurrencyBinding
import uz.cbu.converter.util.CurrencyFlags
import uz.cbu.converter.util.NumberFormatter

class CurrencyAdapter : ListAdapter<CurrencyEntity, CurrencyAdapter.ViewHolder>(CurrencyDiffCallback()) {

    var onClickListener: ((CurrencyEntity) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCurrencyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemCurrencyBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(currency: CurrencyEntity) {
            binding.root.setOnClickListener {
                onClickListener?.invoke(currency)
            }

            binding.tvFlag.text = CurrencyFlags.getFlag(currency.ccy)
            binding.tvCode.text = currency.ccy

            val nameText = if (currency.nominal != "1") {
                "${currency.ccyNmUz} (${currency.nominal})"
            } else {
                currency.ccyNmUz
            }
            binding.tvName.text = nameText
            binding.tvRate.text = NumberFormatter.formatRate(currency.rate)

            val diffVal = currency.diff.toDoubleOrNull() ?: 0.0
            if (diffVal >= 0) {
                binding.tvDiff.setTextColor(Color.parseColor("#3FB950"))
                binding.ivDiffIcon.setImageResource(R.drawable.ic_arrow_up)
                binding.ivDiffIcon.setColorFilter(Color.parseColor("#3FB950"))
            } else {
                binding.tvDiff.setTextColor(Color.parseColor("#F85149"))
                binding.ivDiffIcon.setImageResource(R.drawable.ic_arrow_down)
                binding.ivDiffIcon.setColorFilter(Color.parseColor("#F85149"))
            }
            binding.tvDiff.text = NumberFormatter.formatDiff(currency.diff)
        }
    }

    class CurrencyDiffCallback : DiffUtil.ItemCallback<CurrencyEntity>() {
        override fun areItemsTheSame(oldItem: CurrencyEntity, newItem: CurrencyEntity) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CurrencyEntity, newItem: CurrencyEntity) = oldItem == newItem
    }
}
