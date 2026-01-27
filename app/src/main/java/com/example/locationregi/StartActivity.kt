
package com.example.locationregi

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.locationregi.data.SessionManager
import com.example.locationregi.databinding.ActivityStartBinding

class StartActivity : AppCompatActivity() {
    private lateinit var b: ActivityStartBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionManager = SessionManager(this)
        val savedEmail = sessionManager.getLoggedInEmail()

        if (savedEmail != null) {
            val intent = Intent(this, IntroActivity::class.java)
            intent.putExtra("email", savedEmail)
            startActivity(intent)
            finish()
            return
        }
        b = ActivityStartBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        b.btnSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpEmailActivity::class.java))
        }
    }
}
