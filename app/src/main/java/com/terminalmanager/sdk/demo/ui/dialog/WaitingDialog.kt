package com.terminalmanager.sdk.demo.ui.dialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.animation.AnimationUtils
import android.widget.ImageView
import com.terminalmanager.sdk.demo.R

class WaitingDialog(context: Context) : Dialog(context, R.style.RotateAnimationDialog) {

    private var loadingImageView: ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_waiting)

        window?.apply {
            val params = attributes
            params.gravity = Gravity.CENTER
            attributes = params
        }

        setCanceledOnTouchOutside(false)
    }

    override fun show() {
        super.show()
        loadingImageView = findViewById(R.id.loading_image)
        val rotation = AnimationUtils.loadAnimation(context, R.anim.rotate_animation)
        loadingImageView?.startAnimation(rotation)
    }

    override fun dismiss() {
        super.dismiss()
        loadingImageView?.clearAnimation()
    }
}