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

    // 아이템 레이아웃을 인플레이트하여 뷰홀더 생성
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_record, parent, false)
        return RecordViewHolder(view)
    }

    // 각 항목의 데이터 상태에 따라 UI를 동적으로 구성
    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        val record = records[position]
        // 장소명, 주소, 일시, 인원수 표시
        holder.tvName.text = record.placeName
        holder.tvAddress.text = record.address
        holder.tvDateTime.text = "${record.date} | ${record.time} (${record.headCount}명)"

        // Glide를 사용하여 예약한 장소의 이미지를 출력
        Glide.with(holder.itemView.context).load(record.imageUrl).into(holder.ivImage)

        // 이미 이용 확인된 내역이라면 버튼을 비활성화하고 텍스트 변경
        if (record.isCompleted) {
            holder.btnComplete.isEnabled = false
            holder.btnComplete.text = "이용 확인됨"
        } else {
            holder.btnComplete.isEnabled = true
            holder.btnComplete.text = "이용 완료"
        }

        // 리뷰 버튼 조건부 활성화
        when {
            // 이미 리뷰를 쓴 경우 -> 버튼 비활성화, 흐리게 표시
            record.isReviewWritten -> {
                holder.btnReview.text = "리뷰 작성 완료"
                holder.btnReview.isEnabled = false
                holder.btnReview.alpha = 0.5f
            }
            // 이용은 완료했지만 리뷰를 아직 안 쓴 경우 -> 버튼 활성화
            record.isCompleted -> {
                holder.btnReview.text = "리뷰 작성하기"
                holder.btnReview.isEnabled = true
                holder.btnReview.alpha = 1.0f
            }
            // 아직 장소를 이용하기 전인 경우 -> 리뷰 작성 불가
            else -> {
                holder.btnReview.text = "리뷰 작성하기"
                holder.btnReview.isEnabled = false
                holder.btnReview.alpha = 0.5f
            }
        }

        // 외부에서 정의한 콜백 함수 실행
        holder.btnCancel.setOnClickListener { onCancel(record) }
        holder.btnComplete.setOnClickListener { onComplete(record) }

        // 리뷰 작성 버튼 클릭 시 서비스 ID를 들고 ReviewActivity로 이동
        holder.btnReview.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ReviewActivity::class.java)
            intent.putExtra("serviceId", record.placeServiceId)
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = records.size

    // 데이터 변경 시 리스트를 갱신
    fun updateData(newRecords: List<Record>) {
        records = newRecords
        notifyDataSetChanged()
    }
}