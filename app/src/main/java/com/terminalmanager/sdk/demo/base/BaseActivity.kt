package com.terminalmanager.sdk.demo.base

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewbinding.ViewBinding
import com.terminalmanager.sdk.demo.BuildConfig
import com.terminalmanager.sdk.demo.R
import com.terminalmanager.sdk.demo.databinding.ActivityBaseBinding

abstract class BaseActivity<B : ViewBinding> : AppCompatActivity() {

    protected lateinit var rootBinding: ActivityBaseBinding
    protected lateinit var contentBinding: B

    private var versionName: String? = null
    private var buildHash = BuildConfig.BUILD_HASH

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        rootBinding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(rootBinding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.base_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 将内容布局添加到父布局中
        contentBinding = getContentViewBinding()
        rootBinding.layoutContent.addView(contentBinding.root)

        // 设置版本号
        versionName = resources.getString(R.string.app_version)
        rootBinding.tvVersion.text = "V$versionName"

        // 设置水印hash值
        val watermarkStr = resources.getString(R.string.warter_mark, buildHash)
        rootBinding.waterMark.setText("$watermarkStr")

        onCreateView(savedInstanceState)
    }

    abstract fun getContentViewBinding(): B

    abstract fun onCreateView(savedInstanceState: Bundle?)

    /**
     * 设置标题文本
     */
    fun setTitle(titleStr: String) {
        rootBinding.tvTitle.text = titleStr
    }

    /**
     * 设置标题版本号的显示状态（默认隐藏）
     */
    fun setVersionVisible(visible: Int) {
        rootBinding.tvVersion.visibility = if (visible == View.VISIBLE) View.VISIBLE else View.GONE
    }
}