package com.example.traveldiary.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.traveldiary.models.Diary

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "travel_diary.db"  // DB 이름
        private const val DATABASE_VERSION = 8 // DB 버전

        // 사용자 테이블
        private const val TABLE_USERS = "users"
        private const val COLUMN_USERNAME = "username"
        private const val COLUMN_PASSWORD = "password"
        private const val COLUMN_USER_INFO = "user_info"

        // 일기 테이블
        private const val TABLE_DIARIES = "diaries"
        private const val COLUMN_ID = "id"
        private const val COLUMN_REGION = "region"
        private const val COLUMN_SUB_REGION = "sub_region"
        private const val COLUMN_DATE = "date"
        private const val COLUMN_MOOD = "mood"
        private const val COLUMN_WEATHER = "weather"
        private const val COLUMN_CONTENT = "content"
        private const val COLUMN_IMAGES = "images"
    }

    // 테이블 생성
    override fun onCreate(db: SQLiteDatabase?) {
        val createUserTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USERNAME TEXT PRIMARY KEY,
                $COLUMN_PASSWORD TEXT,
                $COLUMN_USER_INFO TEXT
            )
        """

        val createDiaryTable = """
            CREATE TABLE $TABLE_DIARIES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_REGION TEXT,
                $COLUMN_SUB_REGION TEXT,
                $COLUMN_DATE TEXT,
                $COLUMN_MOOD TEXT,
                $COLUMN_WEATHER TEXT,
                $COLUMN_CONTENT TEXT,
                $COLUMN_IMAGES TEXT
            )
        """

        db?.execSQL(createUserTable)
        db?.execSQL(createDiaryTable)
    }

    // 데이터베이스 버전 변경 시 테이블 재생성
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_DIARIES")
        onCreate(db)
    }
    // 사용자 정보 가져오기
    fun getUser(username: String): String? {
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_PASSWORD),
            "$COLUMN_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )
        val password: String?
        if (cursor.moveToFirst()) {
            password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
        } else {
            password = null
        }
        cursor.close()
        return password
    }
    // 사용자 저장
    fun saveUser(username: String, password: String, userInfo: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USERNAME, username)
            put(COLUMN_PASSWORD, password)
            put(COLUMN_USER_INFO, userInfo)
        }
        db.insert(TABLE_USERS, null, values)
    }
    // 사용자 정보 가져오기
    fun getUserInfo(username: String): String? {
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_INFO),
            "$COLUMN_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )
        val userInfo: String?
        if (cursor.moveToFirst()) {
            userInfo = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_INFO))
        } else {
            userInfo = null
        }
        cursor.close()
        return userInfo
    }

    // 모든 사용자 삭제
    fun deleteAllUsers() {
        val db = writableDatabase
        db.delete(TABLE_USERS, null, null)
    }
    // 사용자 등록 여부 확인
    fun isUserRegistered(): Boolean {
        val db = readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_USERS", null)
        var isRegistered = false
        if (cursor.moveToFirst()) {
            isRegistered = cursor.getInt(0) > 0
        }
        cursor.close()
        return isRegistered
    }

    // 첫 번째 등록된 사용자 이름 가져오기
    fun getFirstRegisteredUsername(): String? {
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USERNAME),
            null, null, null, null,
            "$COLUMN_USERNAME ASC", "1"
        )
        val username: String?
        if (cursor.moveToFirst()) {
            username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME))
        } else {
            username = null
        }
        cursor.close()
        return username
    }

    // 일기 저장
    fun saveDiary(diary: Diary) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_REGION, diary.region)
            put(COLUMN_SUB_REGION, diary.subRegion)
            put(COLUMN_DATE, diary.date)
            put(COLUMN_MOOD, diary.mood)
            put(COLUMN_WEATHER, diary.weather)
            put(COLUMN_CONTENT, diary.content)
            put(COLUMN_IMAGES, diary.images.joinToString(","))
        }
        db.insert(TABLE_DIARIES, null, values)
    }
    // 일기 업데이트
    fun updateDiary(diary: Diary) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_REGION, diary.region)
            put(COLUMN_SUB_REGION, diary.subRegion)
            put(COLUMN_DATE, diary.date)
            put(COLUMN_MOOD, diary.mood)
            put(COLUMN_WEATHER, diary.weather)
            put(COLUMN_CONTENT, diary.content)
            put(COLUMN_IMAGES, diary.images.joinToString(","))
        }
        db.update(TABLE_DIARIES, values, "$COLUMN_ID = ?", arrayOf(diary.id.toString()))
    }
    // 지역에 따른 일기 리스트 불러오기
    fun getDiariesByRegion(region: String): List<Diary> {
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLE_DIARIES,
            null,  // 모든 컬럼 선택
            "$COLUMN_REGION = ?",  // 조건
            arrayOf(region),
            null, null, null
        )

        val diaryList = mutableListOf<Diary>()
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val region = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REGION))
                val subRegion = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUB_REGION))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                val mood = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOOD))
                val weather = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEATHER))
                val content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT))
                val images = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGES)).split(",")

                val diary = Diary(id, region, subRegion, date, mood, weather, content, images)
                diaryList.add(diary)
            } while (cursor.moveToNext())
        }

        cursor.close()
        return diaryList
    }

    // 일기 삭제
    fun deleteDiary(id: Int) {
        val db = writableDatabase
        db.delete(TABLE_DIARIES, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }
    fun getLastDiaryId(): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT MAX(id) FROM diaries", null)
        cursor?.moveToFirst()
        val lastId = cursor?.getInt(0) ?: 0  // 마지막 id가 없으면 0을 반환
        cursor?.close()
        return lastId
    }
}
