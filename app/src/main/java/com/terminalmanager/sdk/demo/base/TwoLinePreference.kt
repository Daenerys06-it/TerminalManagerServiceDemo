package com.terminalmanager.sdk.demo.base

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.withStyledAttributes
import com.terminalmanager.sdk.demo.R
import com.terminalmanager.sdk.demo.databinding.PreferenceTwoLineBinding

class TwoLinePreference @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : LinearLayout(context, attrs, defStyle) {

    private val binding: PreferenceTwoLineBinding =
        PreferenceTwoLineBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        orientation = VERTICAL
        isClickable = true
        isFocusable = true
        background =
            context.obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground))
                .getDrawable(0)

        context.withStyledAttributes(attrs, R.styleable.TwoLineSettingPreference) {
            binding.titleText.text = getString(R.styleable.TwoLineSettingPreference_titleText) ?: ""
            binding.summaryText.text =
                getString(R.styleable.TwoLineSettingPreference_summaryText) ?: ""
        }

        setOnClickListener {
            clickListener?.invoke(id, this@TwoLinePreference)
        }
    }

    fun setTitle(text: String) {
        binding.titleText.text = text
    }

    fun setSubtitle(text: String) {
        binding.summaryText.text = text
    }

    private var clickListener: ((viewId: Int, view: View) -> Unit)? = null

    fun setOnPreferenceClickListener(listener: (viewId: Int, view: View) -> Unit) {
        this.clickListener = listener
    }
}
