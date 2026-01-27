package com.example.locationregi

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.locationregi.data.SessionManager

class MyPageActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mypage)

        window.statusBarColor = android.graphics.Color.parseColor("#6B84A6")

        // 세션 관리자 초기화 로그인 정보 확인용
        val session = SessionManager(this)

        // 로그인된 이메일에서 ID 부분만 추출하여 환영 문구 표시
        val tvUserName = findViewById<TextView>(R.id.tvUserName)
        tvUserName.text = session.getLoggedInEmail()?.split("@")?.get(0) + " 님"

        // 내 일정 확인 클릭 시 예약 내역 리스트 화면으로 이동
        findViewById<LinearLayout>(R.id.btnViewRecords).setOnClickListener {
            val intent = Intent(this, RecordListActivity::class.java)
            startActivity(intent)
        }

        // 로그아웃 클릭 시 세션 삭제 및 초기 시작 화면으로 강제 이동
        findViewById<LinearLayout>(R.id.btnLogout).setOnClickListener {
            session.logout() // 저장된 로그인 정보 삭제
            val intent = Intent(this, StartActivity::class.java)
            // 기존에 쌓여있던 모든 화면 기록(Stack)을 제거하여 뒤로가기 방지
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        // 하단 홈 버튼 클릭 시 현재 마이페이지 종료, 이전 홈 화면으로 복귀
        findViewById<LinearLayout>(R.id.navHome).setOnClickListener {
            finish()
        }
    }
}