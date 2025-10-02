package ir.pooyadev.isoproccessor.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ir.pooyadev.isoproccessor.databinding.ItemIsoFieldBinding
import ir.pooyadev.isoproccessor.model.ModelIsoField

class IsoFieldAdapter : ListAdapter<ModelIsoField, IsoFieldAdapter.FieldViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FieldViewHolder {
        val binding = ItemIsoFieldBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FieldViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FieldViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FieldViewHolder(private val binding: ItemIsoFieldBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(field: ModelIsoField) {
            binding.tvFieldName.text = "Field ${field.number}: ${field.name}"
            binding.tvFieldValue.text = field.value
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<ModelIsoField>() {
        override fun areItemsTheSame(oldItem: ModelIsoField, newItem: ModelIsoField) = oldItem.number == newItem.number
        override fun areContentsTheSame(oldItem: ModelIsoField, newItem: ModelIsoField) = oldItem == newItem
    }
}