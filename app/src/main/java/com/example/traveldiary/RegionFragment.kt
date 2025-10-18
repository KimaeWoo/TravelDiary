package com.example.traveldiary

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class RegionFragment : Fragment() {

    private lateinit var customMapView: CustomMapView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_region, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // CustomMapView 설정
        customMapView = view.findViewById(R.id.custom_map_view)
        customMapView.setOnRegionTouchListener(object : CustomMapView.OnRegionTouchListener {
            override fun onRegionTouched(region: CustomMapView.Region) {
                // DiaryListActivity로 이동하면서 선택한 지역 전달
                val intent = Intent(requireContext(), DiaryListActivity::class.java)
                intent.putExtra("region", region.name)
                startActivity(intent)
            }
        })
    }
}
