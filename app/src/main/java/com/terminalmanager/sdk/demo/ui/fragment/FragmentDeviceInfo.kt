package com.terminalmanager.sdk.demo.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.kozen.terminalmanager.TerminalManager
import com.terminalmanager.sdk.demo.databinding.FragmentDeviceinfoBinding

class FragmentDeviceInfo : Fragment() {

    private var _binding: FragmentDeviceinfoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeviceinfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.textDeviceinfo.text = buildDeviceInfo()
    }

    private fun buildDeviceInfo(): String {
        val builder = StringBuilder()
        val deviceInfoManager = TerminalManager.deviceInfoManager

        // sdk version
        builder.append("SDK service version:${deviceInfoManager?.sdkServiceVersion} \n")
        // serial number
        builder.append("Serial number:${deviceInfoManager?.serialNo} \n")
        // multi imsi
        deviceInfoManager?.imsi?.forEach {
            builder.append("Imsi:${it} \n")
        } ?: builder.append("Imsi:null \n")
        // multi imei
        deviceInfoManager?.imei?.forEach {
            builder.append("Imei:${it} \n")
        } ?: builder.append("Imei:null \n")
        if (deviceInfoManager?.imsi?.isEmpty() == true) {
            builder.append("Imsi:null \n")
        }
        if (deviceInfoManager?.imei?.isEmpty() == true) {
            builder.append("Imei:null \n")
        }

        // vendor name
        if (deviceInfoManager != null) {
            builder.append("Vendor name:${deviceInfoManager.vendorName} \n")
        }
        // device model
        if (deviceInfoManager != null) {
            builder.append("Device model:${deviceInfoManager.deviceModel} \n")
        }
        // os version
        if (deviceInfoManager != null) {
            builder.append("OS version:${deviceInfoManager.osVersion} \n")
        }
        // kernel version
        if (deviceInfoManager != null) {
            builder.append("Kernel version:${deviceInfoManager.kernelVersion} \n")
        }
        // mcu version
        if (deviceInfoManager != null) {
            builder.append("MCU version:${deviceInfoManager.mcuVersion} \n")
        }
        // Emv kernel version
        if (deviceInfoManager != null) {
            builder.append("Emv kernel version:${deviceInfoManager.emvKernelVersion} \n")
        }
        // hardware version
        if (deviceInfoManager != null) {
            builder.append("Hardware version:${deviceInfoManager.hardwareVersion} \n")
        }
        // TUSN
        if (deviceInfoManager != null) {
            builder.append("TUSN:${deviceInfoManager.tusn} \n")
        }
        // CSN
        if (deviceInfoManager != null) {
            builder.append("CSN:${deviceInfoManager.csn} \n")
        }
        return builder.toString()
    }
}