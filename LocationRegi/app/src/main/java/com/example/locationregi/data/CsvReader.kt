package com.example.locationregi.data

import android.content.Context
import com.example.locationregi.model.Place

fun readPlacesFromCsv(context: Context): List<Place> {
    val result = mutableListOf<Place>()

    context.assets.open("seoul_place.csv")
        .bufferedReader()
        .useLines { lines ->
            lines.drop(1).forEachIndexed { index, line ->
                val t = line.split(",").map { it.trim() }

                fun v(i: Int): String? =
                    t.getOrNull(i)?.takeIf { it.isNotBlank() }

                result.add(
                    Place(
                        id = index,
                        serviceType = v(0),
                        serviceId = v(1) ?: "",
                        subCategory = v(2),
                        serviceStatus = v(3),
                        serviceName = v(4),
                        isFree = v(5)?.contains("무료") == true,
                        placeName = v(6),
                        serviceTarget = v(7),
                        reservationUrl = v(8),
                        x = v(9)?.toDoubleOrNull(),
                        y = v(10)?.toDoubleOrNull(),
                        serviceStart = v(11),
                        serviceEnd = v(12),
                        receiptStart = v(13),
                        receiptEnd = v(14),
                        region = v(15),
                        imageUrl = v(16),
                        description = v(17),
                        phone = v(18),
                        useStartTime = v(19),
                        useEndTime = v(20),
                        cancelBase = v(21),
                        cancelDay = v(22)
                    )
                )
            }
        }
    return result
}