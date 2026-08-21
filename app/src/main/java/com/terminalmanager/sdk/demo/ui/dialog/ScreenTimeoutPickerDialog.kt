package com.terminalmanager.sdk.demo.ui.dialog

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.terminalmanager.sdk.demo.R

class ScreenTimeoutPickerDialog : DialogFragment() {

    private val screenTimeoutArray = listOf(
        "0", "15", "30", "60",
        "300", "1800"
    )

    // selected index
    private var selectedIndex = -1

    interface OnScreenTimeoutSelectedListener {
        fun onScreenTimeoutSelected(timeOut: Int)
    }

    private var listener: OnScreenTimeoutSelectedListener? = null

    fun setOnScreenTimeoutSelectedListener(listener: OnScreenTimeoutSelectedListener) {
        this.listener = listener
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return AlertDialog.Builder(requireContext()).apply {
            setTitle(R.string.text_select_screen_timeout)
            setSingleChoiceItems(screenTimeoutArray.toTypedArray(), -1) { _, which ->
                // update index
                selectedIndex = which
            }
            setPositiveButton(R.string.text_sure) { _, _ ->
                if (selectedIndex != -1) {
                    val selectedTimeZone = screenTimeoutArray[selectedIndex]
                    listener?.onScreenTimeoutSelected(selectedTimeZone.toInt())
                } else {
                    Toast.makeText(
                        context,
                        R.string.text_please_select_screen_timeout,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            setNegativeButton(R.string.text_cancel) { dialog, _ ->
                dialog.dismiss()
            }
        }.create()
    }
}