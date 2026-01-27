package com.example.locationregi

import android.app.AlertDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.locationregi.data.AppDatabase
import com.example.locationregi.data.Record
import com.example.locationregi.data.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class ReservationActivity : AppCompatActivity() {

    private var selectedDate: String = ""
    private var selectedTime: String = "12:00"
    private var personCount: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservation)

        window.statusBarColor = android.graphics.Color.parseColor("#6B84A6")

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val placeName = intent.getStringExtra("placeName") ?: "알 수 없는 장소"
        val address = intent.getStringExtra("address") ?: "정보 없음"
        val imageUrl = intent.getStringExtra("imageUrl") ?: ""
        val serviceId = intent.getStringExtra("serviceId") ?: ""

        // 날짜 선택
        val calendarView = findViewById<CalendarView>(R.id.calendarView)
        selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = "$year-${month + 1}-$dayOfMonth"
        }

        // 시간 선택
        val tvTime = findViewById<TextView>(R.id.tvSelectedTime)
        tvTime.text = "시간: 선택 안 함"

        findViewById<Button>(R.id.btnTimePicker).setOnClickListener {
            val times = Array(24) { i -> String.format("%02d:00", i) }
            AlertDialog.Builder(this)
                .setTitle("시간 선택")
                .setItems(times) { _, which ->
                    selectedTime = times[which]
                    tvTime.text = "시간: $selectedTime"
                }
                .show()
        }

        // 인원 조절
        val tvCount = findViewById<TextView>(R.id.tvCount)
        tvCount.text = personCount.toString()

        findViewById<ImageButton>(R.id.btnPlus).setOnClickListener {
            personCount++
            tvCount.text = personCount.toString()
        }

        findViewById<ImageButton>(R.id.btnMinus).setOnClickListener {
            if (personCount > 1) {
                personCount--
                tvCount.text = personCount.toString()
            }
        }

        // 기록 저장
        findViewById<Button>(R.id.btnSaveRecord).setOnClickListener {
            val email = SessionManager(this).getLoggedInEmail()
            if (email == null) {
                Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val record = Record(
                    userEmail = email,
                    placeServiceId = serviceId,
                    placeName = placeName,
                    imageUrl = imageUrl,
                    address = address,
                    date = selectedDate,
                    time = selectedTime,
                    headCount = personCount,
                    isCompleted = false,
                    isReviewWritten = false
                )

                AppDatabase.get(this@ReservationActivity).recordDao().insert(record)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ReservationActivity, "예약 일정이 저장되었습니다.", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}