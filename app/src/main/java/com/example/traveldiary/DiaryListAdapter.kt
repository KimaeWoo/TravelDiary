// DiaryListAdapter.kt
package com.example.traveldiary

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.traveldiary.models.Diary

class DiaryListAdapter(
    private val diaries: List<Diary>,
    private var showCheckBoxes: Boolean,
    private val onItemCheckedChanged: (Diary, Boolean) -> Unit
) : RecyclerView.Adapter<DiaryListAdapter.DiaryViewHolder>() {

    private val selectedItems = mutableSetOf<Diary>()

    // selectMode 상태 갱신 메서드
    fun setSelectMode(selectMode: Boolean) {
        showCheckBoxes = selectMode
        selectedItems.clear() // 선택된 항목 초기화
        notifyDataSetChanged() // 리스트 전체 갱신
    }


    inner class DiaryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val diaryImage: ImageView = itemView.findViewById(R.id.diary_image)
        val diaryDate: TextView = itemView.findViewById(R.id.diary_date)
        val checkBox: CheckBox = itemView.findViewById(R.id.diary_checkbox)

        init {
            // 체크박스 선택 변경 이벤트 처리
            checkBox.setOnCheckedChangeListener { _, isChecked ->
                val diary = diaries[adapterPosition]
                if (isChecked) {
                    selectedItems.add(diary)
                } else {
                    selectedItems.remove(diary)
                }
                onItemCheckedChanged(diary, isChecked)
            }

            // 항목 클릭 이벤트 처리: 일기 상세 페이지로 이동
            itemView.setOnClickListener {
                val context = itemView.context
                val diary = diaries[adapterPosition]

                // Intent를 생성하고 일기 정보를 담아서 전달
                val intent = Intent(context, DiaryDetailActivity::class.java).apply {
                    putExtra("region", diary.region)
                    putExtra("sub_region", diary.subRegion)
                    putExtra("date", diary.date)
                    putExtra("mood", diary.mood)
                    putExtra("weather", diary.weather)
                    putExtra("content", diary.content)
                    putStringArrayListExtra("images", ArrayList(diary.images))
                }
                // 일기 상세 페이지로 이동
                context.startActivity(intent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DiaryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.diary_list_item, parent, false)
        return DiaryViewHolder(view)
    }

    override fun onBindViewHolder(holder: DiaryViewHolder, position: Int) {
        val diary = diaries[position]
        val context = holder.diaryImage.context

        // 이미지 로딩
        if (diary.images.isNotEmpty()) {
            val imageUri = Uri.parse(diary.images[0])
            Glide.with(context)
                .load(imageUri)
                .placeholder(R.drawable.default_image)
                .into(holder.diaryImage)
        } else {
            holder.diaryImage.setImageResource(R.drawable.default_image)
        }

        // 날짜 표시
        holder.diaryDate.text = diary.date

        // 체크박스 가시성 설정
        holder.checkBox.visibility = if (showCheckBoxes) View.VISIBLE else View.GONE
        holder.checkBox.isChecked = selectedItems.contains(diary)
    }

    override fun getItemCount(): Int {
        return diaries.size
    }

    fun getSelectedItems() = selectedItems.toList()

    fun addSelectedItem(diary: Diary) {
        if (!selectedItems.contains(diary)) {
            selectedItems.add(diary)
            notifyItemChanged(diaries.indexOf(diary)) // 선택된 항목만 갱신
        }
    }

    fun removeSelectedItem(diary: Diary) {
        if (selectedItems.contains(diary)) {
            selectedItems.remove(diary)
            notifyItemChanged(diaries.indexOf(diary)) // 선택된 항목만 갱신
        }
    }

}
