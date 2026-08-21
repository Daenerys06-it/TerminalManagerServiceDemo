package com.terminalmanager.sdk.demo.ui.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.kozen.terminalmanager.TerminalManager
import com.kozen.terminalmanager.aidl.network.entity.ApnConfiguration
import com.terminalmanager.sdk.demo.databinding.FragmentNetworkBinding
import com.terminalmanager.sdk.demo.ui.utils.AppManager
import com.terminalmanager.sdk.demo.ui.utils.SimInfo

import com.terminalmanager.sdk.demo.R

class FragmentNetwork : Fragment() {

    private var _binding: FragmentNetworkBinding? = null
    private val binding get() = _binding!!
    var simInfo: SimInfo? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNetworkBinding.inflate(inflater, container, false)
        bindClickAction()
        return binding.root
    }

    private fun bindClickAction() {
        binding.addApn.setOnPreferenceClickListener(::onPreferenceClick)
        binding.addApn2.setOnPreferenceClickListener(::onPreferenceClick)
        binding.enableApn.setOnPreferenceClickListener(::onPreferenceClick)
        binding.enableApn2.setOnPreferenceClickListener(::onPreferenceClick)
        binding.disableApn.setOnPreferenceClickListener(::onPreferenceClick)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        simInfo = AppManager.getSimInfo(requireContext())
        Log.d("FragmentNetwork", "info=$simInfo")
    }

    override fun onResume() {
        super.onResume()
        // update sim info
        simInfo = AppManager.getSimInfo(requireContext())
    }

    fun onPreferenceClick(viewId: Int, v: View) {
        when (v.id) {
            binding.addApn.id -> {
                // test data
                val config = ApnConfiguration()
                config.name = "TestApn1"
                config.apn = "hos"
                config.proxy = "172.16.2.8"
                config.port = "8000"
                config.mmsProxy = "192.168.10.200"
                config.mmsPort = "8080"
                config.mcc = simInfo?.mcc
                config.mnc = if (simInfo?.mnc!!.length < 2) "0${simInfo?.mnc}" else simInfo?.mnc
                config.server = "http://mmsc.vnet.mobi"
                config.user = "ctnet@mycdma.cn"
                config.password = "vnet.mobi"
                config.mmsc = "http://mms.three.com.mo:10021/mmsc"
                config.authType = 1
                config.type = "default,supl,mms"
                config.protocol = "IPV4V6"
                config.roaming_protocol = "IPV4V6"
                val result = TerminalManager.networkManager?.addApn(config)
                if (result == 0) {
                    Toast.makeText(requireContext(), R.string.text_add_apn_succ, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.text_add_apn_fail) + ", :$result", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            binding.addApn2.id -> {
                // test data
                val config2 = ApnConfiguration()
                config2.name = "TestApn2"
                config2.apn = "hos"
                config2.proxy = "10.0.0.172"
                config2.port = "80"
                config2.mmsProxy = "10.0.0.172"
                config2.mmsPort = "80"
                config2.mcc = simInfo?.mcc
                config2.mnc = if (simInfo?.mnc!!.length < 2) "0${simInfo?.mnc}" else simInfo?.mnc
                config2.mmsc = "http://mmsc.monternet.com"
                config2.authType = 1
                config2.type = "default,supl,xcap"
                config2.protocol = "IPV4V6"
                config2.roaming_protocol = "IPV4V6"
                val result = TerminalManager.networkManager?.addApn(config2)
                if (result == 0) {
                    Toast.makeText(requireContext(), R.string.text_add_apn_succ, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.text_add_apn_fail) + ", :$result", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            binding.enableApn.id -> {
                // enable apn by ApnName
                val result = TerminalManager.networkManager?.enableApn("TestApn1")
                if (result == 0) {
                    Toast.makeText(requireContext(), R.string.text_enable_apn_succ, Toast.LENGTH_SHORT)
                        .show()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.text_enable_apn_fail) + ", :$result", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            binding.enableApn2.id -> {
                // enable apn by ApnName
                val result = TerminalManager.networkManager?.enableApn("TestApn2")
                if (result == 0) {
                    Toast.makeText(requireContext(), R.string.text_enable_apn_succ, Toast.LENGTH_SHORT)
                        .show()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.text_enable_apn_fail) + ", :$result", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            binding.disableApn.id -> {
                // disable apn
                val result = TerminalManager.networkManager?.enableApn("")
                // enable apn by ApnName
                if (result == 0) {
                    Toast.makeText(requireContext(), R.string.text_disable_apn_succ, Toast.LENGTH_SHORT)
                        .show()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.text_disable_apn_fail) + ", :$result", Toast.LENGTH_SHORT)
            .show()
                }
            }
        }
    }
}