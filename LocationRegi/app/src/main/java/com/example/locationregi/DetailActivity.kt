package com.example.locationregi

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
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

        // 전달받은 값 가져오기
        placeId = intent.getIntExtra("placeId", -1)
        serviceId = intent.getStringExtra("serviceId")

        val place = readPlacesFromCsv(this).find { it.id == placeId }

        place?.let {
            findViewById<TextView>(R.id.tvDetailServiceName).text = it.serviceName
            findViewById<TextView>(R.id.tvDetailPlaceName).text = it.placeName
            findViewById<TextView>(R.id.tvDetailPrice).text = if (it.isFree) "무료" else "유료"
            findViewById<TextView>(R.id.tvDetailStatus).text = "상태: ${it.serviceStatus}"
            findViewById<TextView>(R.id.tvDetailDescription).text = it.description

            x = it.x ?: 0.0
            y = it.y ?: 0.0
            placeName = it.placeName

            if (serviceId.isNullOrBlank()) serviceId = it.serviceId
        }

        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        val btnWriteReview = findViewById<android.widget.Button>(R.id.btnWriteReview)
        btnWriteReview.setOnClickListener {
            val url = "https://www.google.com"
            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
            startActivity(intent)
        }

        // 지도
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        if (x != 0.0 && y != 0.0) {
            val location = LatLng(y, x)
            googleMap.addMarker(MarkerOptions().position(location).title(placeName))
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
        }
    }
}


