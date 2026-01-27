package com.example.locationregi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.locationregi.data.AppDatabase
import com.example.locationregi.data.readPlacesFromCsv
import com.example.locationregi.model.Place
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class IntroActivity : AppCompatActivity() {

    private lateinit var adapter: PlaceAdapter
    private lateinit var allPlaces: List<Place>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro)

        // CSV 데이터 로드 및 목록 초기화
        allPlaces = readPlacesFromCsv(this)

        // 리사이클러뷰
        val rv = findViewById<RecyclerView>(R.id.rvRecommendPlaces)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = PlaceAdapter(listOf())
        rv.adapter = adapter

        // 검색 관련 뷰 찾기
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)

        // 메인으로 이동
        val goMain = {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        etSearch.apply {
            isFocusable = false
            isClickable = true
            setOnClickListener { goMain() }
        }

        // 돋보기 버튼 클릭 시에도 이동
        btnSearch.setOnClickListener { goMain() }

        // 하단 네비게이션
        findViewById<View>(R.id.btnNavHome).setOnClickListener {
        }

        findViewById<View>(R.id.btnNavMyPage).setOnClickListener {
            startActivity(Intent(this, MyPageActivity::class.java))
        }

        loadRecommendPlaces() // 추천 장소 불러오기
    }

    // 로컬 DB에서 리뷰 평점을 계산하여 상위 5개 추천 장소를 노출
    private fun loadRecommendPlaces() {
        CoroutineScope(Dispatchers.IO).launch {
            // DB에서 평점 데이터를 가져와 Map 형태로 변환
            val scoreMap: Map<String, Double> =
                AppDatabase.get(this@IntroActivity)
                    .reviewDao()
                    .getAggExcludeNo()
                    .associate { it.placeServiceId to it.avgSatisfaction }

            // 리뷰 평점이 높은 순으로 상위 5개 추출
            val recommendList = allPlaces
                .sortedWith(
                    compareByDescending<Place> { scoreMap[it.serviceId] ?: -1.0 }
                        .thenBy { it.serviceName }
                )
                .take(5)

            withContext(Dispatchers.Main) {
                adapter.updateData(recommendList)
            }
        }
    }
}