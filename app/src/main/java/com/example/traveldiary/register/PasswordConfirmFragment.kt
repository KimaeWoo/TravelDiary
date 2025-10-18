package com.example.traveldiary.register

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.traveldiary.R

class PasswordConfirmFragment : Fragment() {
    private lateinit var confirmPasswordInput1: EditText
    private lateinit var confirmPasswordInput2: EditText
    private lateinit var confirmPasswordInput3: EditText
    private lateinit var confirmPasswordInput4: EditText
    private lateinit var confirmPasswordInput5: EditText
    private lateinit var confirmPasswordInput6: EditText
    private lateinit var confirmButton: Button
    private lateinit var backButton: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_password_confirm, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        confirmPasswordInput1 = view.findViewById(R.id.confirm_password_input_1)
        confirmPasswordInput2 = view.findViewById(R.id.confirm_password_input_2)
        confirmPasswordInput3 = view.findViewById(R.id.confirm_password_input_3)
        confirmPasswordInput4 = view.findViewById(R.id.confirm_password_input_4)
        confirmPasswordInput5 = view.findViewById(R.id.confirm_password_input_5)
        confirmPasswordInput6 = view.findViewById(R.id.confirm_password_input_6)
        confirmButton = view.findViewById(R.id.confirm_button)
        backButton = view.findViewById(R.id.back_button)

        val inputs = arrayOf(
            confirmPasswordInput1,
            confirmPasswordInput2,
            confirmPasswordInput3,
            confirmPasswordInput4,
            confirmPasswordInput5,
            confirmPasswordInput6
        )

        for (i in inputs.indices) {
            inputs[i].addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && i < inputs.size - 1) {
                        inputs[i + 1].requestFocus()
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
        }

        confirmButton.setOnClickListener {
            val confirmPassword = inputs.joinToString(separator = "") { it.text.toString() }
            val username = arguments?.getString("username") ?: return@setOnClickListener
            val password = arguments?.getString("password") ?: return@setOnClickListener

            if (confirmPassword == password) {
                // 예: 사용자가 입력한 정보를 받아서 userInfo로 저장
                val userInfo = "Username: $username\nPassword: $password"
                (activity as? RegisterActivity)?.saveUserInfo(username, password, userInfo)
                (activity as? RegisterActivity)?.navigateToLoginActivity(username)
            } else {
                Toast.makeText(context, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
            }
        }

        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        confirmPasswordInput1.requestFocus()
    }

}

