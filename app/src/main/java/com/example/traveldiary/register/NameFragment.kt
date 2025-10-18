package com.example.traveldiary.register

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.traveldiary.R

class NameFragment : Fragment() {
    private lateinit var nameInput: EditText
    private lateinit var nextButton: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_name, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nameInput = view.findViewById(R.id.name_input)
        nextButton = view.findViewById(R.id.next_button)

        nextButton.setOnClickListener {
            val username = nameInput.text.toString()

            if (username.isNotBlank()) {
                val bundle = Bundle().apply {
                    putString("username", username)
                }

                val passwordFragment = PasswordFragment().apply {
                    arguments = bundle
                }

                // RegisterActivity에서 프래그먼트 로드
                (activity as? RegisterActivity)?.loadFragment(passwordFragment)
            } else {
                Toast.makeText(context, "이름을 입력하세요.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
