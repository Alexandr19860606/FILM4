package com.korelin.film4.view.adapters

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.korelin.film4.databinding.ItemServiceBinding
import com.korelin.film4.domain.OnlineService  // ИСПРАВЛЕНО: используем domain

class ServicesAdapter(private val services: List<OnlineService>) :
    RecyclerView.Adapter<ServicesAdapter.ServiceViewHolder>() {

    class ServiceViewHolder(private val binding: ItemServiceBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(service: OnlineService) {  // ИСПРАВЛЕНО: тип OnlineService из domain
            binding.serviceName.text = service.name
            binding.serviceDescription.text = service.description
            binding.serviceIcon.setImageResource(service.icon)

            binding.root.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(service.url))
                itemView.context.startActivity(intent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val binding = ItemServiceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ServiceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        holder.bind(services[position])
    }

    override fun getItemCount() = services.size
}