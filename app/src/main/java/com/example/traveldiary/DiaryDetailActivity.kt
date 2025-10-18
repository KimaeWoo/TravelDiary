package com.example.traveldiary

import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2

class DiaryDetailActivity : AppCompatActivity() {

    private lateinit var imagePager: ViewPager2
    private lateinit var imagesAdapter: ImageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_diary_detail)

        // View 초기화
        imagePager = findViewById(R.id.image_pager)

        // Intent 데이터 수신
        val region = intent.getStringExtra("region") ?: "지역 정보 없음"
        val subRegion = intent.getStringExtra("sub_region")
        val date = intent.getStringExtra("date") ?: "날짜 없음"
        val mood = intent.getStringExtra("mood") ?: "기분 정보 없음"
        val weather = intent.getStringExtra("weather") ?: "날씨 정보 없음"
        val content = intent.getStringExtra("content") ?: "내용이 없습니다."
        val images = intent.getStringArrayListExtra("images")

        // 지역 및 세부 지역 설정
        setText(R.id.detail_region, "$region $subRegion")
        // 날짜, 기분, 날씨 설정
        setText(R.id.detail_date, date)
        setText(R.id.detail_mood, "기분: $mood")
        setText(R.id.detail_weather, "날씨: $weather")

        // 내용 설정 (최대 3줄)
        val contentLines = content.split("\n")
        if (contentLines.size >= 1) setText(R.id.detail_content_line1, contentLines[0])
        if (contentLines.size >= 2) setText(R.id.detail_content_line2, contentLines[1])
        if (contentLines.size >= 3) setText(R.id.detail_content_line3, contentLines[2])

        // 이미지 슬라이드 설정
        if (!images.isNullOrEmpty()) {
            setupImagePager(images)
        } else {
            Toast.makeText(this, "이미지가 없습니다.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setText(viewId: Int, text: String) {
        findViewById<TextView>(viewId).text = text
    }

    private fun setupImagePager(images: ArrayList<String>) {
        val imageUris = images.map { Uri.parse(it) }
        imagesAdapter = ImageAdapter().apply {
            updateImages(imageUris)
        }
        imagePager.adapter = imagesAdapter
    }
}
