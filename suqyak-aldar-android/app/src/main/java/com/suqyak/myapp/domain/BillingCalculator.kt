package com.suqyak.myapp.domain

import kotlin.math.roundToLong

data class BillingBreakdown(
    val liters: Double,
    val pricePerLiter: Double,
    val subtotal: Long,
    val deliveryFee: Long,
    val commissionAmount: Long,
    val totalAmount: Long
)

object BillingCalculator {

    fun calculate(
        liters: Double,
        pricePerLiter: Double,
        deliveryFee: Long = 0L,
        commissionRatePercent: Double = 0.0
    ): BillingBreakdown {
        val safeLiters = liters.coerceAtLeast(0.0)
        val safePrice = pricePerLiter.coerceAtLeast(0.0)
        val subtotal = (safeLiters * safePrice).roundToLong()
        val commission = (subtotal * (commissionRatePercent.coerceAtLeast(0.0) / 100.0)).roundToLong()
        val total = subtotal + deliveryFee.coerceAtLeast(0L)

        return BillingBreakdown(
            liters = safeLiters,
            pricePerLiter = safePrice,
            subtotal = subtotal,
            deliveryFee = deliveryFee.coerceAtLeast(0L),
            commissionAmount = commission,
            totalAmount = total
        )
    }
}
