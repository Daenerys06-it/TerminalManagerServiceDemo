package com.terminalmanager.sdk.demo.ui.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.Navigation
import com.terminalmanager.sdk.demo.R
import com.terminalmanager.sdk.demo.databinding.FragmentMainBinding

class FragmentMain : Fragment() {
    private val TAG = "FragmentMain"

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)

        bindClickAction()
        return binding.root
    }

    private fun bindClickAction() {
        binding.pageCertification.setOnPreferenceClickListener(::onPreferenceClick)
        binding.pageDevice.setOnPreferenceClickListener(::onPreferenceClick)
        binding.pageDeviceinfo.setOnPreferenceClickListener(::onPreferenceClick)
        binding.pageLocation.setOnPreferenceClickListener(::onPreferenceClick)
        binding.pageNetwork.setOnPreferenceClickListener(::onPreferenceClick)
        binding.pageResource.setOnPreferenceClickListener(::onPreferenceClick)
        binding.pagePerceptioninfo.setOnPreferenceClickListener(::onPreferenceClick)
    }

    fun onPreferenceClick(viewId: Int, v: View) {
        val nav = Navigation.findNavController(v)
        when (v.id) {
            // certification
            binding.pageCertification.id -> {
                Log.d(TAG, "[onClick] go to page: certification")
                nav.navigate(R.id.fragmentCertification)
            }
            // device
            binding.pageDevice.id -> {
                Log.d(TAG, "[onClick] go to page: device")
                nav.navigate(R.id.fragmentDevice)
            }
            // deviceinfo
            binding.pageDeviceinfo.id -> {
                Log.d(TAG, "[onClick] go to page: deviceinfo")
                nav.navigate(R.id.fragmentDeviceInfo)
            }
            // location
            binding.pageLocation.id -> {
                Log.d(TAG, "[onClick] go to page: location")
                nav.navigate(R.id.fragmentLocation)
            }
            // network
            binding.pageNetwork.id -> {
                Log.d(TAG, "[onClick] go to page: network")
                nav.navigate(R.id.fragmentNetwork)
            }
            // resource
            binding.pageResource.id -> {
                Log.d(TAG, "[onClick] go to page: resource")
                nav.navigate(R.id.fragmentResource)
            }
            // perceptioninfo
            binding.pagePerceptioninfo.id -> {
                Log.d(TAG, "[onClick] go to page: perceptioninfo")
                nav.navigate(R.id.fragmentPerceptionInfo)
            }
        }
    }
}