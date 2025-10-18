package com.example.traveldiary

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.traveldiary.db.DatabaseHelper
import com.example.traveldiary.register.RegisterActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dbHelper = DatabaseHelper(this)

        if (dbHelper.isUserRegistered()) {
            val username = dbHelper.getFirstRegisteredUsername()
            val intent = Intent(this, LoginActivity::class.java).apply {
                putExtra("username", username)
            }
            startActivity(intent)
        } else {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
        finish()
    }
}

