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

        // 로그인된 사용자 정보를 확인하기 위한 세션 매니저 객체 생성
        sessionManager = SessionManager(this)

        // 상단 백버튼 클릭 시 현재 화면 종료
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // 기록 목록을 표시할 리스트 뷰와 레이아웃 매니저 연결
        recyclerView = findViewById(R.id.rvRecordList)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 초기 데이터는 빈 리스트로 시작하며, 완료 시 동작할 콜백 정의
        adapter = RecordAdapter(
            records = emptyList(),
            onCancel = { record -> /* 취소 로직 구현? */ },
            onComplete = { record -> handleComplete(record.id) } // 이용 완료 버튼 클릭 시 DB 업데이트 함수 실행
        )
        recyclerView.adapter = adapter
    }

    // 화면이 다시 보여질 때마다 최신 데이터를 불러옴
    override fun onResume() {
        super.onResume()
        loadRecords()
    }

    // DB에서 사용자의 이메일에 해당하는 예약 내역만 조회
    private fun loadRecords() {
        val email = sessionManager.getLoggedInEmail()
        // 로그인 정보가 없으면 리스트를 보여주지 않고 종료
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
            // 조회된 데이터를 어댑터에 전달하여 리스트 갱신
            adapter.updateData(records)
        }
    }

    // 특정 기록의 이용 완료 상태를 DB에 저장
    private fun handleComplete(recordId: Int) {
        lifecycleScope.launch {
            val db = AppDatabase.get(this@RecordListActivity)
            // DB의 해당 ID를 가진 레코드의 isCompleted 컬럼을 true로 변경
            withContext(Dispatchers.IO) {
                db.recordDao().completeRecord(recordId)
            }
            loadRecords() // 상태 변경 후 리스트 새로고침
        }
    }
}