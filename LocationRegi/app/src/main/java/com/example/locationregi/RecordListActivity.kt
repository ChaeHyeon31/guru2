package com.example.locationregi

import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.locationregi.data.AppDatabase
import com.example.locationregi.data.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecordListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RecordAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_record_list)

        sessionManager = SessionManager(this)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        recyclerView = findViewById(R.id.rvRecordList)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = RecordAdapter(
            records = emptyList(),
            onCancel = { record -> /* 취소 로직 구현? */ },
            onComplete = { record -> handleComplete(record.id) }
        )
        recyclerView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadRecords()
    }

    private fun loadRecords() {
        val email = sessionManager.getLoggedInEmail()
        if (email == null) {
            Toast.makeText(this, "로그인이 필요합니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        lifecycleScope.launch {
            val db = AppDatabase.get(this@RecordListActivity)
            // 사용자 이메일에 해당하는 예약 기록 가져오기
            val records = withContext(Dispatchers.IO) {
                db.recordDao().getRecordsByUser(email)
            }
            adapter.updateData(records)
        }
    }

    private fun handleComplete(recordId: Int) {
        lifecycleScope.launch {
            val db = AppDatabase.get(this@RecordListActivity)
            withContext(Dispatchers.IO) {
                db.recordDao().completeRecord(recordId)
            }
            loadRecords() // 상태 변경 후 리스트 새로고침
        }
    }
}