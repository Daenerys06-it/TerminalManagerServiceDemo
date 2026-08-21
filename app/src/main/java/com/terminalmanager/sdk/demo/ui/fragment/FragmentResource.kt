package com.terminalmanager.sdk.demo.ui.fragment

import android.annotation.SuppressLint
import android.app.Activity.RESULT_OK
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.Navigation
import com.blankj.utilcode.util.UriUtils
import com.kozen.terminalmanager.TerminalManager
import com.kozen.terminalmanager.errorcode.CommonError
import com.kozen.terminalmanager.resource.OnAppUpdateListener
import com.kozen.terminalmanager.resource.OnUpdateCustomResListener
import com.terminalmanager.sdk.demo.databinding.FragmentResourceBinding

import com.terminalmanager.sdk.demo.R
import com.terminalmanager.sdk.demo.service.OtaProgressForegroundService
import com.terminalmanager.sdk.demo.ui.dialog.WaitingDialog
import com.terminalmanager.sdk.demo.ui.utils.DemoRuntimePermissions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class FragmentResource : Fragment() {

    private val TAG = "FragmentResource"

    private var _binding: FragmentResourceBinding? = null
    private val binding get() = _binding!!
    private var REQUEST_CODE_CUSTOMRES = 0x10
    private var REQUEST_CODE_CUSTOMRES_WITH_CALLBACK = 0x11
    private var REQUEST_CODE_OTA = 0x20
    private var REQUEST_CODE_OTA_WITH_CALLBACK = 0x21
    private var REQUEST_CODE_APP = 0x30
    private var REQUEST_CODE_APP_WITH_CALLBACK = 0x31

    private var waitingDialog: WaitingDialog? = null

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResourceBinding.inflate(inflater, container, false)
        initView()
        bindClickAction()
        return binding.root
    }

    override fun onDetach() {
        super.onDetach()
        waitingDialog?.cancel()
    }

    private fun initView() {
        waitingDialog = WaitingDialog(requireActivity())
    }

    private fun bindClickAction() {
        binding.updateCustomRes.setOnPreferenceClickListener(::onPreferenceClick)
        binding.updateCustomResWithCallback.setOnPreferenceClickListener(::onPreferenceClick)
        binding.installApp.setOnPreferenceClickListener(::onPreferenceClick)
        binding.installAppWithCallback.setOnPreferenceClickListener(::onPreferenceClick)
        binding.unInstallApp.setOnPreferenceClickListener(::onPreferenceClick)
        binding.updateOTA.setOnPreferenceClickListener(::onPreferenceClick)
        binding.updateOTAWithCallback.setOnPreferenceClickListener(::onPreferenceClick)
    }

    fun onPreferenceClick(viewId: Int, v: View) {
        val nav = Navigation.findNavController(v)
        when (v.id) {
            binding.updateCustomRes.id -> {
                openDocumentForType("application/zip", REQUEST_CODE_CUSTOMRES)
            }

            binding.updateCustomResWithCallback.id -> {
                openDocumentForType("application/zip", REQUEST_CODE_CUSTOMRES_WITH_CALLBACK)
            }

            binding.installApp.id -> {
                openDocumentForType("*/*", REQUEST_CODE_APP)
            }

            binding.installAppWithCallback.id -> {
                openDocumentForType("*/*", REQUEST_CODE_APP_WITH_CALLBACK)
            }

            binding.unInstallApp.id -> {
                nav.navigate(R.id.fragmentUninstall)
            }

            binding.updateOTA.id -> {
                openDocumentForType("*/*", REQUEST_CODE_OTA)
            }

            binding.updateOTAWithCallback.id -> {
                openDocumentForType("*/*", REQUEST_CODE_OTA_WITH_CALLBACK)
            }
        }

    }

    private fun openDocumentForType(type: String, requestCodeCustomres: Int) {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false)
            intent.setType(type)
            startActivityForResult(intent, requestCodeCustomres)
            Log.d(TAG, "onClick():: openDocumentForType start activity")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri: Uri? = data?.data
        val file = UriUtils.uri2File(uri)
        var exeResult:Int? = 0
        val pathOrUri:String = if (file !=null && file.exists()) {
            file.absolutePath;
        } else {
            uri?.toString() ?: ""
        }
        if (resultCode == RESULT_OK) {
             val needCheckResult: Boolean = when (requestCode) {
                REQUEST_CODE_CUSTOMRES -> {
                    Log.d(TAG, "onActivityResult():: pathOrUri = $pathOrUri")
                    exeResult = TerminalManager.resourceManager?.updateCustomRes(pathOrUri)
                    true
                }
                REQUEST_CODE_CUSTOMRES_WITH_CALLBACK -> {
                    Log.d(TAG, "onActivityResult():: uri = $pathOrUri")
                    // 添加回调参数
                    exeResult = TerminalManager.resourceManager?.updateCustomResWithListener(pathOrUri, object : OnUpdateCustomResListener {
                        override fun onSuccess(resultPath: String?) {
                            Log.d(TAG, "Update resource successful: resultPath = $resultPath")
                            val successMsg = "Update resource successful! resultPath = $resultPath"
                            activity?.runOnUiThread {
                                showMessage(successMsg)
                            }
                        }

                        override fun onError(msg: String?, code: Int) {
                            Log.e(TAG, "Update resource failed: code=$code, message=$msg")
                            val failMsg = "Update resource failed! code:$code, message:$msg"
                            activity?.runOnUiThread {
                                showMessage(failMsg)
                            }
                        }
                    })
                    true
                }
                REQUEST_CODE_OTA -> {
                    Log.d(TAG, "onActivityResult():: path = $pathOrUri")
                    // 检查文件扩展名
                    val fileName = getFileNameFromUri(uri)
                    if (fileName != null && !fileName.endsWith(".zip") && !fileName.endsWith(".bin")) {
                        Toast.makeText(requireContext(), getString(R.string.text_file_select_tips), Toast.LENGTH_SHORT)
                            .show()
                        false
                    } else {
                        lifecycleScope.launch(Dispatchers.IO) {
                            exeResult = TerminalManager.resourceManager?.updateOTA(pathOrUri)
                        }
                        true
                    }
                }
                REQUEST_CODE_OTA_WITH_CALLBACK -> {
                    Log.d(TAG, "onActivityResult():: uri = $pathOrUri")

                    // 检查文件扩展名
                    val fileName = getFileNameFromUri(uri)
                    if (fileName != null && !fileName.endsWith(".zip") && !fileName.endsWith(".bin")) {
                        Toast.makeText(requireContext(), getString(R.string.text_file_select_tips), Toast.LENGTH_SHORT)
                            .show()
                    } else {
                        if (Build.VERSION.SDK_INT <= 30) {
                            waitingDialog?.show()
                        }
                        if (!DemoRuntimePermissions.canShowOtaStatusBarNotifications(requireContext())) {
                            Toast.makeText(
                                requireContext(),
                                getString(R.string.demo_notification_permission_hint),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        val isMcuBin = fileName?.endsWith(".bin", ignoreCase = true) == true
                        OtaProgressForegroundService.start(requireContext(), pathOrUri, isMcuBin)
                        waitingDialog?.cancel()
                    }
                    false
                }
                REQUEST_CODE_APP_WITH_CALLBACK -> {
                    Log.d(TAG, "onActivityResult():: uri = $pathOrUri")
                    // 添加回调参数
                    exeResult = TerminalManager.resourceManager?.installOrUpdateWithListener(pathOrUri, object : OnAppUpdateListener {
                        override fun onSuccess() {
                            Log.d(TAG, "App installation/update successful:")
                            val successMsg = "App installation/update successful!"
                            activity?.runOnUiThread {
                                showMessage(successMsg)
                            }
                        }

                        override fun onError(msg: String?, code: Int) {
                            Log.e(TAG, "App installation/update failed: code=$code, message=$msg")
                            val failMsg = "App installation/update failed! code:$code, message:$msg"
                            activity?.runOnUiThread {
                                showMessage(failMsg)
                            }
                        }
                    })
                    true
                }
                REQUEST_CODE_APP -> {
                    Log.d(TAG, "onActivityResult():: pathOrUri = $pathOrUri")
                    // 添加回调参数
                    exeResult = TerminalManager.resourceManager?.installOrUpdate(pathOrUri)
                    true
                }
                else -> {false}
            }
            if (needCheckResult && exeResult != 0) {
                Toast.makeText(requireContext(), "errorCode: $exeResult", Toast.LENGTH_SHORT)
                    .show()
            }
        }

    }

    /**
     * 从URI获取文件名
     */
    private fun getFileNameFromUri(uri: Uri?): String? {
        if (uri == null) return null
        
        return try {
            val cursor = requireContext().contentResolver.query(
                uri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    val displayNameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (displayNameIndex != -1) {
                        it.getString(displayNameIndex)
                    } else {
                        null
                    }
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "getFileNameFromUri error", e)
            null
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}
