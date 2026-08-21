package com.terminalmanager.sdk.demo.ui.fragment

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.children
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.UriUtils
import com.kozen.terminalmanager.TerminalManager
import com.terminalmanager.sdk.demo.databinding.FragmentCertificationBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.io.IOException
import com.terminalmanager.sdk.demo.R

class FragmentCertification : Fragment() {

    private val TAG = "FragmentCertification"
    private var _binding: FragmentCertificationBinding? = null
    private val binding get() = _binding!!

    private var REQUEST_CODE_UPDATE = 0x11
    private var REQUEST_CODE_DELETE = 0x12

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCertificationBinding.inflate(inflater, container, false)
        bindClickAction()
        return binding.root
    }

    private fun bindClickAction() {
        binding.updateCert.setOnPreferenceClickListener(::onPreferenceClick)
        binding.deleteCert.setOnPreferenceClickListener(::onPreferenceClick)
        binding.showCert.setOnPreferenceClickListener(::onPreferenceClick)
    }

    private val geida_cert = "-----BEGIN CERTIFICATE-----\n" +
            "MIIDmjCCAoICFElXH6wRMdaTijKf64T/y8xMozwIMA0GCSqGSIb3DQEBCwUAMIGL\n" +
            "MQswCQYDVQQGEwJDTjERMA8GA1UECAwIc2hhbmdoYWkxETAPBgNVBAcMCHNoYW5n\n" +
            "aGFpMQ4wDAYDVQQKDAVLT1pFTjEKMAgGA1UECwwBLTEaMBgGA1UEAwwRa296ZW4u\n" +
            "eGMtdGVjaC5jb20xHjAcBgkqhkiG9w0BCQEWD3h4eHh4QGtvemVuLmNvbTAeFw0y\n" +
            "NDExMjcwODEyMzFaFw0zNDExMjUwODEyMzFaMIGGMQswCQYDVQQGEwJDTjERMA8G\n" +
            "A1UECAwIc2hhbmdoYWkxDzANBgNVBAcMBnB1ZG9uZzEOMAwGA1UECgwFS09aRU4x\n" +
            "DzANBgNVBAsMBkdlaWRlYTESMBAGA1UEAwwJZ2lkZWEuY29tMR4wHAYJKoZIhvcN\n" +
            "AQkBFg9zc3Nzc0BnaWRlYS5jb20wggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEK\n" +
            "AoIBAQC5AuFPjE8kT3JRSvg5kLU/Gorh0Tqh72qXo1L8kPAej6ncRYBU/eW+oPAb\n" +
            "UGybcCpO/9DBPZuYEVqRgaOCVHXge6j9Bz/5vuNQCvpvGIhDiMWHnxa0fjLVHjN+\n" +
            "i1uSQKIxYv3NFzi+sKAI35v0etWpTjv5trBjw/1qYiWors8nsWLEz5bDjtWCerEz\n" +
            "s+hotLLWPUrJGnh6rYXxb3tdfeXTowuB3aPYD6KKXERbGJObZbcdbTTn4kSePczC\n" +
            "SpnB1omSjLdc4fTOsEhn3su9hoeCX0DD5dk0aHXuuis8YRekDYHLfQLzqcP0WDZ0\n" +
            "VNMmsEl+KgBRjVhODCm88aNoi5ofAgMBAAEwDQYJKoZIhvcNAQELBQADggEBAM6d\n" +
            "SsLuavUlHZB15Ljqi0cCeIz5I/RiErlRhpPdLETELb0XpqNrRPQY6sD8fjwD1hxk\n" +
            "IFOXsV92Gg8G3Zu1yb81bE5BK4ZiHvjCxVyttiXREP79NblzHox0NrYyQAorqT5S\n" +
            "3D+P3rWJ9USPF3E6gjQFnru+qoRZjAEjEYz357IVxTVSKqkaRhh9fJ5TofSOPa8A\n" +
            "EAEGaPaifwjSrdnFxf+TkL0D7yBIA9rdHOfjQxCJATpJShx4Q69cleXPWNJ1cDq6\n" +
            "sSLaLBok6ijoFvyskoYKVOaE8XreOeeZUmiF/HKkNlIyu++6CVo5qEbcIIzav6CA\n" +
            "B/om/itdKaM28o0880k=\n" +
            "-----END CERTIFICATE-----\n"

    fun onPreferenceClick(viewId: Int, v: View) {
        if (v != null) {
            when (v.id) {
                binding.updateCert.id -> {
                    openDocumentForType("application/x-x509-ca-cert", REQUEST_CODE_UPDATE)
                }
                binding.deleteCert.id -> {
                    openDocumentForType("application/x-x509-ca-cert", REQUEST_CODE_DELETE)
                }
                binding.showCert.id -> {
                    val certInfo = TerminalManager.certificationManager?.appSignatureInfo
                    showAlertDialog(certInfo.toString());
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_UPDATE && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            val file = UriUtils.uri2File(uri)
            Log.d(
                TAG,
                "onActivityResult():: uri = " + uri.toString() + ", file = " + file.absolutePath
            )

            val certLev = TerminalManager.certificationManager?.updateAppSignature(uri?.let {
                readFileContent(
                    it
                )
            })
            Log.d(TAG, "updateAppSignature()::certLev = $certLev")
            Toast.makeText(requireContext(), "update cert $certLev", Toast.LENGTH_LONG).show()
        }

        if (requestCode == REQUEST_CODE_DELETE && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            val file = UriUtils.uri2File(uri)
            Log.d(
                TAG,
                "onActivityResult():: uri = " + uri.toString() + ", file = " + file.absolutePath
            )
            val certLev = TerminalManager.certificationManager?.deleteAppSignature(uri?.let {
                readFileContent(
                    it
                )
            })
            Log.d(TAG, "deleteAppSignature()::certLev = $certLev")
            Toast.makeText(requireContext(), "delete cert $certLev", Toast.LENGTH_LONG).show()
        }
    }

    private fun openDocumentForType(type: String, requestCodeCustomres: Int) {
        try {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false)
            intent.setType(type)
            startActivityForResult(intent, requestCodeCustomres)
            Log.d(TAG, "onClick():: openDocumentForType start activity")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun readFileContent(uri: Uri): String  {
        try {
            context?.contentResolver?.openInputStream(uri)?.use { inputStream ->
                val content = inputStream.bufferedReader().use { it.readText() }
                return content;
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return ""
    }

    private fun showAlertDialog(msg: String) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("certInfo")
        builder.setMessage(msg)
        builder.setPositiveButton(getString(R.string.text_sure)) { dialog, _ ->
            dialog.dismiss()
        }
        builder.setNegativeButton(getString(R.string.text_cancel)) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

}