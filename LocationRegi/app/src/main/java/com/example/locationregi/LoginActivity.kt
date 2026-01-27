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
    private lateinit var b: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        sessionManager = SessionManager(this)
        val repo = AuthRepository(this)

        b.btnLogin.setOnClickListener {
            b.tvError.visibility = View.GONE
            val email = b.etEmail.text.toString().trim()
            val pw = b.etPassword.text.toString()

            if (email.isEmpty() || pw.isEmpty()) {
                b.tvError.text = "이메일/비밀번호를 입력해 주세요."
                b.tvError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val ok = repo.login(email, pw.toCharArray())
                if (ok) {
                    sessionManager.saveLoginStatus(email)
                    val i = Intent(this@LoginActivity, IntroActivity::class.java)
                    i.putExtra("email", email)
                    startActivity(i)
                    finish()
                } else {
                    b.tvError.text = "로그인 실패: 이메일 또는 비밀번호가 틀립니다."
                    b.tvError.visibility = View.VISIBLE
                }
            }
        }
    }
}
