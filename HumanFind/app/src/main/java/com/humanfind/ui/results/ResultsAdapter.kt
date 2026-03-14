package com.humanfind.ui.results

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.humanfind.R
import com.humanfind.data.models.ResultStatus
import com.humanfind.data.models.SearchResult
import com.humanfind.databinding.ItemResultCardBinding

class ResultsAdapter(
    private val onClick: (SearchResult) -> Unit
) : ListAdapter<SearchResult, ResultsAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(val binding: ItemResultCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemResultCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val result = getItem(position)
        with(holder.binding) {
            tvSourceName.text = result.source
            ivSourceIcon.setImageResource(result.sourceIcon)

            // Status chip
            when (result.status) {
                ResultStatus.FOUND -> {
                    chipStatus.text = "Found"
                    chipStatus.setChipBackgroundColorResource(R.color.status_found)
                }
                ResultStatus.NOT_FOUND -> {
                    chipStatus.text = "Not Found"
                    chipStatus.setChipBackgroundColorResource(R.color.status_not_found)
                }
                ResultStatus.ERROR -> {
                    chipStatus.text = "Error"
                    chipStatus.setChipBackgroundColorResource(R.color.status_error)
                }
                ResultStatus.LOADING -> {
                    chipStatus.text = "Loading..."
                    chipStatus.setChipBackgroundColorResource(R.color.status_loading)
                }
            }

            // Avatar
            if (!result.avatarUrl.isNullOrBlank()) {
                Glide.with(root.context)
                    .load(result.avatarUrl)
                    .circleCrop()
                    .placeholder(R.drawable.ic_person_placeholder)
                    .into(ivAvatar)
                ivAvatar.visibility = android.view.View.VISIBLE
            } else {
                ivAvatar.visibility = android.view.View.GONE
            }

            // Preview first data entry
            val preview = result.data.entries.take(2)
                .joinToString("\n") { "${it.key}: ${it.value}" }
            tvPreview.text = preview

            root.setOnClickListener { onClick(result) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<SearchResult>() {
        override fun areItemsTheSame(a: SearchResult, b: SearchResult) = a.source == b.source
        override fun areContentsTheSame(a: SearchResult, b: SearchResult) = a == b
    }
}
