package com.example.locationregi

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.locationregi.data.AppDatabase
import com.example.locationregi.data.readPlacesFromCsv
import com.example.locationregi.model.Place
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var allPlaces: List<Place> // CSV에서 로드한 원본 데이터
    private var filteredPlaces: List<Place> = listOf() // 검색/필터가 적용된 결과 데이터
    private lateinit var placeAdapter: PlaceAdapter

    // 현재 선택된 필터링 상태값 관리
    private var selectedRegion: String? = null // 선택 지역
    private var selectedDate: Date? = null // 캘린더에서 선택한 날짜
    private var onlyFree: Boolean = false // 무료 시설 필터 활성화 여부

    // 정렬 모드 정의 및 초기값 설정
    private enum class SortMode { NAME_ASC, NAME_DESC, RECOMMEND }
    private var sortMode: SortMode = SortMode.NAME_ASC

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 초기 데이터 설정
        allPlaces = readPlacesFromCsv(this) // CSV 데이터 로드
        filteredPlaces = allPlaces

        // 리사이클러뷰 및 어댑터 연결
        val rvPlaces = findViewById<RecyclerView>(R.id.rvPlaces)
        placeAdapter = PlaceAdapter(filteredPlaces)
        rvPlaces.layoutManager = LinearLayoutManager(this)
        rvPlaces.adapter = placeAdapter

        // 필터 및 검색 컨트롤러 설정
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
        val btnFilterRegion = findViewById<Button>(R.id.btnFilterRegion)
        val btnFilterDate = findViewById<Button>(R.id.btnFilterDate)
        val btnFilterPrice = findViewById<Button>(R.id.btnFilterPrice)
        val btnSort = findViewById<Button>(R.id.btnSort)

        // 지역 클릭 시 지역 선택 바텀시트 출력
        btnFilterRegion.setOnClickListener {
            showRegionBottomSheet(etSearch.text.toString())
        }

        // 날짜 클릭 시 날짜 선택 캘린더 바텀시트 출력
        btnFilterDate.setOnClickListener {
            showDateBottomSheet(etSearch.text.toString())
        }

        // 가격 클릭 시 유/무료 상태 토글 및 리스트 갱신
        btnFilterPrice.setOnClickListener {
            onlyFree = !onlyFree
            btnFilterPrice.text = if (onlyFree) "가격(무료)" else "가격"
            applyAndDisplay(etSearch.text.toString())
        }

        btnSort.text = "정렬(가나다)"

        // 정렬 클릭 시 가나다 -> 역순 -> 추천순으로 모드 전환
        btnSort.setOnClickListener {
            sortMode = when (sortMode) {
                SortMode.NAME_ASC -> SortMode.NAME_DESC
                SortMode.NAME_DESC -> SortMode.RECOMMEND
                SortMode.RECOMMEND -> SortMode.NAME_ASC
            }

            btnSort.text = when (sortMode) {
                SortMode.NAME_ASC -> "정렬(가나다)"
                SortMode.NAME_DESC -> "정렬(역순)"
                SortMode.RECOMMEND -> "정렬(추천순)"
            }

            applyAndDisplay(etSearch.text.toString())
        }

        // 돋보기 버튼 클릭 시 현재 입력된 키워드로 필터링 적용
        btnSearch.setOnClickListener {
            applyAndDisplay(etSearch.text.toString())
        }

        // 하단 마이페이지 버튼  클릭 시 MyPageActivity 호출
        findViewById<android.view.View>(R.id.navMyPage)?.setOnClickListener {
            val intent = Intent(this, MyPageActivity::class.java)
            startActivity(intent)
        }
    }

    // 데이터 내 존재하는 '구' 리스트를 중복 없이 추출하여 표시
    private fun showRegionBottomSheet(keyword: String) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.layout_filter_region, null)
        val listView = view.findViewById<ListView>(R.id.lvRegions)

        // 전체 장소 데이터에서 행정구역 정보만 필터링하여 정렬
        val regions = allPlaces.mapNotNull { it.region }
            .filter { it.contains("구") && it.length < 10 }
            .distinct().sorted()

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, regions)
        listView.adapter = adapter

        // 특정 구를 선택하면 해당 지역으로 필터링 적용 후 바텀시트 닫기
        listView.setOnItemClickListener { _, _, position, _ ->
            selectedRegion = regions[position]
            Toast.makeText(this, "$selectedRegion 선택됨", Toast.LENGTH_SHORT).show()
            applyAndDisplay(keyword)
            dialog.dismiss()
        }
        dialog.setContentView(view)
        dialog.show()
    }

    // CalendarView를 통해 예약 희망 날짜 설정
    private fun showDateBottomSheet(keyword: String) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.layout_filter_date, null)
        val calendar = view.findViewById<CalendarView>(R.id.calendarView)
        val btnReset = view.findViewById<Button>(R.id.btnDateReset)

        // 날짜 클릭 시 해당 시점 저장 및 필터 적용
        calendar.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance()
            cal.set(year, month, dayOfMonth, 0, 0)
            selectedDate = cal.time
            applyAndDisplay(keyword)
            dialog.dismiss()
        }

        // 필터 초기화 버튼 클릭 시 날짜 조건 삭제
        btnReset.setOnClickListener {
            selectedDate = null
            applyAndDisplay(keyword)
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    // 필터링 연산 및 정렬, UI 갱신 수행
    private fun applyAndDisplay(keyword: String) {
        // 대용량 연산을 위해 백그라운드 스레드(IO)에서 비동기 처리
        CoroutineScope(Dispatchers.IO).launch {
            val sdf = SimpleDateFormat("yyyy-MM-dd H:mm", Locale.KOREA)

            // 조건에 따른 데이터 필터링
            var tempResult = allPlaces.filter { place ->
                val matchKeyword = place.serviceName?.contains(keyword, true) == true ||
                        place.placeName?.contains(keyword, true) == true
                val matchRegion = selectedRegion == null || place.region == selectedRegion
                val matchPrice = !onlyFree || place.isFree

                // 선택한 날짜가 장소의 접수 시작일과 종료일 사이에 있는지 계산
                val matchDate = if (selectedDate != null) {
                    try {
                        val start = place.receiptStart?.let { sdf.parse(it) }
                        val end = place.receiptEnd?.let { sdf.parse(it) }
                        (start != null && end != null && !selectedDate!!.before(start) && !selectedDate!!.after(end))
                    } catch (e: Exception) { false }
                } else true

                matchKeyword && matchRegion && matchPrice && matchDate
            }

            val scoreMap: Map<String, Pair<Double, Int>> =
                if (sortMode == SortMode.RECOMMEND) {
                    // DB에서 리뷰 요약 정보(평균 점수, 리뷰 개수)를 가져옴
                    val aggList = AppDatabase.get(this@MainActivity).reviewDao().getAggExcludeNo()
                    // 효율적인 조회를 위해 Map(Key: 장소ID, Value: 점수/개수)으로 변환
                    aggList.associate { it.placeServiceId to (it.avgSatisfaction to it.reviewCount) }
                } else emptyMap()

            // 추천순 우선순위 정렬 실행
            tempResult = when (sortMode) {
                SortMode.NAME_ASC -> tempResult.sortedBy { it.serviceName }
                SortMode.NAME_DESC -> tempResult.sortedByDescending { it.serviceName }

                SortMode.RECOMMEND -> tempResult.sortedWith(
                    // 1순위: 실제 사용자들의 "평균 별점"이 높은 순
                    compareByDescending<Place> { scoreMap[it.serviceId]?.first ?: 0.0 }
                        // 2순위: 별점이 같다면 "리뷰 개수"가 더 많은 순
                        .thenByDescending { scoreMap[it.serviceId]?.second ?: 0 }
                        // 3순위: 모든 조건이 같다면 "장소 이름" 가나다순
                        .thenBy { it.serviceName }
                )
            }

            filteredPlaces = tempResult

            // 연산 결과를 메인으로 전달하여 리사이클러뷰 업데이트
            withContext(Dispatchers.Main) {
                placeAdapter.updateData(filteredPlaces)

                if (filteredPlaces.isEmpty()) {
                    Toast.makeText(this@MainActivity, "검색 결과가 없습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

