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

    private lateinit var allPlaces: List<Place>
    private var filteredPlaces: List<Place> = listOf()
    private lateinit var placeAdapter: PlaceAdapter

    private var selectedRegion: String? = null
    private var selectedDate: Date? = null
    private var onlyFree: Boolean = false

    private enum class SortMode { NAME_ASC, NAME_DESC, RECOMMEND }
    private var sortMode: SortMode = SortMode.NAME_ASC

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 데이터 로드
        allPlaces = readPlacesFromCsv(this)
        filteredPlaces = allPlaces

        val rvPlaces = findViewById<RecyclerView>(R.id.rvPlaces)
        placeAdapter = PlaceAdapter(filteredPlaces)
        rvPlaces.layoutManager = LinearLayoutManager(this)
        rvPlaces.adapter = placeAdapter

        val etSearch = findViewById<EditText>(R.id.etSearch)
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
        val btnFilterRegion = findViewById<Button>(R.id.btnFilterRegion)
        val btnFilterDate = findViewById<Button>(R.id.btnFilterDate)
        val btnFilterPrice = findViewById<Button>(R.id.btnFilterPrice)
        val btnSort = findViewById<Button>(R.id.btnSort)

        btnFilterRegion.setOnClickListener {
            showRegionBottomSheet(etSearch.text.toString())
        }

        btnFilterDate.setOnClickListener {
            showDateBottomSheet(etSearch.text.toString())
        }

        btnFilterPrice.setOnClickListener {
            onlyFree = !onlyFree
            btnFilterPrice.text = if (onlyFree) "가격(무료)" else "가격"
            applyAndDisplay(etSearch.text.toString())
        }

        btnSort.text = "정렬(가나다)"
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

        btnSearch.setOnClickListener {
            applyAndDisplay(etSearch.text.toString())
        }

        findViewById<android.view.View>(R.id.navMyPage)?.setOnClickListener {
            val intent = Intent(this, MyPageActivity::class.java)
            startActivity(intent)
        }
    }

    // 위치 필터
    private fun showRegionBottomSheet(keyword: String) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.layout_filter_region, null)
        val listView = view.findViewById<ListView>(R.id.lvRegions)

        val regions = allPlaces.mapNotNull { it.region }
            .filter { it.contains("구") && it.length < 10 }
            .distinct().sorted()

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, regions)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            selectedRegion = regions[position]
            Toast.makeText(this, "$selectedRegion 선택됨", Toast.LENGTH_SHORT).show()
            applyAndDisplay(keyword)
            dialog.dismiss()
        }
        dialog.setContentView(view)
        dialog.show()
    }

    private fun showDateBottomSheet(keyword: String) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.layout_filter_date, null)
        val calendar = view.findViewById<CalendarView>(R.id.calendarView)
        val btnReset = view.findViewById<Button>(R.id.btnDateReset)

        calendar.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance()
            cal.set(year, month, dayOfMonth, 0, 0)
            selectedDate = cal.time
            applyAndDisplay(keyword)
            dialog.dismiss()
        }

        btnReset.setOnClickListener {
            selectedDate = null
            applyAndDisplay(keyword)
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun applyAndDisplay(keyword: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val sdf = SimpleDateFormat("yyyy-MM-dd H:mm", Locale.KOREA)

            var tempResult = allPlaces.filter { place ->
                val matchKeyword = place.serviceName?.contains(keyword, true) == true ||
                        place.placeName?.contains(keyword, true) == true
                val matchRegion = selectedRegion == null || place.region == selectedRegion
                val matchPrice = !onlyFree || place.isFree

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
                    val aggList = AppDatabase.get(this@MainActivity).reviewDao().getAggExcludeNo()
                    aggList.associate { it.placeServiceId to (it.avgSatisfaction to it.reviewCount) }
                } else emptyMap()

            tempResult = when (sortMode) {
                SortMode.NAME_ASC -> tempResult.sortedBy { it.serviceName }
                SortMode.NAME_DESC -> tempResult.sortedByDescending { it.serviceName }

                SortMode.RECOMMEND -> tempResult.sortedWith(
                    compareByDescending<Place> { scoreMap[it.serviceId]?.first ?: 0.0 }  // 평균 만족도
                        .thenByDescending { scoreMap[it.serviceId]?.second ?: 0 }       // 리뷰 개수
                        .thenBy { it.serviceName }                                     // 가나다
                )
            }

            filteredPlaces = tempResult

            withContext(Dispatchers.Main) {
                placeAdapter.updateData(filteredPlaces)

                if (filteredPlaces.isEmpty()) {
                    Toast.makeText(this@MainActivity, "검색 결과가 없습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

