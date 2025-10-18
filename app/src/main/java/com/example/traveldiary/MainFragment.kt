import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.example.traveldiary.R
import com.example.traveldiary.RegionFragment
import com.example.traveldiary.db.DatabaseHelper
import com.example.traveldiary.models.Diary
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

class MainFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_main, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 사용자 이름 텍스트 설정
        val userNameTextView: TextView = view.findViewById(R.id.user_name)
        val username = arguments?.getString("username") ?: ""
        val formattedText = getString(R.string.user_map_format, username)
        userNameTextView.text = formattedText

        // 여행 이야기 들려주기 버튼 클릭 시 RegionFragment로 이동
        val tellStoryButton: Button = view.findViewById(R.id.tell_story_button)
        tellStoryButton.setOnClickListener {
            // Fragment 전환 시 애니메이션 설정
            parentFragmentManager.beginTransaction()
                .setCustomAnimations(
                    R.anim.fade_in,
                    R.anim.fade_out,
                    R.anim.pop_enter,
                    R.anim.pop_exit
                )
                .replace(R.id.fragment_container, RegionFragment())
                .addToBackStack(null)
                .commit()
        }

        // JSON 데이터 기반으로 DB에 삽입하는 버튼 설정
        val insertJsonDataButton: Button = view.findViewById(R.id.btn_insert_json_data)
        insertJsonDataButton.setOnClickListener {
            insertDataFromJson()
        }
    }

    // JSON 데이터를 데이터베이스에 삽입하는 메서드
    private fun insertDataFromJson() {
        val jsonString = """
            [
                {
                    "content": "오늘은 제주도 일정 중 효리네 민박 배경이였던 소길별하에 갔다\n이쁜게 잔뜩 있었고 현무암 모양 컵이랑 파란색 양말도 샀다 \n귀여운 고양이들과, 폭우 속에서 낭만있게 하루가 지나갔다",
                    "date": "2024년 06월 27일",
                    "id": 1,
                    "images": "a_1\na_2\na_3\na_4",
                    "mood": "최고 좋음 😆",
                    "region": "제주도",
                    "sub_region": "",
                    "weather": "비 많이 옴"
                },
                {
                    "content": "이 날은 학술대회 발표를 여수에서 진행 후 하게 된 여수 여행~\n학술대회 결과가 아쉬워서 여수의 맛집들로 마음을 달래고자\n여수의 제철 음식인 하모를 먹으러갔음~~ 그 다음부턴 취해서 기억 안남~",
                    "date": "2024년 07월 12일",
                    "id": 2,
                    "images": "b_1\nb_2\nb_3\nb_4",
                    "mood": "안좋았다가 좋아짐 🤣",
                    "region": "전라남도",
                    "sub_region": "여수",
                    "weather": "맑은 날씨"
                },
                {
                    "content": "강원도 태백으로 가족 여행~ 구름 한 점 없는 쨍쨍한 날씨가 다 한 여행👍🏻\n그리고 구문소의 에메랄드빛 강물은 잊지 못할 것 같다 어디서 볼 수 없는 아름다운 풍경!\n그리고 구문소의 에메랄드빛 강물은 잊지 못할 것 같다 어디서 볼 수 없는 아름다운 풍경!",
                    "date": "2024년 06월 09일",
                    "id": 3,
                    "images": "c_1\nc_2\nc_3\nc_4",
                    "mood": "매우 좋음😁",
                    "region": "강원도",
                    "sub_region": "태백",
                    "weather": "햇빛 쨍쨍"
                },
                {
                    "content": "강원도 속초로 친구들과 떠난 첫 여행이었다! 수산시장 가서 장도 보는데 시장 인심이 좋았다.\n바다로 넘어가니 날씨가 너무 좋아 바닷가에 비치는 윤슬이 대박~!! 열심히 사진 찍다보니 시간이 다 가서 바로 저녁을 먹었지~\n바다로 넘어가니 날씨가 너무 좋아 바닷가에 비치는 윤슬이 대박~!! 열심히 사진 찍다보니 시간이 다 가서 바로 저녁을 먹었지~",
                    "date": "2024년 04월 23일",
                    "id": 4,
                    "images": "d_1\nd_2\nd_3\nd_4",
                    "mood": "조금 짜증😔",
                    "region": "강원도",
                    "sub_region": "속초\t",
                    "weather": "매우 맑음"
                }
            ]
        """
        try {
            val dbHelper = DatabaseHelper(requireContext())
            val lastId = dbHelper.getLastDiaryId()

            val jsonArray = JSONArray(jsonString)
            var currentId = lastId + 1

            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)

                val imagesList = jsonObject.getString("images").split("\n").map { imageName ->
                    // drawable 리소스에서 이미지 ID 가져오기
                    val resourceId = resources.getIdentifier(imageName, "drawable", requireContext().packageName)
                    if (resourceId == 0) {
                        throw IllegalArgumentException("이미지 리소스를 찾을 수 없습니다: $imageName")
                    }
                    // 이미지 경로를 DB에 저장하려면 경로를 포함하는 문자열을 사용
                    "android.resource://${requireContext().packageName}/drawable/$imageName"
                }

                val diary = Diary(
                    id = currentId,
                    region = jsonObject.getString("region"),
                    subRegion = jsonObject.optString("sub_region", ""),
                    date = jsonObject.getString("date"),
                    mood = jsonObject.getString("mood"),
                    weather = jsonObject.getString("weather"),
                    content = jsonObject.getString("content"),
                    images = imagesList
                )
                dbHelper.saveDiary(diary)
                currentId++
            }

            Toast.makeText(requireContext(), "JSON 데이터가 성공적으로 DB에 저장되었습니다.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "데이터 삽입 중 오류 발생: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
