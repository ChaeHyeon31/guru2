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

        // 상단 백버튼 클릭 시 현재 화면 종료
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val placeName = intent.getStringExtra("placeName") ?: "알 수 없는 장소"
        val address = intent.getStringExtra("address") ?: "정보 없음"
        val imageUrl = intent.getStringExtra("imageUrl") ?: ""
        val serviceId = intent.getStringExtra("serviceId") ?: ""

        // CalendarView를 통해 방문 예정일 설정
        val calendarView = findViewById<CalendarView>(R.id.calendarView)
        selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = "$year-${month + 1}-$dayOfMonth"
        }

        // AlertDialog를 이용한 시간 리스트 선택
        val tvTime = findViewById<TextView>(R.id.tvSelectedTime)
        tvTime.text = "시간: 선택 안 함"

        findViewById<Button>(R.id.btnTimePicker).setOnClickListener {
            // 00:00부터 23:00까지의 시간 배열 생성
            val times = Array(24) { i -> String.format("%02d:00", i) }
            AlertDialog.Builder(this)
                .setTitle("시간 선택")
                .setItems(times) { _, which ->
                    selectedTime = times[which] // 선택한 인덱스의 시간 저장
                    tvTime.text = "시간: $selectedTime"
                }
                .show()
        }

        // 증감 버튼을 통한 인원 조절
        val tvCount = findViewById<TextView>(R.id.tvCount)
        tvCount.text = personCount.toString()

        findViewById<ImageButton>(R.id.btnPlus).setOnClickListener {
            personCount++
            tvCount.text = personCount.toString()
        }

        findViewById<ImageButton>(R.id.btnMinus).setOnClickListener {
            if (personCount > 1) { // 최소 인원 1명 유지
                personCount--
                tvCount.text = personCount.toString()
            }
        }

        // 최종 정보를 Record 객체로 묶어 DB에 저장
        findViewById<Button>(R.id.btnSaveRecord).setOnClickListener {
            // 세션 매니저를 통해 현재 로그인한 사용자의 이메일 확인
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

                // Room DB에 데이터 삽입
                AppDatabase.get(this@ReservationActivity).recordDao().insert(record)

                // 저장 완료 후 메인 스레드에서 토스트 메시지 출력 및 화면 종료
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ReservationActivity, "예약 일정이 저장되었습니다.", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}