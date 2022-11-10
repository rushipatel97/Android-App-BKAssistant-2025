package com.bkassistant.scannerapp.documents

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.FragmentDocumentBinding
import com.bkassistant.scannerapp.documents.adapter.DocumentsListAdapter
import com.bkassistant.scannerapp.documents.adddocument.AddDLPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddDocumentPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddVehicleInfoScanActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDLDocumentsActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.documents.getdocument.GetVehicleInfoDocumentsActivity
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.documentslist.DocumentsMainResponse
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Co_Debtor_Drivers_License
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Configuration_Object
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Drivers_License
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Miscellaneous_Doucments
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Vehicle_Information
import com.bkassistant.scannerapp.utils.DOCUMENTS_LIST
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.setDivider
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class DocumentFragment : BaseFragment(), DocumentsListItemListener {

    lateinit var fragmentDocumentBinding: FragmentDocumentBinding
    var documentsListItem: DocumentListDatum? = null
    private lateinit var documentsListAdapter: DocumentsListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        fragmentDocumentBinding = FragmentDocumentBinding.inflate(inflater, container, false)
        return fragmentDocumentBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Glide.with(this)
            .load(SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.attorneyLogo)
            .fallback(ContextCompat.getDrawable(requireContext(), R.drawable.splash_logo))
            .into(fragmentDocumentBinding.logo)

        if (isNetworkConnected(requireActivity())) {
            getDocumentsListWS()
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }
    }

    private fun captureImage() {
        if (!checkPermission(requireActivity())) {
            permissionsSetup()
        } else {
            openNextActivity()
        }
    }

    private fun openNextActivity() {
        if (documentsListItem?.isUploaded == false) {
            when {
                documentsListItem!!.type.equals(Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), AddDLPhotoActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
                documentsListItem!!.type.equals(Co_Debtor_Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), AddDLPhotoActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
                documentsListItem!!.type.equals(Miscellaneous_Doucments, true) -> {
                    val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
                documentsListItem!!.type.equals(Vehicle_Information, true) -> {
                    val intent = Intent(requireActivity(), AddVehicleInfoScanActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
                else -> {
                    val intent = Intent(requireActivity(), AddDocumentPhotoActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
            }
        } else {
            when {
                documentsListItem!!.type.equals(Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), GetDLDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
                documentsListItem!!.type.equals(Co_Debtor_Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), GetDLDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
                documentsListItem!!.type.equals(Miscellaneous_Doucments, true) -> {
                    val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
                documentsListItem!!.type.equals(Vehicle_Information, true) -> {
                    val intent =
                        Intent(requireActivity(), GetVehicleInfoDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
                else -> {
                    val intent = Intent(requireActivity(), GetDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
            }
        }
    }

    private fun permissionsSetup() {
        permissionsResultCallback.launch(ConstantUtils.PERMISSIONS)
    }

    private val permissionsResultCallback = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val granted = it.entries.all {
            it.value == true
        }
        if (granted) {
            openNextActivity()
        } else {
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    requireActivity(),
                    Manifest.permission.CAMERA
                )
                || ActivityCompat.shouldShowRequestPermissionRationale(
                    requireActivity(),
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) || ActivityCompat.shouldShowRequestPermissionRationale(
                    requireActivity(),
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            ) {
                showDialogCamera(resources.getString(R.string.some_req_permissions))
            } else {
                explainPermission(resources.getString(R.string.open_settings))
            }
        }
    }

    private fun explainPermission(string: String) {
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts(
                    "package",
                    requireActivity().packageName,
                    null
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.data = uri
                startActivity(intent)
            }
            .show()
    }

    private fun showDialogCamera(string: String) {
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                permissionsSetup()
            }
            .show()
    }

    private fun getDocumentsListWS() {
        showLoading()
        AndroidNetworking.get(DOCUMENTS_LIST)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("DOCUMENTS_LIST")
            .setPriority(Priority.HIGH)
            .build()
            .getAsObject(
                DocumentsMainResponse::class.java,
                object : ParsedRequestListener<DocumentsMainResponse?> {
                    override fun onResponse(response: DocumentsMainResponse?) {
                        hideLoading()
                        successDocumentsListAPI(response)
                        Log.e("Response",""+(Gson().toJson(response)))
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successDocumentsListAPI(response: DocumentsMainResponse?) {
        response?.let {
            if (response.status) {
                response.data?.let {
                    documentsListAdapter = response.data!!.documents?.list?.let { it1 ->
                        DocumentsListAdapter(
                            it1, this, requireActivity()
                        )
                    }!!
                    fragmentDocumentBinding.rvDocumentsList.layoutManager =
                        LinearLayoutManager(requireActivity())
                    fragmentDocumentBinding.rvDocumentsList.setDivider(R.drawable.recycler_view_divider)

                    fragmentDocumentBinding.rvDocumentsList.adapter = documentsListAdapter
                }
            } else {
                showToast(response.message)
            }
        }
    }

    override fun onItemSelected(documentsListItem: DocumentListDatum) {
        this.documentsListItem = documentsListItem
        captureImage()
    }


}