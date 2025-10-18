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

class PasswordFragment : Fragment() {
    private lateinit var passwordInput1: EditText
    private lateinit var passwordInput2: EditText
    private lateinit var passwordInput3: EditText
    private lateinit var passwordInput4: EditText
    private lateinit var passwordInput5: EditText
    private lateinit var passwordInput6: EditText
    private lateinit var nextButton: Button
    private lateinit var backButton: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_password, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        passwordInput1 = view.findViewById(R.id.password_input_1)
        passwordInput2 = view.findViewById(R.id.password_input_2)
        passwordInput3 = view.findViewById(R.id.password_input_3)
        passwordInput4 = view.findViewById(R.id.password_input_4)
        passwordInput5 = view.findViewById(R.id.password_input_5)
        passwordInput6 = view.findViewById(R.id.password_input_6)
        nextButton = view.findViewById(R.id.next_button)
        backButton = view.findViewById(R.id.back_button)

        val inputs = arrayOf(
            passwordInput1,
            passwordInput2,
            passwordInput3,
            passwordInput4,
            passwordInput5,
            passwordInput6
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

        nextButton.setOnClickListener {
            val password = inputs.joinToString(separator = "") { it.text.toString() }
            val username = arguments?.getString("username") ?: return@setOnClickListener

            if (password.length == 6) {
                val bundle = Bundle().apply {
                    putString("username", username)
                    putString("password", password)
                }
                val confirmFragment = PasswordConfirmFragment().apply {
                    arguments = bundle
                }
                (activity as? RegisterActivity)?.loadFragment(confirmFragment)
            } else {
                // 비밀번호 길이가 6이 아닌 경우 사용자에게 알림
                Toast.makeText(context, "비밀번호는 6자리여야 합니다.", Toast.LENGTH_SHORT).show()
            }
        }

        backButton.setOnClickListener {
            parentFragmentManager.popBackStack() // 이전 프래그먼트로 돌아가기
        }

        passwordInput1.requestFocus() // 첫 번째 입력 칸에 포커스 설정
    }
}


