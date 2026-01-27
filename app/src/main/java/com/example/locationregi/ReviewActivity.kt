package com.example.locationregi

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.locationregi.data.AppDatabase
import com.example.locationregi.data.ReviewEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReviewActivity : AppCompatActivity() {

    private var selectedSatisfaction = 0 // 선택된 별점 (1~5)
    private var wouldRevisit = true // 재방문 의사 여부

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review)

        // 이전 화면에서 전달받은 서비스 ID
        val serviceId = intent.getStringExtra("serviceId")

        // 별점 이미지 버튼 리스트 초기화
        val stars = listOf(
            findViewById<ImageButton>(R.id.star2),
            findViewById<ImageButton>(R.id.star3),
            findViewById<ImageButton>(R.id.star4),
            findViewById<ImageButton>(R.id.star5),
            findViewById<ImageButton>(R.id.star6)
        )

        // 각 별 클릭 시 점수 업데이트 및 색상 변경
        stars.forEachIndexed { index, button ->
            button.setOnClickListener {
                updateStarRating(index + 1, stars)
            }
        }

        // 재방문 여부 선택 버튼 (Y/N)
        findViewById<Button>(R.id.btnYes).setOnClickListener { wouldRevisit = true }
        findViewById<Button>(R.id.btnNo).setOnClickListener { wouldRevisit = false }

        // 리뷰 제출 버튼 클릭 시 DB 저장 로직
        findViewById<Button>(R.id.btnSubmitReview).setOnClickListener {
            // 별점을 선택하지 않았을 경우 방어 코드
            if (selectedSatisfaction == 0) {
                Toast.makeText(this, "만족도를 선택해주세요!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 리뷰 엔티티 생성
            val review = ReviewEntity(
                placeServiceId = serviceId ?: "",
                satisfaction = selectedSatisfaction,
                wouldRevisit = wouldRevisit
            )

            // DB 작업 수행
            CoroutineScope(Dispatchers.IO).launch {
                val db = AppDatabase.get(this@ReviewActivity)

                // 리뷰 데이터 insert
                db.reviewDao().insert(review)
                // 해당 기록의 리뷰 작성 상태를 '작성됨'으로 업데이트
                db.recordDao().updateReviewStatus(serviceId ?: "")

                runOnUiThread {
                    Toast.makeText(this@ReviewActivity, "리뷰가 등록되었습니다!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK) // 성공 결과 반환
                    finish() // 액티비티 종료
                }
            }
        }
    }

    // 별점 상태 업데이트 및 색상 변경 처리 함수
    private fun updateStarRating(rating: Int, stars: List<ImageButton>) {
        selectedSatisfaction = rating
        stars.forEachIndexed { index, button ->
            if (index < rating) {
                // 선택된 범위까지 금색으로 변경
                button.setColorFilter(android.graphics.Color.parseColor("#FFD700"))
            } else {
                // 나머지는 회색으로 변경
                button.setColorFilter(android.graphics.Color.parseColor("#CCCCCC"))
            }
        }
    }
}