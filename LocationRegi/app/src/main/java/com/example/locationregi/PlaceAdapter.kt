package com.example.locationregi

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.locationregi.model.Place

class PlaceAdapter(private var items: List<Place>) : RecyclerView.Adapter<PlaceAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPlace: ImageView = view.findViewById(R.id.ivPlace)
        val tvServiceName: TextView = view.findViewById(R.id.tvServiceName)
        val tvPlaceName: TextView = view.findViewById(R.id.tvPlaceName)
        val tvRegion: TextView = view.findViewById(R.id.tvRegion)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val btnReserve: Button = view.findViewById(R.id.btnReserve)
        val btnRecord: Button = view.findViewById(R.id.btnRecord)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_place, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvServiceName.text = item.serviceName
        holder.tvPlaceName.text = item.placeName
        holder.tvRegion.text = item.region
        holder.tvPrice.text = if (item.isFree) "무료" else "유료"

        // 이미지 로딩
        Glide.with(holder.itemView.context)
            .load(item.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(holder.ivPlace)

        holder.ivPlace.setOnClickListener {
            val intent = Intent(it.context, DetailActivity::class.java)
            intent.putExtra("placeId", item.id)
            intent.putExtra("serviceId", item.serviceId)
            it.context.startActivity(intent)
        }

        // 예약하기
        holder.btnReserve.setOnClickListener {
            item.reservationUrl?.let { url ->
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                it.context.startActivity(intent)
            }
        }

        holder.btnRecord.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ReservationActivity::class.java)

            intent.putExtra("placeName", item.serviceName)
            intent.putExtra("address", item.placeName)
            intent.putExtra("imageUrl", item.imageUrl)

            intent.putExtra("serviceId", item.serviceId)

            context.startActivity(intent)
        }

    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<Place>) {
        items = newItems
        notifyDataSetChanged()
    }
}
