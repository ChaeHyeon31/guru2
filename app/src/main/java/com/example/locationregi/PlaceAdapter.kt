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

    // 아이템 레이아웃을 인플레이트하여 뷰홀더 생성
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_place, parent, false)
        return ViewHolder(view)
    }

    // 각 항목의 위치에 맞는 데이터를 UI에 바인딩
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvServiceName.text = item.serviceName
        holder.tvPlaceName.text = item.placeName
        holder.tvRegion.text = item.region
        holder.tvPrice.text = if (item.isFree) "무료" else "유료"

        // Glide 라이브러리를 사용해 이미지 로딩
        Glide.with(holder.itemView.context)
            .load(item.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(holder.ivPlace)

        // 이미지 클릭 시 해당 장소의 ID를 들고 DetailActivity로 이동
        holder.ivPlace.setOnClickListener {
            val intent = Intent(it.context, DetailActivity::class.java)
            intent.putExtra("placeId", item.id)
            intent.putExtra("serviceId", item.serviceId)
            it.context.startActivity(intent)
        }

        // 예약하기 클릭 시 해당 시설의 공식 예약 웹사이트로 연결
        holder.btnReserve.setOnClickListener {
            item.reservationUrl?.let { url ->
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                it.context.startActivity(intent)
            }
        }

        // 기록하기 클릭 시 선택한 장소 정보를 ReservationActivity로 전달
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

    // 필터링이나 정렬 결과가 바뀌었을 때 리스트를 새로고침
    fun updateData(newItems: List<Place>) {
        items = newItems
        notifyDataSetChanged()
    }
}
