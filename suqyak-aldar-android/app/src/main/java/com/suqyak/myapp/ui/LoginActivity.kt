package com.suqyak.myapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.suqyak.myapp.Store

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val inputUser = EditText(this).apply {
            hint = "اسم المستخدم (مثلاً: مدير سقياك)"
        }

        val btnLogin = Button(this).apply {
            text = "دخول النظام"
            setOnClickListener {
                val username = inputUser.text.toString().trim().ifEmpty { "admin" }
                Store.saveSession(this@LoginActivity, username)
                startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                finish()
            }
        }

        root.addView(inputUser)
        root.addView(btnLogin)
        setContentView(root)
    }
}
