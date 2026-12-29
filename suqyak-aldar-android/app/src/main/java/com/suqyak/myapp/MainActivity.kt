package com.suqyak.myapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.suqyak.myapp.ui.DashboardActivity
import com.suqyak.myapp.ui.LoginActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Store.loadSession(this)
        SuqyakStore.ensureSeedCustomer(this)

        val isLoggedIn = !Store.loggedInUser.isNullOrBlank() || !Store.currentUser.isNullOrBlank()
        val destination = if (isLoggedIn) {
            DashboardActivity::class.java
        } else {
            LoginActivity::class.java
        }

        startActivity(Intent(this, destination))
        finish()
    }
}
