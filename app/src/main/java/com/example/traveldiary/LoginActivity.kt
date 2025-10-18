package com.example.traveldiary

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.traveldiary.db.DatabaseHelper

class LoginActivity : AppCompatActivity() {
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        dbHelper = DatabaseHelper(this)

        val username = intent.getStringExtra("username") ?: ""

        val passwordInput1: EditText = findViewById(R.id.password_input_1)
        val passwordInput2: EditText = findViewById(R.id.password_input_2)
        val passwordInput3: EditText = findViewById(R.id.password_input_3)
        val passwordInput4: EditText = findViewById(R.id.password_input_4)
        val passwordInput5: EditText = findViewById(R.id.password_input_5)
        val passwordInput6: EditText = findViewById(R.id.password_input_6)
        val loginButton: Button = findViewById(R.id.login_button)
        //val viewUserInfoButton: Button = findViewById(R.id.view_user_info_button)
        //val deleteUserButton: Button = findViewById(R.id.delete_user_button)

        // 비밀번호 입력 필드 설정
        val inputs = arrayOf(
            passwordInput1,
            passwordInput2,
            passwordInput3,
            passwordInput4,
            passwordInput5,
            passwordInput6
        )

        // 자동 포커스 이동 및 로그인 처리
        for (i in inputs.indices) {
            inputs[i].addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1) {
                        if (i < inputs.size - 1) {
                            inputs[i + 1].requestFocus()
                        } else {
                            loginButton.performClick()
                        }
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
        }

        // 첫 번째 비밀번호 입력 필드에 포커스 요청
        passwordInput1.requestFocus()

        // 로그인 버튼 클릭 리스너
        loginButton.setOnClickListener {
            val password = inputs.joinToString(separator = "") { it.text.toString() }
            val storedPassword = dbHelper.getUser(username)
            if (password == storedPassword) {
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("username", username)
                }
                startActivity(intent)
                finish()
            } else {
                showToast("비밀번호가 틀렸습니다.")
            }
        }
        /*
        // 사용자 정보 보기 버튼 클릭 리스너
        viewUserInfoButton.setOnClickListener {
            val userInfo = dbHelper.getUserInfo(username)
            if (userInfo != null) {
                showToast("저장된 사용자 정보: $userInfo")
                Log.d("UserInfo", "User Info for $username: $userInfo")
            } else {
                showToast("사용자 정보를 찾을 수 없습니다.")
            }
        }

        // 삭제 버튼 클릭 리스너
        deleteUserButton.setOnClickListener {
            dbHelper.deleteAllUsers()
            showToast("모든 사용자 정보가 삭제되었습니다.")
        }
        */
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
