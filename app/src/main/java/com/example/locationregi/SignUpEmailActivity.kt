package com.example.locationregi

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.locationregi.databinding.ActivitySignupEmailBinding
import com.example.locationregi.repo.AuthRepository
import kotlinx.coroutines.launch

class SignUpEmailActivity : AppCompatActivity() {

    private lateinit var b: ActivitySignupEmailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySignupEmailBinding.inflate(layoutInflater)
        setContentView(b.root)

        val repo = AuthRepository(this)

        b.btnNext.setOnClickListener {
            b.tvError.visibility = View.GONE

            val email = b.etEmail.text.toString().trim()

            val pw1 = b.etPassword.text.toString()
            val pw2 = b.etPassword2.text.toString()

            // 입력값 검증 (이메일 형식, 비밀번호 길이, 비밀번호 일치 여부)
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showError("이메일 형식이 올바르지 않습니다.")
                return@setOnClickListener
            }
            if (pw1.isEmpty() || pw2.isEmpty()) {
                showError("비밀번호를 입력해 주세요.")
                return@setOnClickListener
            }
            if (pw1.length < 8) {
                showError("비밀번호는 8자 이상을 권장합니다.")
                return@setOnClickListener
            }
            if (pw1 != pw2) {
                showError("비밀번호가 일치하지 않습니다.")
                return@setOnClickListener
            }

            // 가입 처리
            lifecycleScope.launch {
                // 이메일 중복 체크
                try {
                    val exists = repo.exists(email)
                    if (exists) {
                        showError("이미 사용 중인 이메일입니다.")
                        return@launch
                    }

                    // DB에 정보 저장
                    repo.signUp(email, pw1.toCharArray())

                    // 로그인 화면으로 이동
                    startActivity(Intent(this@SignUpEmailActivity, LoginActivity::class.java))
                    finish()

                } catch (e: Exception) {
                    // 오류 발생 시 캐치 후 메세지 출력
                    showError("회원가입 중 오류가 발생했습니다: ${e.message ?: "unknown"}")
                }
            }
        }
    }

    private fun showError(msg: String) {
        b.tvError.text = msg
        b.tvError.visibility = View.VISIBLE
    }
}