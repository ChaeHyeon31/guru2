package com.example.locationregi

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.locationregi.data.readPlacesFromCsv
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions


class DetailActivity : AppCompatActivity(), OnMapReadyCallback {

    private var placeId: Int = -1
    private var serviceId: String? = null
    private var x: Double = 0.0
    private var y: Double = 0.0
    private var placeName: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // Intent를 통해 이전 화면에서 넘겨준 ID 값들을 추출
        placeId = intent.getIntExtra("placeId", -1)
        serviceId = intent.getStringExtra("serviceId")

        // CSV 원본 데이터셋에서 전달받은 placeId와 일치하는 항목을 검색
        val place = readPlacesFromCsv(this).find { it.id == placeId }

        // 찾은 데이터를 기반으로 텍스트뷰 및 지도 좌표 정보를 설정
        place?.let {
            findViewById<TextView>(R.id.tvDetailServiceName).text = it.serviceName
            findViewById<TextView>(R.id.tvDetailPlaceName).text = it.placeName
            // 유/무료 여부에 따라 텍스트 분기 처리
            findViewById<TextView>(R.id.tvDetailPrice).text = if (it.isFree) "무료" else "유료"
            findViewById<TextView>(R.id.tvDetailStatus).text = "상태: ${it.serviceStatus}"
            findViewById<TextView>(R.id.tvDetailDescription).text = it.description

            // 지도 표시를 위한 좌표값과 장소명 변수에 할당
            x = it.x ?: 0.0
            y = it.y ?: 0.0
            placeName = it.placeName

            if (serviceId.isNullOrBlank()) serviceId = it.serviceId
        }

        // 상단 뒤로가기 버튼 클릭 시 현재 상세 화면 종료 및 이전 화면 복귀
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        // 예약하기 클릭 시 해당 시설의 공식 예약 웹사이트로 연결
        val btnToReserve = findViewById<android.widget.Button>(R.id.btnToReserve)
        btnToReserve.setOnClickListener {
            val url = "https://www.google.com"
            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
            startActivity(intent)
        }

        // 지도
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        // 좌표값이 유효한 경우(0.0이 아닌 경우)에만 지도에 마커 표시
        if (x != 0.0 && y != 0.0) {
            val location = LatLng(y, x)
            // 해당 위치에 장소명을 타이틀로 가지는 마커 추가
            googleMap.addMarker(MarkerOptions().position(location).title(placeName))
            // 카메라를 해당 위치로 이동시키고 줌 레벨을 15단계(상세 보기)로 설정
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
        }
    }
}


