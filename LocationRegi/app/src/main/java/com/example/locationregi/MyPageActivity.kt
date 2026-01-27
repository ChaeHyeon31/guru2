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

        val session = SessionManager(this)

        // 사용자 이름
        val tvUserName = findViewById<TextView>(R.id.tvUserName)
        tvUserName.text = session.getLoggedInEmail()?.split("@")?.get(0) + " 님"

        // 내 일정 확인
        findViewById<LinearLayout>(R.id.btnViewRecords).setOnClickListener {
            val intent = Intent(this, RecordListActivity::class.java)
            startActivity(intent)
        }

        // 로그아웃
        findViewById<LinearLayout>(R.id.btnLogout).setOnClickListener {
            session.logout()
            val intent = Intent(this, StartActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.navHome).setOnClickListener {
            finish()
        }

        findViewById<LinearLayout>(R.id.navMyPage).setOnClickListener {
        }
    }
}