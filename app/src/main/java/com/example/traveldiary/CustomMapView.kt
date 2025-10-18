package com.example.traveldiary

import android.content.Context
import android.graphics.*
import android.graphics.drawable.AnimationDrawable
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.sqrt

class CustomMapView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    private val paint = Paint().apply {
        style = Paint.Style.STROKE
        color = Color.BLUE
        strokeWidth = 5f
    }

    // 각 지역을 Path로 정의
    private val gangwonPath = Path()
    private val gyeonggiPath = Path()
    private val gyeongsangbukPath = Path()
    private val gyeongsangnamPath = Path()
    private val jeollanamPath = Path()
    private val jeollabukPath = Path()
    private val jejuPath = Path()
    private val chungchungnamPath = Path()
    private val chungchungbukPath = Path()

    private val regionPaths = mapOf(
        Region.강원도 to gangwonPath,
        Region.경기도 to gyeonggiPath,
        Region.경상남도 to gyeongsangnamPath,
        Region.경상북도 to gyeongsangbukPath,
        Region.전라남도 to jeollanamPath,
        Region.전라북도 to jeollabukPath,
        Region.제주도 to jejuPath,
        Region.충청남도 to chungchungnamPath,
        Region.충청북도 to chungchungbukPath
    )

    // 구역 터치 이벤트 리스너
    interface OnRegionTouchListener {
        fun onRegionTouched(region: Region)
    }

    private var onRegionTouchListener: OnRegionTouchListener? = null

    fun setOnRegionTouchListener(listener: OnRegionTouchListener) {
        onRegionTouchListener = listener
    }

    // 각 구역 이름 Enum
    enum class Region {
        강원도, 경기도, 경상남도, 경상북도, 전라남도, 전라북도, 제주도, 충청남도, 충청북도
    }


    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        // 각 Path 정의 (임의로 경계선을 설정한 상태)
        gangwonPath.apply {
            moveTo(465f, 183f)
            lineTo(582f, 308f)
            lineTo(552f, 368f)
            lineTo(620f, 428f)
            lineTo(597f, 542f)
            lineTo(846f, 598f)
            lineTo(978f, 610f)
            lineTo(1012f, 572f)
            lineTo(786f, 107f)
            close()
        }

        gyeonggiPath.apply {
            moveTo(446f, 192f)
            lineTo(568f, 308f)
            lineTo(542f, 364f)
            lineTo(550f, 394f)
            lineTo(606f, 432f)
            lineTo(582f, 544f)
            lineTo(466f, 612f)
            lineTo(352f, 594f)
            lineTo(288f, 492f)
            lineTo(296f, 332f)
            close()
        }

        gyeongsangbukPath.apply {
            moveTo(1010f, 598f)
            lineTo(1046f, 944f)
            lineTo(966f, 1168f)
            lineTo(880f, 1074f)
            lineTo(670f, 1048f)
            lineTo(660f, 994f)
            lineTo(606f, 964f)
            lineTo(602f, 914f)
            lineTo(650f, 870f)
            lineTo(610f, 840f)
            lineTo(610f, 730f)
            lineTo(666f, 682f)
            lineTo(746f, 674f)
            lineTo(818f, 610f)
            close()
        }

        gyeongsangnamPath.apply {
            moveTo(590f, 972f)
            lineTo(650f, 1006f)
            lineTo(658f, 1051f)
            lineTo(737f, 1072f)
            lineTo(875f, 1085f)
            lineTo(954f, 1167f)
            lineTo(902f, 1240f)
            lineTo(869f, 1254f)
            lineTo(700f, 1289f)
            lineTo(653f, 1287f)
            lineTo(555f, 1277f)
            lineTo(548f, 1250f)
            lineTo(505f, 1146f)
            lineTo(534f, 1097f)
            lineTo(515f, 1052f)
            lineTo(540f, 1000f)
            close()
        }

        jeollanamPath.apply {
            moveTo(198f, 1092f)
            lineTo(212f, 1134f)
            lineTo(256f, 1130f)
            lineTo(292f, 1082f)
            lineTo(336f, 1112f)
            lineTo(366f, 1150f)
            lineTo(496f, 1144f)
            lineTo(506f, 1200f)
            lineTo(536f, 1242f)
            lineTo(520f, 1332f)
            lineTo(396f, 1414f)
            lineTo(188f, 1444f)
            lineTo(130f, 1340f)
            lineTo(168f, 1122f)
            close()
        }

        jeollabukPath.apply {
            moveTo(266f, 924f)
            lineTo(326f, 902f)
            lineTo(362f, 870f)
            lineTo(388f, 902f)
            lineTo(458f, 882f)
            lineTo(500f, 938f)
            lineTo(588f, 922f)
            lineTo(596f, 960f)
            lineTo(538f, 998f)
            lineTo(510f, 1062f)
            lineTo(522f, 1112f)
            lineTo(506f, 1130f)
            lineTo(442f, 1142f)
            lineTo(380f, 1124f)
            lineTo(300f, 1074f)
            lineTo(272f, 1088f)
            lineTo(250f, 1108f)
            lineTo(220f, 1110f)
            lineTo(202f, 1078f)
            close()
        }

        jejuPath.apply {
            moveTo(100f, 1720f)
            lineTo(238f, 1698f)
            lineTo(266f, 1724f)
            lineTo(252f, 1774f)
            lineTo(90f, 1800f)
            lineTo(66f, 1752f)
            close()
        }

        chungchungnamPath.apply {
            moveTo(182f, 614f)
            lineTo(268f, 568f)
            lineTo(328f, 592f)
            lineTo(368f, 624f)
            lineTo(438f, 618f)
            lineTo(470f, 672f)
            lineTo(458f, 702f)
            lineTo(498f, 850f)
            lineTo(530f, 908f)
            lineTo(490f, 922f)
            lineTo(466f, 874f)
            lineTo(402f, 888f)
            lineTo(360f, 860f)
            lineTo(288f, 904f)
            lineTo(252f, 850f)
            close()
        }

        chungchungbukPath.apply {
            moveTo(592f, 558f)
            lineTo(806f, 610f)
            lineTo(736f, 658f)
            lineTo(646f, 678f)
            lineTo(586f, 738f)
            lineTo(596f, 838f)
            lineTo(622f, 878f)
            lineTo(586f, 908f)
            lineTo(546f, 898f)
            lineTo(508f, 842f)
            lineTo(466f, 698f)
            lineTo(492f, 674f)
            lineTo(468f, 628f)
            lineTo(590f, 550f)
            close()
        }

    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw region paths
        paint.color = Color.argb(0, 0, 0, 0)//Color.BLUE
        canvas.drawPath(gangwonPath, paint)
        paint.color = Color.argb(0, 0, 0, 0)//Color.BLACK
        canvas.drawPath(gyeonggiPath, paint)
        paint.color = Color.argb(0, 0, 0, 0)//Color.RED
        canvas.drawPath(gyeongsangbukPath, paint)
        canvas.drawPath(gyeongsangnamPath, paint)
        paint.color = Color.argb(0, 0, 0, 0)//Color.GREEN
        canvas.drawPath(jeollanamPath, paint)
        canvas.drawPath(jeollabukPath, paint)
        paint.color = Color.argb(0, 0, 0, 0)//Color.YELLOW
        canvas.drawPath(jejuPath, paint)
        paint.color = Color.argb(0, 0, 0, 0)//Color.CYAN
        canvas.drawPath(chungchungnamPath, paint)
        canvas.drawPath(chungchungbukPath, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val x = event.x
            val y = event.y
            Log.d("CustomMapView", "Touched at: x=$x, y=$y")

            for ((region, path) in regionPaths) {
                if (isPointInPath(path, x, y)) {
                    Log.d("CustomMapView", "Region touched: $region")
                    onRegionTouchListener?.onRegionTouched(region)
                    return true
                }
            }
        }
        return super.onTouchEvent(event)
    }

    private fun isPointInPath(path: Path, x: Float, y: Float): Boolean {
        val bounds = RectF()
        path.computeBounds(bounds, true)
        val rect = Rect()
        bounds.roundOut(rect)
        val region = Region()
        region.setPath(path, Region(rect))
        val isInPath = region.contains(x.toInt(), y.toInt())
        return isInPath
    }

}
