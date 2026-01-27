package com.example.locationregi.model

data class Place(
    val id: Int,
    val serviceType: String?, // A
    val serviceId: String,    // B
    val subCategory: String?, // C
    val serviceStatus: String?, // D
    val serviceName: String?, // E
    val isFree: Boolean,      // F
    val placeName: String?,   // G
    val serviceTarget: String?, // H
    val reservationUrl: String?, // I
    val x: Double?,           // J
    val y: Double?,           // K
    val serviceStart: String?, // L
    val serviceEnd: String?,   // M
    val receiptStart: String?, // N
    val receiptEnd: String?,   // O
    val region: String?,       // P
    val imageUrl: String?,     // Q
    val description: String?, // R
    val phone: String?,        // S
    val useStartTime: String?, // T
    val useEndTime: String?,   // U
    val cancelBase: String?,   // V
    val cancelDay: String?     // W
)