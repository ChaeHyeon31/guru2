package com.example.locationregi

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.locationregi.data.Record

class RecordAdapter(
    private var records: List<Record>,
    private val onCancel: (Record) -> Unit,
    private val onComplete: (Record) -> Unit
) : RecyclerView.Adapter<RecordAdapter.RecordViewHolder>() {

    inner class RecordViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName = view.findViewById<TextView>(R.id.tvRecordPlaceName)
        val tvAddress = view.findViewById<TextView>(R.id.tvRecordAddress)
        val tvDateTime = view.findViewById<TextView>(R.id.tvRecordDateTime)
        val ivImage = view.findViewById<ImageView>(R.id.ivRecordImage)
        val btnCancel = view.findViewById<TextView>(R.id.btnCancelReservation)
        val btnComplete = view.findViewById<TextView>(R.id.btnCompleteUse)
        val btnReview = view.findViewById<TextView>(R.id.btnWriteReview)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_record, parent, false)
        return RecordViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        val record = records[position]
        holder.tvName.text = record.placeName
        holder.tvAddress.text = record.address
        holder.tvDateTime.text = "${record.date} | ${record.time} (${record.headCount}명)"

        Glide.with(holder.itemView.context).load(record.imageUrl).into(holder.ivImage)

        // 이용 완료 버튼
        if (record.isCompleted) {
            holder.btnComplete.isEnabled = false
            holder.btnComplete.text = "이용 확인됨"
        } else {
            holder.btnComplete.isEnabled = true
            holder.btnComplete.text = "이용 완료"
        }

        // 리뷰 버튼
        when {
            record.isReviewWritten -> {
                holder.btnReview.text = "리뷰 작성 완료"
                holder.btnReview.isEnabled = false
                holder.btnReview.alpha = 0.5f
            }
            record.isCompleted -> {
                holder.btnReview.text = "리뷰 작성하기"
                holder.btnReview.isEnabled = true
                holder.btnReview.alpha = 1.0f
            }
            else -> {
                holder.btnReview.text = "리뷰 작성하기"
                holder.btnReview.isEnabled = false
                holder.btnReview.alpha = 0.5f
            }
        }

        holder.btnCancel.setOnClickListener { onCancel(record) }
        holder.btnComplete.setOnClickListener { onComplete(record) }

        holder.btnReview.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ReviewActivity::class.java)
            intent.putExtra("serviceId", record.placeServiceId)
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = records.size

    fun updateData(newRecords: List<Record>) {
        records = newRecords
        notifyDataSetChanged()
    }
}