package com.humanfind.ui.detail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.humanfind.R
import com.humanfind.data.models.ResultStatus
import com.humanfind.data.models.SearchResult
import com.humanfind.databinding.FragmentDetailBinding
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private val args: DetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindResult(args.result)
    }

    private fun bindResult(result: SearchResult) {
        binding.tvSourceTitle.text = result.source
        binding.ivSourceIcon.setImageResource(result.sourceIcon)

        // Status
        when (result.status) {
            ResultStatus.FOUND -> {
                binding.chipDetailStatus.text = "Found"
                binding.chipDetailStatus.setChipBackgroundColorResource(R.color.status_found)
            }
            ResultStatus.NOT_FOUND -> {
                binding.chipDetailStatus.text = "Not Found"
                binding.chipDetailStatus.setChipBackgroundColorResource(R.color.status_not_found)
            }
            ResultStatus.ERROR -> {
                binding.chipDetailStatus.text = "Error"
                binding.chipDetailStatus.setChipBackgroundColorResource(R.color.status_error)
            }
            ResultStatus.LOADING -> {
                binding.chipDetailStatus.text = "Loading"
                binding.chipDetailStatus.setChipBackgroundColorResource(R.color.status_loading)
            }
        }

        // Avatar
        if (!result.avatarUrl.isNullOrBlank()) {
            Glide.with(this)
                .load(result.avatarUrl)
                .circleCrop()
                .placeholder(R.drawable.ic_person_placeholder)
                .into(binding.ivDetailAvatar)
            binding.ivDetailAvatar.visibility = View.VISIBLE
        }

        // Data fields
        binding.dataContainer.removeAllViews()
        result.data.forEach { (key, value) ->
            val itemView = layoutInflater.inflate(
                R.layout.item_data_field,
                binding.dataContainer,
                false
            )
            itemView.findViewById<android.widget.TextView>(R.id.tvFieldKey).text = key
            itemView.findViewById<android.widget.TextView>(R.id.tvFieldValue).text = value
            binding.dataContainer.addView(itemView)
        }

        // Profile URL button
        if (!result.profileUrl.isNullOrBlank()) {
            binding.btnOpenProfile.visibility = View.VISIBLE
            binding.btnOpenProfile.setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(result.profileUrl)))
            }
        } else {
            binding.btnOpenProfile.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
