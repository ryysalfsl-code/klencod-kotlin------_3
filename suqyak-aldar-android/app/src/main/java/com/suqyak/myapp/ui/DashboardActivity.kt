package com.suqyak.myapp.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.suqyak.myapp.Store
import com.suqyak.myapp.StoredInvoice
import com.suqyak.myapp.SuqyakStore
import com.suqyak.myapp.domain.BillingCalculator

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val customers = Store.getCustomers(this)
        val firstCustomer = customers.firstOrNull()
        val zone = SuqyakStore.defaultZones.first()
        val calc = BillingCalculator.calculate(
            liters = 1000.0,
            pricePerLiter = zone.pricePerLiter,
            deliveryFee = 0L,
            commissionRatePercent = zone.commissionPercent
        )

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val tvInfo = TextView(this).apply {
            text = buildString {
                appendLine("سقياك لدارك — لوحة الإدارة")
                appendLine("المستخدم: ${Store.loggedInUser ?: "غير مسجل"}")
                appendLine("العميل: ${firstCustomer?.name ?: "لا يوجد"}")
                appendLine("فاتورة 1000 لتر (${zone.name}): ${calc.totalAmount} | عمولة: ${calc.commissionAmount}")
            }
        }

        val btnSaveInvoice = Button(this).apply {
            text = "تسجيل فاتورة تجريبية"
            setOnClickListener {
                val custId = firstCustomer?.id ?: "CUST-001"
                Store.addInvoice(
                    this@DashboardActivity,
                    StoredInvoice(
                        id = "INV-${System.currentTimeMillis()}",
                        customerId = custId,
                        liters = calc.liters,
                        totalAmount = calc.totalAmount,
                        commissionAmount = calc.commissionAmount,
                        createdAt = System.currentTimeMillis()
                    )
                )
                tvInfo.append("\nتم حفظ الفاتورة محلياً.")
            }
        }

        val btnWhatsApp = Button(this).apply {
            text = "إرسال كشف عبر واتساب"
            setOnClickListener {
                val phone = firstCustomer?.phone ?: ""
                val msg = Uri.encode("كشف سقياك لدارك: إجمالي الفاتورة ${calc.totalAmount}")
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$phone?text=$msg"))
                startActivity(intent)
            }
        }

        root.addView(tvInfo)
        root.addView(btnSaveInvoice)
        root.addView(btnWhatsApp)
        setContentView(root)
    }
}
