package com.terminalmanager.sdk.demo.ui.fragment

import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.kozen.terminalmanager.TerminalManager
import com.terminalmanager.sdk.demo.databinding.FragmentUninstallBinding
import com.terminalmanager.sdk.demo.ui.adapter.UninstallAppAdapter
import com.terminalmanager.sdk.demo.ui.utils.AppManager


class FragmentUninstall : Fragment(), View.OnClickListener {
    private val TAG = "FragmentDevice"

    private var _binding: FragmentUninstallBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUninstallBinding.inflate(inflater, container, false)

        initView()
        return binding.root
    }

    private fun initView() {
        val itemList = AppManager.getInstalledApps(requireContext())
        // Can continue to add more data

        val adapter = UninstallAppAdapter(requireContext(), itemList, this)

        // set layout manager and adapter
        binding.listUninstallItems.layoutManager = LinearLayoutManager(requireContext())
        binding.listUninstallItems.adapter = adapter
        binding.confirmButton.setOnClickListener { v ->
            adapter.uninstallApp()
        }
    }

    override fun onClick(v: View?) {
        AppManager.getInstalledApps(requireContext())
    }

    private fun unInstallApp(pkgName: String) {
        try {
            if (TextUtils.isEmpty(pkgName)) {
                Log.e(TAG, "install()---failed as cannot get apk packageName!")
                return
            }
            TerminalManager.resourceManager?.unInstall(pkgName)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}