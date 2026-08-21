package com.terminalmanager.sdk.demo.ui.activity

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import com.kozen.terminalmanager.TerminalManager
import com.kozen.terminalmanager.location.constant.LocationConstant
import com.kozen.terminalmanager.location.constant.LocationConstant.LocationType
import com.kozen.terminalmanager.aidl.location.entity.LocationClientOption
import com.terminalmanager.sdk.demo.R
import com.terminalmanager.sdk.demo.base.BaseActivity
import com.terminalmanager.sdk.demo.databinding.ActivityLocationBinding

class LocationDemo : BaseActivity<ActivityLocationBinding>(), OnClickListener {

    companion object {
        private const val TAG = "LocationDemo"
    }

    private lateinit var binding: ActivityLocationBinding
    private var currentLocationType = LocationType.BAIDU

    override fun getContentViewBinding(): ActivityLocationBinding {
        binding = ActivityLocationBinding.inflate(layoutInflater)
        return binding
    }

    override fun onCreateView(savedInstanceState: Bundle?) {
        initView()
        initLoc()
    }

    override fun onDestroy() {
        super.onDestroy()
        TerminalManager.locationManager?.onDestroy()
    }

    private fun initView() {
        setTitle(getString(R.string.app_name))
        setVersionVisible(View.GONE)
        binding.tvResult.movementMethod = ScrollingMovementMethod.getInstance()

        binding.btnStartLoc.setOnClickListener(this)
        binding.btnStopLoc.setOnClickListener(this)
        binding.rgGroup.setOnCheckedChangeListener { _, checkedId ->
            TerminalManager.locationManager?.onDestroy()
            initLoc()
        }
    }

    override fun onClick(v: View) {
        when (v.id) {
            binding.btnStartLoc.id -> {
                setViewEnable(false)
                startOnceLoc()
            }

            binding.btnStopLoc.id -> {
                setViewEnable(true)
                binding.tvResult.text = ""
                stopLocation()
            }
        }
    }

    private fun initLoc() {
        // init location module
        if (binding.rbGaode.isChecked) {
            currentLocationType = LocationType.AMAP
            TerminalManager.locationManager?.open(LocationType.AMAP)
        } else if (binding.rbBaidu.isChecked) {
            currentLocationType = LocationType.BAIDU
            TerminalManager.locationManager?.open(LocationType.BAIDU)
        } else {
            currentLocationType = LocationType.BAIDU
            TerminalManager.locationManager?.open()
        }
        // init location callback
        TerminalManager.locationManager?.registerLocationListener { mapLocation, errorCode, errorDetail ->
            Log.d(TAG, "[onLocationChanged]errorCode = $errorCode, errorDetail = $errorDetail")
            binding.tvResult.text = ""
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
            binding.tvResult.text = sb.toString()
        }
    }

    private fun startOnceLoc() {
        // set location parameter
        TerminalManager.locationManager?.setLocationOption(getLocationOption())
        // start location
        var res = TerminalManager.locationManager?.startOnceLocation()
        binding.tvResult.text = res.toString()
    }

    private fun stopLocation() {
        TerminalManager.locationManager?.stopLocation()
    }

    private fun getLocationOption(): LocationClientOption {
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

        return locOption
    }

    private fun setViewEnable(enable: Boolean) {
        for (i in 0 until binding.rgGroup.childCount) {
            binding.rgGroup.getChildAt(i).isEnabled = enable
        }
        var count = binding.pluginLocOption.rgLocationMode.childCount
        for (i in 0 until count) {
            binding.pluginLocOption.rgLocationMode.getChildAt(i).isEnabled = enable
        }
        binding.pluginLocOption.etHttpTimeout.isEnabled = enable
        binding.pluginLocOption.cbNeedAddress.isEnabled = enable
        for (i in 0 until binding.pluginLocOption.rgLanguage.childCount) {
            binding.pluginLocOption.rgLanguage.getChildAt(i).isEnabled = enable
        }
        for (i in 0 until binding.pluginLocOption.rgSignal.childCount) {
            binding.pluginLocOption.rgSignal.getChildAt(i).isEnabled = enable
        }
        binding.btnStartLoc.isEnabled = enable
    }
}