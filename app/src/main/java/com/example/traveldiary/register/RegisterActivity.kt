package com.example.traveldiary.register

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.traveldiary.db.DatabaseHelper
import com.example.traveldiary.LoginActivity
import com.example.traveldiary.R

// RegisterActivity: 사용자 이름과 비밀번호를 입력받아 회원가입을 처리하는 액티비티
class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // 첫 화면으로 이름 입력 프래그먼트 로드
        if (savedInstanceState == null) {
            loadFragment(NameFragment())
        }
    }

    // 프래그먼트를 교체하는 함수
    fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    // 사용자 정보 저장 함수
    fun saveUserInfo(username: String, password: String, userInfo: String) {
        val dbHelper = DatabaseHelper(this)
        dbHelper.saveUser(username, password, userInfo)  // 실제 사용자 정보를 저장
    }

    // 로그인 화면으로 이동
    fun navigateToLoginActivity(username: String) {
        val intent = Intent(this, LoginActivity::class.java)
        intent.putExtra("username", username)
        startActivity(intent)
        finish()
    }
}
