package com.example.traveldiary

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.traveldiary.db.DatabaseHelper
import com.example.traveldiary.models.Diary
import java.io.File
import java.util.Calendar

class WriteDiaryActivity : AppCompatActivity() {

    private lateinit var region: String
    private lateinit var subRegion: String
    private val imageUris = mutableListOf<Uri>()
    private lateinit var dateTextView: TextView
    private lateinit var subRegionEditText: EditText
    private lateinit var moodEditText: EditText
    private lateinit var weatherEditText: EditText
    private lateinit var contentLine1EditText: EditText
    private lateinit var contentLine2EditText: EditText
    private lateinit var contentLine3EditText: EditText

    private val imageAdapter = ImageAdapter()
    private val MAX_IMAGES = 10
    private val IMAGE_PICK_CODE = 1000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_write_diary)

        // 전달된 지역 정보 받아오기
        region = intent.getStringExtra("region") ?: ""
        subRegionEditText = findViewById(R.id.sub_region_edit_text)

        // 지역을 화면에 표시
        val regionTextView = findViewById<TextView>(R.id.region_text_view)
        regionTextView.text = "$region ${subRegionEditText.text}" // 지역과 세부 지역 결합

        // 날짜 선택 설정
        dateTextView = findViewById(R.id.date_text_view)
        dateTextView.setOnClickListener { showDatePickerDialog() }

        // 이미지 업로드 설정
        setupImageUpload()

        // 다른 UI 요소 초기화
        moodEditText = findViewById(R.id.mood_edit_text)
        weatherEditText = findViewById(R.id.weather_edit_text)
        contentLine1EditText = findViewById(R.id.content_line1)
        contentLine2EditText = findViewById(R.id.content_line2)
        contentLine3EditText = findViewById(R.id.content_line3)

        // 제출 버튼 설정
        val submitButton = findViewById<Button>(R.id.submit_button)
        submitButton.setOnClickListener { saveDiary() }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = String.format(
                    "%04d년 %02d월 %02d일", selectedYear, selectedMonth + 1, selectedDay
                )
                dateTextView.text = formattedDate
            },
            year, month, day
        )
        datePickerDialog.show()
    }

    private fun setupImageUpload() {
        val recyclerView = findViewById<RecyclerView>(R.id.image_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = imageAdapter

        val addImageButton = findViewById<Button>(R.id.add_image_button)
        addImageButton.setOnClickListener {
            if (imageUris.size < MAX_IMAGES) {
                openImagePicker()
            }
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        startActivityForResult(Intent.createChooser(intent, "Select Pictures"), IMAGE_PICK_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK) {
            val clipData = data?.clipData
            if (clipData != null) {
                for (i in 0 until clipData.itemCount) {
                    val uri = clipData.getItemAt(i).uri
                    saveImageToRegionFolder(uri)?.let { imageUris.add(it) }
                }
            } else {
                data?.data?.let { uri ->
                    saveImageToRegionFolder(uri)?.let { imageUris.add(it) }
                }
            }
            imageAdapter.updateImages(imageUris)
        }
    }

    private fun saveImageToRegionFolder(uri: Uri): Uri? {
        val regionFolder = getRegionFolder(region)
        val inputStream = contentResolver.openInputStream(uri) ?: return null
        val fileName = getFileNameFromUri(uri)
        val file = File(regionFolder, fileName)
        inputStream.copyTo(file.outputStream())
        inputStream.close()
        return Uri.fromFile(file)
    }

    private fun getRegionFolder(region: String): File {
        val folderName = region.replace(" ", "_")
        val directory = File(filesDir, "images/$folderName")
        if (!directory.exists()) directory.mkdirs()
        return directory
    }

    private fun getFileNameFromUri(uri: Uri): String {
        val projection = arrayOf(MediaStore.Images.Media.DISPLAY_NAME)
        val cursor = contentResolver.query(uri, projection, null, null, null)
        cursor?.use {
            val nameIndex = it.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            if (it.moveToFirst()) {
                return it.getString(nameIndex)
            }
        }
        return "default_image.jpg"
    }

    private fun saveDiary() {
        // subRegion 입력값 가져오기
        subRegion = subRegionEditText.text.toString()

        // 기분, 날씨, 내용 입력값 가져오기
        val mood = moodEditText.text.toString().ifEmpty { "기분 미입력" }
        val weather = weatherEditText.text.toString().ifEmpty { "날씨 미입력" }
        val content = """
            ${contentLine1EditText.text}
            ${contentLine2EditText.text}
            ${contentLine3EditText.text}
        """.trimIndent()

        // 이미지 경로 리스트
        val imagePaths = imageUris.map { it.toString() }

        // 일기 객체 생성
        val diary = Diary(
            region = region,
            subRegion = subRegion,
            date = dateTextView.text.toString(),
            mood = mood,
            weather = weather,
            content = content,
            images = imagePaths
        )

        // 데이터베이스에 저장
        DatabaseHelper(this).saveDiary(diary)

        setResult(RESULT_OK)
        finish()
    }
}
