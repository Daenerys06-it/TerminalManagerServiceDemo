package com.terminalmanager.sdk.demo.ui.activity

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.text.TextUtils
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.widget.Toast
import com.kozen.terminalmanager.TerminalManager
import com.kozen.terminalmanager.aidl.location.entity.LocationClientOption
import com.kozen.terminalmanager.aidl.location.entity.MapLocation
import com.kozen.terminalmanager.aidl.location.entity.GeoFence
import com.kozen.terminalmanager.errorcode.LocationError
import com.kozen.terminalmanager.location.constant.LocationConstant
import com.kozen.terminalmanager.location.constant.LocationConstant.LocationType
import com.terminalmanager.sdk.demo.databinding.ActivityLocationApiBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

import com.terminalmanager.sdk.demo.R
import com.terminalmanager.sdk.demo.base.BaseActivity

class LocationApiTest : BaseActivity<ActivityLocationApiBinding>(), View.OnClickListener {

    companion object {
        private const val TAG = "LocationApiTestDemo"
        private const val PKG_NAME = "com.terminalmanager.sdk.demo"
        private const val SUCCESS = 0

        // Automatically clear over 1000 characters
        private const val TEST_RESULT_THRESHOLD = 1000
    }

    private lateinit var binding: ActivityLocationApiBinding
    private var testResultStr: StringBuilder = StringBuilder()
    private var geoFenceResultBroadcastAction: String = ""
    private var coroutineScope = CoroutineScope(Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var currentLocationType = LocationType.BAIDU

    override fun getContentViewBinding(): ActivityLocationApiBinding {
        binding = ActivityLocationApiBinding.inflate(layoutInflater)
        return binding
    }

    override fun onCreateView(savedInstanceState: Bundle?) {
        setTitle(getString(R.string.app_name))
        setVersionVisible(View.GONE)

        testResultStr.clear()
        binding.tvResult.movementMethod = ScrollingMovementMethod.getInstance()
        binding.rbDef.isChecked = true
        bindBtnClickAction()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Activity onDestroy")
        try {
            this.unregisterReceiver(geoFenceResultReceiver)
        } catch (e: Exception) {

        }
        destroy()
        coroutineScope.cancel()
    }

    private fun bindBtnClickAction() {
        binding.btnClearData.setOnClickListener(this)
        binding.btnOpen.setOnClickListener(this)
        binding.btnOpenKey.setOnClickListener(this)
        binding.btnClose.setOnClickListener(this)
        binding.btnRegisterLocationListener.setOnClickListener(this)
        binding.btnUnregisterLocationListener.setOnClickListener(this)
        binding.btnLocOption.setOnClickListener(this)
        binding.btnOnceLoc.setOnClickListener(this)
        binding.btnStopLoc.setOnClickListener(this)
        binding.btnGeoCreateLis.setOnClickListener(this)
        binding.btnAddAction.setOnClickListener(this)
        binding.btnAddGeo.setOnClickListener(this)
        binding.btnRemoveGeo.setOnClickListener(this)
        binding.btnBlockApk.setOnClickListener(this)
        binding.btnRemoveApk.setOnClickListener(this)
        binding.btnIsBlock.setOnClickListener(this)
        binding.btnBlockList.setOnClickListener(this)
    }

    override fun onClick(v: View) {
        when (v.id) {
            binding.btnClearData.id -> {
                clearMsg()
            }

            binding.btnOpen.id -> {
                open()
            }

            binding.btnOpenKey.id -> {
                openByKey()
            }

            binding.btnClose.id -> {
                destroy()
            }

            binding.btnRegisterLocationListener.id -> {
                registerLocationListener()
            }

            binding.btnUnregisterLocationListener.id -> {
                unRegisterLocationListener()
            }

            binding.btnLocOption.id -> {
                setLocationOption()
            }

            binding.btnOnceLoc.id -> {
                startOnceLocation()
            }

            binding.btnStopLoc.id -> {
                stopLocation()
            }

            binding.btnGeoCreateLis.id -> {
                setGeoFenceCreateListener()
            }

            binding.btnAddAction.id -> {
                createPendingIntent()
            }

            binding.btnAddGeo.id -> {
                addGeoFence()
            }

            binding.btnRemoveGeo.id -> {
                removeAllGeoFence()
            }

            binding.btnBlockApk.id -> {
                addToBlockOpenAppList()
            }

            binding.btnRemoveApk.id -> {
                removeFromBlockOpenAppList()
            }

            binding.btnIsBlock.id -> {
                isInBlockOpenAppList()
            }

            binding.btnBlockList.id -> {
                getBlockOpenAppList()
            }
        }
    }

    private fun open() {
        var logType = ""
        val res = if (binding.rbGaode.isChecked) {
            logType = "GaoDe"
            currentLocationType = LocationType.AMAP
            TerminalManager.locationManager?.open(LocationType.AMAP)
        } else if (binding.rbBaidu.isChecked) {
            logType = "BaiDu"
            currentLocationType = LocationType.BAIDU
            TerminalManager.locationManager?.open(LocationType.BAIDU)
        } else {
            logType = "Def(BaiDu)"
            currentLocationType = LocationType.BAIDU
            TerminalManager.locationManager?.open()
        }

        showOperationMsg(operation = "${getString(R.string.text_open)} $logType", code = res)
    }

    private fun openByKey() {
        var keyStr = binding.etOpenKey.text.toString().trim()
        if (keyStr.isNullOrBlank()) {
            showToast(getString(R.string.text_key_not_exist))
        }

        var logType = ""
        val res = if (binding.rbGaode.isChecked) {
            logType = "GaoDe"
            currentLocationType = LocationType.AMAP
            TerminalManager.locationManager?.open(keyStr, LocationType.AMAP)
        } else if (binding.rbBaidu.isChecked) {
            logType = "BaiDu"
            currentLocationType = LocationType.BAIDU
            TerminalManager.locationManager?.open(keyStr, LocationType.BAIDU)
        } else {
            logType = "Def(BaiDu)"
            currentLocationType = LocationType.BAIDU
            TerminalManager.locationManager?.open(keyStr)
        }

        showOperationMsg(
            operation = "${getString(R.string.text_use_specified_key_open)} $logType",
            code = res,
            msg = keyStr
        )
    }

    private fun destroy() {
        TerminalManager.locationManager?.onDestroy()
        showOperationMsg(operation = getString(R.string.text_destory), code = SUCCESS)
    }

    // ===========================定位相关============================
    private fun setLocationOption() {
        var locOption = LocationClientOption()
        // location mode
        if (binding.pluginLocOption.rbBatterySaving.isChecked) {
            locOption.setLocationMode(LocationConstant.LocationMode.Battery_Saving)
        } else if (binding.pluginLocOption.rbDeviceSensors.isChecked) {
            locOption.setLocationMode(LocationConstant.LocationMode.Device_Sensors)
        } else if (binding.pluginLocOption.rbHightAccuracy.isChecked) {
            locOption.setLocationMode(LocationConstant.LocationMode.Hight_Accuracy)
        }
        // network location timeout
        var httpTimeOutStr = binding.pluginLocOption.etHttpTimeout.text.toString().trim()
        if (!httpTimeOutStr.isNullOrBlank()) {
            locOption.setHttpTimeOut(httpTimeOutStr.toLong())
        }
        // Whether to return reverse geographic address information
        locOption.setNeedAddress(binding.pluginLocOption.cbNeedAddress.isChecked)
        // Reverse Geographic Information Language
        if (binding.pluginLocOption.rbLanguageDefault.isChecked) {
            locOption.setGeoLanguage(LocationConstant.GeoLanguage.DEFAULT)
        } else if (binding.pluginLocOption.rbLanguageZH.isChecked) {
            locOption.setGeoLanguage(LocationConstant.GeoLanguage.ZH)
        } else if (binding.pluginLocOption.rbLanguageEN.isChecked) {
            locOption.setGeoLanguage(LocationConstant.GeoLanguage.EN)
        }
        // Signal Selection
        if (binding.pluginLocOption.rbSignalDefault.isChecked) {
            locOption.setSignalMode(LocationConstant.SignalMode.DEFAULT)
        } else if (binding.pluginLocOption.rbSignalGps.isChecked) {
            locOption.setSignalMode(LocationConstant.SignalMode.GPS_FIRST)
        } else if (binding.pluginLocOption.rbSignalBeidou.isChecked) {
            locOption.setSignalMode(LocationConstant.SignalMode.BEIDOU_FIRST)
        }

        var res = TerminalManager.locationManager?.setLocationOption(locOption)
        showOperationMsg(
            operation = "Set positioning parameters",
            code = res,
            msg = locOption.toString()
        )
    }

    private fun startOnceLocation() {
        var res = TerminalManager.locationManager?.startOnceLocation()
        showOperationMsg(operation = getString(R.string.text_single_positioning), code = res)
    }

    private fun registerLocationListener() {
        var res =
            TerminalManager.locationManager?.registerLocationListener { mapLocation, errorCode, errorDetail ->
                Log.d(TAG, "[onLocationChanged]errorCode = $errorCode, errorDetail = $errorDetail")
                coroutineScope.launch {
                    handlerLocResult(mapLocation, errorCode)
                }
            }
        showOperationMsg(
            operation = getString(R.string.text_register_location_callback),
            code = res
        )
    }

    private fun handlerLocResult(mapLocation: MapLocation, errorCode: Int) {
        val sb = StringBuffer()
        if (errorCode == 0) {
            sb.append("\n\n${getString(R.string.text_positioning_success)}:\n")
            sb.append("${getString(R.string.text_positioning_type)}:${mapLocation.locationType}\n")
            sb.append("${getString(R.string.text_longitude)}:${mapLocation.longitude}\n")
            sb.append("${getString(R.string.text_latitude)}:${mapLocation.latitude}\n")
            sb.append("${getString(R.string.text_accuracy)}:${mapLocation.accuracy}\n")
            sb.append("${getString(R.string.text_provider)}:${mapLocation.provider}\n")
            sb.append("${getString(R.string.text_speed)}:${mapLocation.speed}${getString(R.string.text_meter_second)}\n")
            sb.append("${getString(R.string.text_available_satellite)}:${mapLocation.satellites}\n")
            sb.append("${getString(R.string.text_country)}: ${mapLocation.country}\n")
            sb.append("${getString(R.string.text_province)}:${mapLocation.province}\n")
            sb.append("${getString(R.string.text_city)}:${mapLocation.city}\n")
            sb.append("${getString(R.string.text_city_code)}:${mapLocation.cityCode}\n")
            sb.append("${getString(R.string.text_district)}:${mapLocation.district}\n")
            sb.append("${getString(R.string.text_ad_code)}:${mapLocation.adCode}\n")
            sb.append("${getString(R.string.text_address)}: ${mapLocation.address}\n")
            sb.append("${getString(R.string.text_is_wifi_enable)}:${mapLocation.isWifiAble}\n")
            sb.append("${getString(R.string.text_gps_status)}:${mapLocation.gpsStatus}\n")
            sb.append("${getString(R.string.text_network_type)}:${mapLocation.networkType}\n")
            sb.append(
                "${getString(R.string.text_network_positioning)}:${mapLocation.netUseTime}${
                    getString(
                        R.string.text_millisecond
                    )
                }\n"
            )
            sb.append("${getString(R.string.text_trust_level)}:${mapLocation.trustedLevel}\n")
            sb.append("${getString(R.string.text_gps_accuracy_status)}: ${mapLocation.gpsAccuracyStatus}\n")
        } else {
            sb.append("\n\n${getString(R.string.text_location_failed)}:\n")
            if (currentLocationType == LocationType.AMAP)
                sb.append("${getString(R.string.text_amap_error_code)}:${mapLocation.amapErrorCode}\n")
            sb.append("${getString(R.string.text_device_manager_error_code)}:${mapLocation.terminalErrorCode}\n")
            sb.append("${getString(R.string.text_error_detail)}:${mapLocation.errorDetail}\n")
        }
        appendMsg(sb.toString())
    }

    private fun unRegisterLocationListener() {
        var res = TerminalManager.locationManager?.unRegisterLocationListener()
        showOperationMsg(operation = getString(R.string.text_remove_location_listener), code = res)
    }

    private fun stopLocation() {
        var res = TerminalManager.locationManager?.stopLocation()
        showOperationMsg(operation = getString(R.string.stopLocation), code = res)
    }

    // ===========================地理围栏相关============================
    private fun addGeoFence() {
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

        var res =
            TerminalManager.locationManager?.addGeoFence(longitude, latitude, radius, customId)
        showOperationMsg(
            operation = getString(R.string.addFence),
            code = res,
            msg = "longitude = $longitude, latitude=$latitude, radius=$radius, customId=$customId"
        )
    }

    private fun setGeoFenceCreateListener() {
        var res =
            TerminalManager.locationManager?.registerGeoFenceCreateListener() { geoFenceList, errorCode, customId ->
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
        showOperationMsg(
            operation = getString(R.string.text_register_fence_result_listener),
            code = res
        )
    }

    private fun createPendingIntent() {
        var etAction = binding.etAction.text.toString().trim()
        if (!etAction.isNullOrBlank() && etAction != geoFenceResultBroadcastAction) {
            if (!geoFenceResultBroadcastAction.isNullOrBlank()) {
                try {
                    this.unregisterReceiver(geoFenceResultReceiver)
                } catch (e: Exception) {

                }
            }

            geoFenceResultBroadcastAction = etAction
            try {
                val filter = IntentFilter()
                filter.addAction(geoFenceResultBroadcastAction)
                if (Build.VERSION.SDK_INT >= 33) {
                    // Android 33 above
                    registerReceiver(geoFenceResultReceiver, filter, Context.RECEIVER_EXPORTED)
                } else {
                    // Android 33 under
                    registerReceiver(geoFenceResultReceiver, filter)
                }

                var res = TerminalManager.locationManager?.setGeoFenceResultAction(
                    geoFenceResultBroadcastAction, PKG_NAME
                )
                showOperationMsg(
                    operation = getString(R.string.text_add_fence_notification),
                    code = res
                )
            } catch (e: Exception) {
                showToast(getString(R.string.text_add_fence_location_result_failed))
            }
        }
    }

    private val geoFenceResultReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == geoFenceResultBroadcastAction) {
                val bundle = intent.extras
                val customId = bundle?.getString(LocationConstant.GEO_BUNDLE_KEY_CUSTOMID)
                val status = bundle?.getInt(LocationConstant.GEO_BUNDLE_KEY_FENCESTATUS)
                Log.d(TAG, "geoFenceResultReceiver:: status = $status")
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
                if (status != null) {
                    msg.arg1 = status
                }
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
                    val sb = StringBuffer()
                    sb.append("\n\n${getString(R.string.text_add_fence_success)}:\n")
                    val customId = msg.obj as String
                    if (!TextUtils.isEmpty(customId)) {
                        sb.append("customId: $customId\n")
                    }
                    val bundle = msg.data
                    val geoFenceList = bundle.getParcelableArrayList<GeoFence>("geoFenceList")
                    if (geoFenceList != null) {
                        sb.append("${getString(R.string.text_detail_info)}:$geoFenceList\n")
                    }
                    appendMsg(msg = "$sb")
                }

                1 -> {
                    val errorCode = msg.arg1
                    appendMsg(msg = "\n\n${getString(R.string.text_add_fence_failed)}:$errorCode")
                }

                2 -> {
                    val statusStr = msg.obj as String
                    appendMsg(msg = "\n\n${getString(R.string.text_fence_result_notification)}：\n$statusStr")
                }

                else -> {}
            }
        }
    }

    private fun removeAllGeoFence() {
        var res = TerminalManager.locationManager?.removeAllGeoFence()
        showOperationMsg(operation = getString(R.string.removeFence), code = res)
    }

    // ===========================APK控制相关============================
    private fun addToBlockOpenAppList() {
        var pkgName = binding.etApkPkg.text.toString().trim()
        var res = TerminalManager.locationManager?.addToBlockOpenAppList(pkgName)
        showOperationMsg(
            operation = getString(R.string.text_disable_apk),
            code = res,
            msg = pkgName
        )
    }

    private fun removeFromBlockOpenAppList() {
        var pkgName = binding.etApkPkg.text.toString().trim()
        var res = TerminalManager.locationManager?.removeFromBlockOpenAppList(pkgName)
        showOperationMsg(
            operation = getString(R.string.text_remove_disable_apk),
            code = res,
            msg = pkgName
        )
    }

    private fun isInBlockOpenAppList() {
        var pkgName = binding.etApkPkg.text.toString().trim()
        var res = TerminalManager.locationManager?.isInBlockOpenAppList(pkgName)
        showOperationMsg(
            operation = getString(R.string.text_apk_disable_state),
            code = if (res == true) SUCCESS else 1,
            msg = "$pkgName，${if (res == true) getString(R.string.text_disable) else getString(R.string.text_not_disable)}"
        )
    }

    private fun getBlockOpenAppList() {
        var pkgList = TerminalManager.locationManager?.blockOpenAppList
        showOperationMsg(
            operation = getString(R.string.text_disable_app_list),
            code = if (pkgList == null) LocationError.ERROR_UNKNOWN else SUCCESS,
            msg = "$pkgList"
        )
    }

    // ===========================辅助方法============================
    private fun clearMsg() {
        testResultStr.clear()
        binding.tvResult.text = testResultStr.toString()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showOperationMsg(
        operation: String? = null,
        code: Int? = null,
        msg: String? = null
    ) {
        var operaStr = ""
        // operation
        if (operation != null) {
            operaStr = "\n\ncommand：$operation"
        }
        // Error details
        var result = when {
            code == null -> {
                "\nnull = SDK not initial"
            }

            code == SUCCESS -> {
                "\n0 = operation success"
            }

            code != null && code < 0 -> {
                "\n$code = ${errorCodeMean(code)}"
            }

            else -> {
                ""
            }
        }
        var msgRe = when {
            !msg.isNullOrEmpty() -> {
                "\nmsg = $msg"
            }

            else -> {
                ""
            }
        }
        appendMsg("$operaStr $result $msgRe")
    }

    private fun appendMsg(msg: String) {
        if (testResultStr.length >= TEST_RESULT_THRESHOLD) {
            testResultStr.clear()
        }
        testResultStr.append("$msg")
        mainHandler.post {
            binding.tvResult.text = testResultStr.toString()
            scrollResultToBottom()
        }
    }

    private fun scrollResultToBottom() {
        val layout = binding.tvResult.layout
        if (layout != null) {
            // Calculate the vertical distance that needs to be rolled
            val scrollY = layout.getLineTop(binding.tvResult.lineCount) - binding.tvResult.height
            if (scrollY > 0) {
                // Scroll to the bottom
                binding.tvResult.scrollTo(0, scrollY)
            }
        }
    }

    /**
     * Interpret the meaning of error codes
     */
    private fun errorCodeMean(code: Int): String {
        when (code) {
            LocationError.MANAGER_SERVICE_DISCONNECT -> {
                return getString(R.string.text_device_manager_not_init)
            }

            LocationError.ERROR_PARAMETERS_INVALID -> {
                return getString(R.string.text_parameter_invalid)
            }

            LocationError.ERROR_INIT -> {
                return getString(R.string.text_location_not_open)
            }

            LocationError.ERROR_POSITIONING_PROGRESS -> {
                return getString(R.string.text_location_processing_tips)
            }

            LocationError.ERROR_UNKNOWN -> {
                return getString(R.string.text_unknown_error)
            }

            LocationError.ERROR_MISS_PERMISSIONS -> {
                return getString(R.string.text_missing_location_permission)
            }

            LocationError.ERROR_LOC_OCCUPIED -> {
                return "Conflict in positioning methods. Before using a new positioning method to enable positioning, the current positioning method needs to be released first."
            }

            LocationError.ERROR_NO_SUPPORT_GEO_LANG -> {
                return "Baidu Maps does not support setting reverse geographic information language"
            }

            LocationError.ERROR_NO_SUPPORT_SIGNAL_MODE -> {
                return "Baidu Maps does not support signal selection"
            }

            LocationError.ERROR_LOCATION_FAILED -> {
                return "Location failed"
            }

            else -> {
                return code.toString()
            }
        }
    }
}