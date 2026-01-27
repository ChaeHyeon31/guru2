package com.example.locationregi

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.locationregi.databinding.ActivityLoginBinding
import com.example.locationregi.repo.AuthRepository
import kotlinx.coroutines.launch
import com.example.locationregi.data.SessionManager

class LoginActivity : AppCompatActivity() {
    // 뷰바인딩
    private lateinit var b: ActivityLoginBinding
    // 로그인 세션 관리
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        sessionManager = SessionManager(this)
        val repo = AuthRepository(this)

        // 로그인 버튼 로직
        b.btnLogin.setOnClickListener {
            b.tvError.visibility = View.GONE
            // 입력값 가져오기
            val email = b.etEmail.text.toString().trim()
            val pw = b.etPassword.text.toString()

            // 입력값 유효성 검사
            if (email.isEmpty() || pw.isEmpty()) {
                b.tvError.text = "이메일/비밀번호를 입력해 주세요."
                b.tvError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            // 로그인 처리
            lifecycleScope.launch {
                val ok = repo.login(email, pw.toCharArray())
                if (ok) {
                    // 로그인 성공 시 세션에 이메일 저장
                    sessionManager.saveLoginStatus(email)
                    // IntroActivity로 이동
                    val i = Intent(this@LoginActivity, IntroActivity::class.java)
                    i.putExtra("email", email)
                    startActivity(i)
                    finish()
                } else {
                    // 로그인 실패 시 에러 메시지 표시
                    b.tvError.text = "로그인 실패: 이메일 또는 비밀번호가 틀립니다."
                    b.tvError.visibility = View.VISIBLE
                }
            }
        }

        // 뒤로가기 버튼, 시작 화면으로 되돌아감
        b.btnBack.setOnClickListener {
            val intent = Intent(this, StartActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}