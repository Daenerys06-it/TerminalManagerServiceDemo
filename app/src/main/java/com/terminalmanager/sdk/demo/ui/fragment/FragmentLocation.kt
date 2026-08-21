package com.terminalmanager.sdk.demo.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.terminalmanager.sdk.demo.databinding.FragmentLocationBinding
import com.terminalmanager.sdk.demo.ui.activity.GeoFenceDemo
import com.terminalmanager.sdk.demo.ui.activity.LocationApiTest
import com.terminalmanager.sdk.demo.ui.activity.LocationDemo

class FragmentLocation : Fragment() {

    private var _binding: FragmentLocationBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLocationBinding.inflate(inflater, container, false)

        bindBtnClickAction()
        return binding.root
    }

    private fun bindBtnClickAction() {
        binding.btnApiTest.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnLoc.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnGeoFence.setOnPreferenceClickListener(::onPreferenceClick)
    }

    fun onPreferenceClick(viewId: Int, v: View) {
        when (v.id) {
            binding.btnApiTest.id -> {
                startActivity(Intent(activity, LocationApiTest::class.java))
            }

            binding.btnLoc.id -> {
                startActivity(Intent(activity, LocationDemo::class.java))
            }

            binding.btnGeoFence.id -> {
                startActivity(Intent(activity, GeoFenceDemo::class.java))
            }
        }
    }
}