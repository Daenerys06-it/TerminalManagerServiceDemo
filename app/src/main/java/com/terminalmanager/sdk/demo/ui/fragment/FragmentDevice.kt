package com.terminalmanager.sdk.demo.ui.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.CompoundButton.OnCheckedChangeListener
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.kozen.terminalmanager.TerminalManager
import com.kozen.terminalmanager.device.constant.WakeUpType
import com.terminalmanager.sdk.demo.databinding.FragmentDeviceBinding
import com.terminalmanager.sdk.demo.ui.dialog.ScreenTimeoutPickerDialog
import com.terminalmanager.sdk.demo.ui.dialog.TimeZonePickerDialog
import com.terminalmanager.sdk.demo.ui.utils.SpUtils
import java.util.Calendar

class FragmentDevice : Fragment(), TimeZonePickerDialog.OnTimeZoneSelectedListener,
    ScreenTimeoutPickerDialog.OnScreenTimeoutSelectedListener, OnCheckedChangeListener {
    private val TAG = "FragmentDevice"

    private val KEY_CARD_WAKEUP = "key_card_wakeup"
    private val KEY_SCREEN_TAP_WAKEUP = "key_screen_tap_wakeup"

    private var _binding: FragmentDeviceBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeviceBinding.inflate(inflater, container, false)
        bindClickAction()
        initSwitchState()
        return binding.root
    }

    private fun bindClickAction() {
        binding.btnSetTime.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnGetTime.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnSetTimezone.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnGetTimezone.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnReboot.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnShutdown.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnPciReboot.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnCancelPciReboot.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnOpenSilentInstall.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnCloseSilentInstall.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnOpenForcePermission.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnCloseForcePermission.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnSetScreenTimeout.setOnPreferenceClickListener(::onPreferenceClick)
        binding.btnSleep.setOnPreferenceClickListener(::onPreferenceClick)

        binding.switchWakeupIcOrNfc.setOnCheckedChangeListener(this)
        binding.switchWakeupScreenTap.setOnCheckedChangeListener(this)
    }

    private fun initSwitchState() {
        val cardWakeEnable = SpUtils.get(KEY_CARD_WAKEUP, false)
        val screenTapWakeEnable = SpUtils.get(KEY_SCREEN_TAP_WAKEUP, false)

        binding.switchWakeupIcOrNfc.isChecked = cardWakeEnable
        binding.switchWakeupScreenTap.isChecked = screenTapWakeEnable

    }

    fun onPreferenceClick(viewId: Int, v: View) {
        when (v.id) {
            binding.btnSetTime.id -> {
                if (binding.editYear.text.isEmpty() || binding.editMonth.text.isEmpty() || binding.editDay.text.isEmpty()) {
                    return
                }
                val yy = binding.editYear.text.toString().toInt()
                val mm = binding.editMonth.text.toString().toInt()
                val dd = binding.editDay.text.toString().toInt()
                val calendar = Calendar.getInstance()
                calendar.set(yy, mm - 1, dd)
                // set time
                val result = TerminalManager.deviceManager?.setSystemTime(calendar.timeInMillis)
                if (result != 0) {
                    Toast.makeText(context, "setSystemTime error: $result", Toast.LENGTH_SHORT)
                        .show()
                }
            }

            binding.btnGetTime.id -> {
                val currentTime = TerminalManager.deviceManager?.systemTime
                Log.d(TAG, "current time =$currentTime")
                Toast.makeText(
                    requireContext(),
                    "time=$currentTime",
                    Toast.LENGTH_SHORT
                ).show()
            }

            binding.btnSetTimezone.id -> {
                showTimeZonePicker()
            }

            binding.btnGetTimezone.id -> {
                val timeZone = TerminalManager.deviceManager?.timeZone
                Toast.makeText(
                    requireContext(),
                    "timeZone=$timeZone",
                    Toast.LENGTH_SHORT
                ).show()
            }

            binding.btnReboot.id -> {
                TerminalManager.deviceManager?.reboot()
            }

            binding.btnShutdown.id -> {
                TerminalManager.deviceManager?.shutdown()
            }

            // Restart time=current time+interval time
            binding.btnPciReboot.id -> {
                // Restart Now
                // TerminalManager.deviceManager?.setPCIReboot(1)
                // Restart after 2 minutes
                TerminalManager.deviceManager?.setPCIReboot(1000 * 60 * 2)
            }

            binding.btnCancelPciReboot.id -> {
                TerminalManager.deviceManager?.cancelPCIReboot()
            }

            binding.btnOpenSilentInstall.id -> {
                TerminalManager.deviceManager?.setSilentInstall(true)
                Toast.makeText(context, "setSilentInstall set: true", Toast.LENGTH_SHORT).show()
            }

            binding.btnCloseSilentInstall.id -> {
                TerminalManager.deviceManager?.setSilentInstall(false)
                Toast.makeText(context, "setSilentInstall set: false", Toast.LENGTH_SHORT).show()
            }

            binding.btnOpenForcePermission.id -> {
                TerminalManager.deviceManager?.forcePermission(true)
                Toast.makeText(context, "forcePermission set: true", Toast.LENGTH_SHORT).show()
            }

            binding.btnCloseForcePermission.id -> {
                TerminalManager.deviceManager?.forcePermission(false)
                Toast.makeText(context, "forcePermission set: false", Toast.LENGTH_SHORT).show()
            }

            binding.btnSetScreenTimeout.id -> {
                showScreenTimeoutPicker()
            }

            binding.btnSleep.id -> {
                screenOff()
            }
        }
    }

    private fun screenOff() {
        val result = TerminalManager.deviceManager?.sleep(true)
    }

    private fun showTimeZonePicker() {
        val dialog = TimeZonePickerDialog().apply {
            setOnTimeZoneSelectedListener(this@FragmentDevice)
        }
        dialog.show(requireFragmentManager(), "TimeZonePicker")
    }

    override fun onTimeZoneSelected(timeZone: String) {
        TerminalManager.deviceManager?.timeZone = timeZone
    }

    private fun showScreenTimeoutPicker() {
        val dialog = ScreenTimeoutPickerDialog().apply {
            setOnScreenTimeoutSelectedListener(this@FragmentDevice)
        }
        dialog.show(requireFragmentManager(), "ScreenTimeoutPicker")
    }

    override fun onScreenTimeoutSelected(timeOut: Int) {
        TerminalManager.deviceManager?.setScreenTimeOut(timeOut)
    }

    override fun onCheckedChanged(
        buttonView: CompoundButton,
        isChecked: Boolean
    ) {
        when (buttonView) {
            binding.switchWakeupIcOrNfc -> {
                TerminalManager.deviceManager?.wakeUp(WakeUpType.TAP_OR_INSERT_CARD, isChecked)
                SpUtils.put(KEY_CARD_WAKEUP, isChecked)
            }

            binding.switchWakeupScreenTap -> {
                TerminalManager.deviceManager?.wakeUp(WakeUpType.SCREEN_DOUBLE_TAP, isChecked)
                SpUtils.put(KEY_SCREEN_TAP_WAKEUP, isChecked)
            }
        }
    }

}