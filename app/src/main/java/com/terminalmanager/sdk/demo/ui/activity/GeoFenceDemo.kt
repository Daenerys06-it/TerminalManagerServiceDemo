package com.terminalmanager.sdk.demo.ui.activity

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Message
import android.text.TextUtils
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.widget.Toast
import com.kozen.terminalmanager.TerminalManager
import com.kozen.terminalmanager.aidl.location.entity.GeoFence
import com.kozen.terminalmanager.location.constant.LocationConstant
import com.terminalmanager.sdk.demo.databinding.ActivityGeoFenceBinding

import com.terminalmanager.sdk.demo.R
import com.terminalmanager.sdk.demo.base.BaseActivity

class GeoFenceDemo : BaseActivity<ActivityGeoFenceBinding>(), OnClickListener {

    companion object {
        private const val TAG = "GeoFenceDemo"

        private const val RESULT_BROADCAST_ACTION: String =
            "com.terminalmanager.geofencedemo.action"
        private const val PKG_NAME = "com.terminalmanager.sdk.demo"
    }

    private lateinit var binding: ActivityGeoFenceBinding

    override fun getContentViewBinding(): ActivityGeoFenceBinding {
        binding = ActivityGeoFenceBinding.inflate(layoutInflater)
        return binding
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onCreateView(savedInstanceState: Bundle?) {
        setTitle(getString(R.string.app_name))
        setVersionVisible(View.GONE)

        initView()
        // Registration positioning result broadcast
        val filter = IntentFilter()
        filter.addAction(RESULT_BROADCAST_ACTION)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(geoFenceResultReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(geoFenceResultReceiver, filter)
        }
        // Initialize positioning module
        initGeoFence()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            this.unregisterReceiver(geoFenceResultReceiver)
        } catch (e: Exception) {

        }
        // close location module
        TerminalManager.locationManager?.onDestroy()
    }

    private fun initView() {
        binding.tvResult.movementMethod = ScrollingMovementMethod.getInstance()

        binding.btnAddGeo.setOnClickListener(this)
        binding.btnRemoveGeo.setOnClickListener(this)
        binding.rgGroup.setOnCheckedChangeListener { _, checkedId ->
            TerminalManager.locationManager?.onDestroy()
            initGeoFence()
        }
    }

    override fun onClick(v: View) {
        when (v.id) {
            binding.btnAddGeo.id -> {
                addGeoFence()
            }

            binding.btnRemoveGeo.id -> {
                binding.tvResult.text = ""
                removeGeoFence()
            }
        }
    }

    // receive result broadcast
    private val geoFenceResultReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            Log.d(TAG, "geoFenceResultReceiver:: ${intent.action}")
            if (intent.action == RESULT_BROADCAST_ACTION) {
                val bundle = intent.extras
                val customId = bundle?.getString(LocationConstant.GEO_BUNDLE_KEY_CUSTOMID)
                val status = bundle?.getInt(LocationConstant.GEO_BUNDLE_KEY_FENCESTATUS)
                val sb = StringBuffer()
                when (status) {
                    LocationConstant.GEO_STATUS_LOCFAIL -> sb.append(getString(R.string.text_location_failed))
                    LocationConstant.GEO_STATUS_IN -> sb.append(getString(R.string.text_enter_fence))
                    LocationConstant.GEO_STATUS_OUT -> sb.append(getString(R.string.text_leave_fence))
                    else -> {}
                }
                if (status != LocationConstant.GEO_STATUS_LOCFAIL) {
                    if (!TextUtils.isEmpty(customId)) {
                        sb.append(", customId = $customId")
                    }
                }
                val str = sb.toString()
                val msg = Message.obtain()
                msg.obj = str
                msg.what = 2
                handler.sendMessage(msg)
            }
        }
    }

    var handler: Handler = object : Handler() {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                0 -> {
                    binding.tvResult.text = ""
                    val sb = StringBuffer()
                    sb.append("${getString(R.string.text_add_fence_success)}:\n")
                    val customId = msg.obj as String
                    if (!TextUtils.isEmpty(customId)) {
                        sb.append("customId: $customId\n")
                    }
                    val bundle = msg.data
                    val geoFenceList = bundle.getParcelableArrayList<GeoFence>("geoFenceList")
                    if (geoFenceList != null) {
                        sb.append("${getString(R.string.text_detail_info)}:$geoFenceList\n")
                    }
                    binding.tvResult.text = sb.toString()
                }

                1 -> {
                    binding.tvResult.text = ""
                    val errorCode = msg.arg1
                    binding.tvResult.text =
                        "${getString(R.string.text_add_fence_failed)}:$errorCode"
                }

                2 -> {
                    val statusStr = msg.obj as String
                    showToast("${getString(R.string.text_fence_result_notification)}: $statusStr")
                }

                else -> {}
            }
        }
    }

    private fun initGeoFence() {
        if (binding.rbGaode.isChecked) {
            TerminalManager.locationManager?.open(LocationConstant.LocationType.AMAP)
        } else if (binding.rbBaidu.isChecked) {
            TerminalManager.locationManager?.open(LocationConstant.LocationType.BAIDU)
        } else {
            TerminalManager.locationManager?.open()
        }
        // register listener
        TerminalManager.locationManager?.registerGeoFenceCreateListener { geoFenceList, errorCode, customId ->
            val msg = Message.obtain()
            if (errorCode == 0) { // create success
                val bundle = Bundle()
                bundle.putParcelableArrayList("geoFenceList", ArrayList(geoFenceList))
                msg.data = bundle
                msg.obj = customId
                msg.what = 0
            } else { // create failed
                msg.arg1 = errorCode
                msg.what = 1
            }
            handler.sendMessage(msg)
        }
        // set receive message broadcast
        TerminalManager.locationManager?.setGeoFenceResultAction(
            RESULT_BROADCAST_ACTION, PKG_NAME
        )
    }

    private fun addGeoFence() {
        // get parameter
        var longitude = 0.0
        var latitude = 0.0
        var radius = 0.0f
        var customId = ""
        if (binding.pluginGeoOption.rbCustom.isChecked) {
            longitude = binding.pluginGeoOption.etLongitude.text.toString().trim()
                .takeIf { it.isNotBlank() }?.toDoubleOrNull() ?: 0.0
            latitude =
                binding.pluginGeoOption.etLatitude.text.toString().trim().takeIf { it.isNotBlank() }
                    ?.toDoubleOrNull() ?: 0.0
            radius =
                binding.pluginGeoOption.etRadius.text.toString().trim().takeIf { it.isNotBlank() }
                    ?.toFloat() ?: radius
            customId = binding.pluginGeoOption.etId.text.toString().trim()
        } else if (binding.pluginGeoOption.rbMeiguo.isChecked) {
            longitude = -122.419
            latitude = 37.7749
            radius = 500.0f
            customId = "xctest"
        }
        // Add geofencing
        var res =
            TerminalManager.locationManager?.addGeoFence(longitude, latitude, radius, customId)
        // Display operation information
        binding.tvResult.text = res.toString()
    }

    private fun removeGeoFence() {
        TerminalManager.locationManager?.removeAllGeoFence()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}