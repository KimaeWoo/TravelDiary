// DiaryListActivity.kt
package com.example.traveldiary

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.traveldiary.db.DatabaseHelper
import com.example.traveldiary.models.Diary

class DiaryListActivity : AppCompatActivity() {

    private lateinit var region: String
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DiaryListAdapter
    private var isInSelectMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diary_list)

        region = intent.getStringExtra("region") ?: ""

        // UI 요소들 초기화
        val selectDeleteButton: Button = findViewById(R.id.delete_selected_button)
        val completeDeleteButton: Button = findViewById(R.id.complete_delete_button)
        recyclerView = findViewById(R.id.diary_list_recycler_view)

        // 일기 리스트 로드
        loadDiaryList()

        // 일기 작성 버튼
        val writeDiaryButton: Button = findViewById(R.id.write_diary_button)
        writeDiaryButton.setOnClickListener {
            val intent = Intent(this, WriteDiaryActivity::class.java)
            intent.putExtra("region", region)
            startActivityForResult(intent, WRITE_DIARY_REQUEST_CODE)
        }

        // 선택 삭제 버튼 클릭 리스너
        selectDeleteButton.setOnClickListener {
            if (isInSelectMode) {
                // 선택 삭제 모드 종료
                exitSelectMode()
            } else {
                // 선택 삭제 모드 시작
                enterSelectMode()
            }
        }

        // 완료 버튼 클릭 리스너
        completeDeleteButton.setOnClickListener {
            deleteSelectedDiaries()
        }
    }

    private fun loadDiaryList() {
        val dbHelper = DatabaseHelper(this)
        val diaryList = dbHelper.getDiariesByRegion(region)

        // RecyclerView와 GridLayoutManager를 설정하여 diaryList를 표시
        recyclerView.layoutManager = GridLayoutManager(this, 3) // 3개씩 나열
        adapter = DiaryListAdapter(diaryList, isInSelectMode) { diary, isChecked ->
            // 체크박스 변경 시 호출되는 콜백
            if (isChecked) {
                // 선택된 항목 추가
                adapter.addSelectedItem(diary)
            } else {
                // 선택된 항목 제거
                adapter.removeSelectedItem(diary)
            }
        }
        recyclerView.adapter = adapter
    }

    private fun enterSelectMode() {
        isInSelectMode = true
        findViewById<Button>(R.id.delete_selected_button).text = "취소"
        findViewById<Button>(R.id.complete_delete_button).visibility = View.VISIBLE
        adapter.setSelectMode(true) // 어댑터의 selectMode 상태 갱신
    }

    private fun exitSelectMode() {
        isInSelectMode = false
        findViewById<Button>(R.id.delete_selected_button).text = "선택 삭제"
        findViewById<Button>(R.id.complete_delete_button).visibility = View.GONE
        adapter.setSelectMode(false) // 어댑터의 selectMode 상태 갱신
    }

    private fun deleteSelectedDiaries() {
        val dbHelper = DatabaseHelper(this)
        val selectedDiaries = adapter.getSelectedItems()
        for (diary in selectedDiaries) {
            dbHelper.deleteDiary(diary.id)
        }
        // 삭제 후 리스트 갱신
        loadDiaryList()
        exitSelectMode()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == WRITE_DIARY_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            // 일기 작성 후 돌아왔을 때 리스트 갱신
            loadDiaryList()
        }
    }

    companion object {
        const val WRITE_DIARY_REQUEST_CODE = 1
    }
}
