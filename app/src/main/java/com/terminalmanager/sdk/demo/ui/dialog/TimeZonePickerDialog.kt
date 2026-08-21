package com.terminalmanager.sdk.demo.ui.dialog

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.terminalmanager.sdk.demo.R

class TimeZonePickerDialog : DialogFragment() {

    private val timeZones = listOf(
        "GMT+1", "GMT+2", "GMT+3", "GMT+4",
        "GMT+5", "GMT+6", "GMT+7", "GMT+8", "GMT+9"
    )

    // selected index
    private var selectedIndex = -1

    interface OnTimeZoneSelectedListener {
        fun onTimeZoneSelected(timeZone: String)
    }

    private var listener: OnTimeZoneSelectedListener? = null

    fun setOnTimeZoneSelectedListener(listener: OnTimeZoneSelectedListener) {
        this.listener = listener
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return AlertDialog.Builder(requireContext()).apply {
            setTitle(R.string.text_select_timezone)
            setSingleChoiceItems(timeZones.toTypedArray(), -1) { _, which ->
                // update index
                selectedIndex = which
            }
            setPositiveButton(R.string.text_sure) { _, _ ->
                if (selectedIndex != -1) {
                    val selectedTimeZone = timeZones[selectedIndex]
                    listener?.onTimeZoneSelected(selectedTimeZone)
                } else {
                    Toast.makeText(context, R.string.text_please_select_timezone, Toast.LENGTH_SHORT).show()
                }
            }
            setNegativeButton(R.string.text_cancel) { dialog, _ ->
                dialog.dismiss()
            }
        }.create()
    }
}