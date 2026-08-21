package com.terminalmanager.sdk.demo.ui.fragment

import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.kozen.terminalmanager.TerminalManager
import com.kozen.terminalmanager.perceptioninfo.PerceptionInfoManager
import com.terminalmanager.sdk.demo.R
import com.terminalmanager.sdk.demo.databinding.FragmentPerceptioninfoBinding
import java.io.InputStream

class FragmentPerceptionInfo : Fragment() {

    private val TAG = "FragmentPerceptionInfo"
    private var _binding: FragmentPerceptioninfoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerceptioninfoBinding.inflate(inflater, container, false)
        bindClickAction()
        return binding.root
    }

    private fun bindClickAction() {
        binding.btnCollectPerceptionData.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnGetBatteryCycleCount.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnGetBatteryDesignCapacity.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnGetBatteryCurrentMaxCapacity.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnGetBatteryHealthPercent.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnGetBatteryHealthStatus.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnGetSmallBatteryVoltage.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnGetPrintDistance.setOnPreferenceClickListener(::onPreferenceClick)
    }

    fun onPreferenceClick(viewId: Int, v: View) {
        when (v.id) {
            binding.btnCollectPerceptionData.id -> {
                testCollectPerceptionData()
            }
            binding.btnGetBatteryCycleCount.id -> {
                testGetBatteryCycleCount()
            }
            binding.btnGetBatteryDesignCapacity.id -> {
                testGetBatteryDesignCapacity()
            }
            binding.btnGetBatteryCurrentMaxCapacity.id -> {
                testGetBatteryCurrentMaxCapacity()
            }
            binding.btnGetBatteryHealthPercent.id -> {
                testGetBatteryHealthPercent()
            }
            binding.btnGetBatteryHealthStatus.id -> {
                testGetBatteryHealthStatus()
            }
            binding.btnGetSmallBatteryVoltage.id -> {
                testGetSmallBatteryVoltage()
            }
            binding.btnGetPrintDistance.id -> {
                testGetPrintDistance()
            }
        }
    }

    /**
     * 测试 collectPerceptionData
     */
    private fun testCollectPerceptionData() {
        try {
            val pfd = TerminalManager.perceptionInfoManager?.collectPerceptionData()
            if (pfd == null) {
                val errorMsg = "collectPerceptionData 返回 null，本地不存在感知信息"
                binding.textPerceptioninfoResult.text = errorMsg
                Log.d(TAG, errorMsg)
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
                return
            }

            // 读取文件内容并转换为16进制字符串
            val hexString = readFileToHexString(pfd)
            pfd.close()

            val resultText = buildHexResultText("collectPerceptionData", hexString)
            binding.textPerceptioninfoResult.text = resultText
            showResultDialog("collectPerceptionData", resultText)
            Log.d(TAG, "collectPerceptionData result: hex length=${hexString.length}")
        } catch (e: Exception) {
            val errorMsg = "collectPerceptionData 调用失败: ${e.message}"
            binding.textPerceptioninfoResult.text = errorMsg
            Log.e(TAG, errorMsg, e)
            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 读取 ParcelFileDescriptor 并转换为16进制字符串
     */
    private fun readFileToHexString(pfd: ParcelFileDescriptor): String {
        val inputStream: InputStream = ParcelFileDescriptor.AutoCloseInputStream(pfd)
        val buffer = ByteArray(8192)
        val hexBuilder = StringBuilder()
        var bytesRead: Int

        try {
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                for (i in 0 until bytesRead) {
                    val byte = buffer[i].toInt() and 0xFF
                    hexBuilder.append(String.format("%02X", byte))
                }
            }
        } finally {
            inputStream.close()
        }

        return hexBuilder.toString()
    }

    /**
     * 构建16进制结果文本
     */
    private fun buildHexResultText(methodName: String, hexString: String): String {
        val builder = StringBuilder()
        builder.append("方法: $methodName\n")
        builder.append("结果:\n")
        
        if (hexString.isEmpty()) {
            builder.append("数据为空\n")
        } else {
            builder.append("数据长度: ${hexString.length / 2} 字节\n")
            builder.append("16进制数据:\n")
            
            // 每行显示32个字节（64个16进制字符）
            val bytesPerLine = 32
            val charsPerLine = bytesPerLine * 2
            var index = 0
            
            while (index < hexString.length) {
                val endIndex = minOf(index + charsPerLine, hexString.length)
                val line = hexString.substring(index, endIndex)
                builder.append("  $line\n")
                index = endIndex
            }
        }
        
        return builder.toString()
    }

    /**
     * 测试 getBatteryCycleCount
     */
    private fun testGetBatteryCycleCount() {
        try {
            val result = TerminalManager.perceptionInfoManager?.getBatteryCycleCount()
            val resultText = buildResultText("getBatteryCycleCount", result)
            binding.textPerceptioninfoResult.text = resultText
            showResultDialog("getBatteryCycleCount", resultText)
            Log.d(TAG, "getBatteryCycleCount result: $result")
        } catch (e: Exception) {
            val errorMsg = "getBatteryCycleCount 调用失败: ${e.message}"
            binding.textPerceptioninfoResult.text = errorMsg
            Log.e(TAG, errorMsg, e)
            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 测试 getBatteryDesignCapacity
     */
    private fun testGetBatteryDesignCapacity() {
        try {
            val result = TerminalManager.perceptionInfoManager?.getBatteryDesignCapacity()
            val resultText = buildResultText("getBatteryDesignCapacity", result)
            binding.textPerceptioninfoResult.text = resultText
            showResultDialog("getBatteryDesignCapacity", resultText)
            Log.d(TAG, "getBatteryDesignCapacity result: $result")
        } catch (e: Exception) {
            val errorMsg = "getBatteryDesignCapacity 调用失败: ${e.message}"
            binding.textPerceptioninfoResult.text = errorMsg
            Log.e(TAG, errorMsg, e)
            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 测试 getBatteryCurrentMaxCapacity
     */
    private fun testGetBatteryCurrentMaxCapacity() {
        try {
            val result = TerminalManager.perceptionInfoManager?.getBatteryCurrentMaxCapacity()
            val resultText = buildResultText("getBatteryCurrentMaxCapacity", result)
            binding.textPerceptioninfoResult.text = resultText
            showResultDialog("getBatteryCurrentMaxCapacity", resultText)
            Log.d(TAG, "getBatteryCurrentMaxCapacity result: $result")
        } catch (e: Exception) {
            val errorMsg = "getBatteryCurrentMaxCapacity 调用失败: ${e.message}"
            binding.textPerceptioninfoResult.text = errorMsg
            Log.e(TAG, errorMsg, e)
            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 测试 getBatteryHealthPercent
     */
    private fun testGetBatteryHealthPercent() {
        try {
            val result = TerminalManager.perceptionInfoManager?.getBatteryHealthPercent()
            val resultText = buildResultText("getBatteryHealthPercent", result)
            binding.textPerceptioninfoResult.text = resultText
            showResultDialog("getBatteryHealthPercent", resultText)
            Log.d(TAG, "getBatteryHealthPercent result: $result")
        } catch (e: Exception) {
            val errorMsg = "getBatteryHealthPercent 调用失败: ${e.message}"
            binding.textPerceptioninfoResult.text = errorMsg
            Log.e(TAG, errorMsg, e)
            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 测试 getBatteryHealthStatus
     */
    private fun testGetBatteryHealthStatus() {
        try {
            val result = TerminalManager.perceptionInfoManager?.getBatteryHealthStatus()
            val resultText = buildResultText("getBatteryHealthStatus", result)
            binding.textPerceptioninfoResult.text = resultText
            showResultDialog("getBatteryHealthStatus", resultText)
            Log.d(TAG, "getBatteryHealthStatus result: $result")
        } catch (e: Exception) {
            val errorMsg = "getBatteryHealthStatus 调用失败: ${e.message}"
            binding.textPerceptioninfoResult.text = errorMsg
            Log.e(TAG, errorMsg, e)
            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 测试 getSmallBatteryVoltage
     */
    private fun testGetSmallBatteryVoltage() {
        try {
            val result = TerminalManager.perceptionInfoManager?.getSmallBatteryVoltage()
            val resultText = buildResultText("getSmallBatteryVoltage", result)
            binding.textPerceptioninfoResult.text = resultText
            showResultDialog("getSmallBatteryVoltage", resultText)
            Log.d(TAG, "getSmallBatteryVoltage result: $result")
        } catch (e: Exception) {
            val errorMsg = "getSmallBatteryVoltage 调用失败: ${e.message}"
            binding.textPerceptioninfoResult.text = errorMsg
            Log.e(TAG, errorMsg, e)
            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 测试 getPrintDistance
     */
    private fun testGetPrintDistance() {
        try {
            val result = TerminalManager.perceptionInfoManager?.getPrintDistance()
            val resultText = buildResultText("getPrintDistance", result)
            binding.textPerceptioninfoResult.text = resultText
            showResultDialog("getPrintDistance", resultText)
            Log.d(TAG, "getPrintDistance result: $result")
        } catch (e: Exception) {
            val errorMsg = "getPrintDistance 调用失败: ${e.message}"
            binding.textPerceptioninfoResult.text = errorMsg
            Log.e(TAG, errorMsg, e)
            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 构建结果文本
     */
    private fun buildResultText(methodName: String, result: ArrayList<String>?): String {
        val builder = StringBuilder()
        builder.append("方法: $methodName\n")
        builder.append("结果:\n")
        
        if (result == null) {
            builder.append("返回值为 null\n")
        } else if (result.isEmpty()) {
            builder.append("返回列表为空\n")
        } else {
            builder.append("列表大小: ${result.size}\n")
            builder.append("数据:\n")
            result.forEachIndexed { index, item ->
                builder.append("  [$index] $item\n")
            }
        }
        
        return builder.toString()
    }

    /**
     * 显示结果对话框
     */
    private fun showResultDialog(title: String, message: String) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(title)
        builder.setMessage(message)
        builder.setPositiveButton(getString(R.string.text_sure)) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

