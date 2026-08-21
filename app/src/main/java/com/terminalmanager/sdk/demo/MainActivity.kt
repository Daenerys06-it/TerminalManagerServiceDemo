package com.terminalmanager.sdk.demo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.terminalmanager.sdk.demo.base.BaseActivity
import com.terminalmanager.sdk.demo.databinding.ActivityMainBinding
import com.terminalmanager.sdk.demo.ui.utils.DemoRuntimePermissions

class MainActivity : BaseActivity<ActivityMainBinding>() {

    private val requestRuntimePermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val denied = result.filter { !it.value }.keys
        if (denied.isEmpty()) {
            Toast.makeText(this, R.string.text_permissions_granted, Toast.LENGTH_SHORT).show()
        } else {
            val labels = DemoRuntimePermissions.permissionDisplayLabels(this, denied)
            Toast.makeText(
                this,
                getString(R.string.text_permissions_denied, labels.joinToString(", ")),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun getContentViewBinding(): ActivityMainBinding {
        return ActivityMainBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleOpenResourcePageIntent(intent)
        requestMissingDemoRuntimePermissions()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOpenResourcePageIntent(intent)
    }

    override fun onCreateView(savedInstanceState: Bundle?) {
        setTitle(getString(R.string.app_name))  //设置标题
        setVersionVisible(View.VISIBLE)         // 显示版本号
    }

    private fun handleOpenResourcePageIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_RESOURCE_PAGE, false) != true) return
        intent.removeExtra(EXTRA_OPEN_RESOURCE_PAGE)
        val navHost = supportFragmentManager.findFragmentById(R.id.fragment) as? NavHostFragment ?: return
        val navController = navHost.navController
        contentBinding.root.post {
            navigateToResourceFragment(navController)
        }
    }

    private fun navigateToResourceFragment(navController: NavController) {
        if (navController.currentDestination?.id == R.id.fragmentResource) return
        val popped = navController.popBackStack(R.id.fragmentResource, false)
        if (!popped) {
            try {
                navController.navigate(R.id.fragmentResource)
            } catch (e: IllegalArgumentException) {
                Log.w(TAG, "navigate to fragmentResource failed", e)
            }
        }
    }

    private fun requestMissingDemoRuntimePermissions() {
        val missing = DemoRuntimePermissions.permissionsNeedingRequest(this)
        if (missing.isNotEmpty()) {
            requestRuntimePermissionsLauncher.launch(missing.toTypedArray())
        }
    }

    companion object {
        private const val TAG = "MainActivity"
        const val EXTRA_OPEN_RESOURCE_PAGE = "com.terminalmanager.sdk.demo.EXTRA_OPEN_RESOURCE_PAGE"
    }
}