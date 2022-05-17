package com.bkassistant.scannerapp.profile

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.*
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.RadioButton
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.isVisible
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.androidnetworking.interfaces.StringRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.databinding.FragmentProfileBinding
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.configuration.ConfigurationMaritalStatus
import com.bkassistant.scannerapp.model.configuration.ConfigurationState
import com.bkassistant.scannerapp.model.configuration.ConfigurationSuffix
import com.bkassistant.scannerapp.model.profile.*
import com.bkassistant.scannerapp.profile.adapter.MyStateListAdapter
import com.bkassistant.scannerapp.splash.SplashActivity
import com.bkassistant.scannerapp.utils.*
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Configuration_Object
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.DEVICE_TOKEN
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.*

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class ProfileFragment : BaseFragment() {

    lateinit var activitySetupProfileBinding: FragmentProfileBinding
    var configurationSuffixList: List<ConfigurationSuffix> = arrayListOf()
    var configurationStateList: List<ConfigurationState> = arrayListOf()
    var configurationMaritalStatusList: List<ConfigurationMaritalStatus> = arrayListOf()
    var mainSuffixID: Int? = null
    var mainSuffix1ID: Int? = null
    var mainSuffix2ID: Int? = null
    var mainSuffix3ID: Int? = null
    var maritalStatusID: Int? = null
    var countNames: Int = 0
    var basicinfo_parta_id: String = ""
    var basicinfo_anyothername_id: String = ""

    var mainFirstName: String? = null
    var mainMiddleName: String? = null
    var mainLastName: String? = null

    var isAddMoreFirst: Boolean = false
    var addMore1FirstName: String? = null
    var addMore1MiddleName: String? = null
    var addMore1LastName: String? = null

    var isAddMoreSecond: Boolean = false
    var addMore2FirstName: String? = null
    var addMore2MiddleName: String? = null
    var addMore2LastName: String? = null

    var isAddMoreThird: Boolean = false
    var addMore3FirstName: String? = null
    var addMore3MiddleName: String? = null
    var addMore3LastName: String? = null

    var telephoneHome: String? = null
    var telephoneCell: String? = null
    var driverLicense: String? = null
    var dateOfBirth: String? = null
    var emailPerson: String? = null
    var ssnNumber: String? = null
    var itinNumber: String? = null
    var isSSN: Boolean = true
    var isAddress180: Boolean = true
    var isPast8Years: Boolean = true
    var address: String? = null
    var city: String? = null
    var country: String? = null
    var state: String? = null
    var zipcode: String? = null
    var prevdate = Calendar.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        activitySetupProfileBinding = FragmentProfileBinding.inflate(inflater, container, false);
        return activitySetupProfileBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        addMoreNames()
        addAddressDays()
        addMoreLayout()
        deleteMoreLayout()
        dontHaveSSN()
        addDateOfBirth()

        activitySetupProfileBinding.logout.setOnClickListener {
            logoutPopup(resources.getString(R.string.logout_text))
        }

        activitySetupProfileBinding.selectState.setOnClickListener {
            hideKeyboard()
            showSelectStateDialog()
        }

        activitySetupProfileBinding.btnContinue.setOnClickListener {
            if (validations()) {
                if (isNetworkConnected(requireActivity())) {
                    submitDetailsWS()
                } else {
                    showToast(resources.getString(R.string.internet_not_available))
                }
            }
        }

        if (isNetworkConnected(requireActivity())) {
            getProfileSetupWS()
        } else {
            showToast(resources.getString(R.string.internet_not_available))
            setLocalConfiguration()
        }
    }

    private fun addDateOfBirth() {

        prevdate.set(Calendar.YEAR, prevdate.get(Calendar.YEAR) - 18)
        activitySetupProfileBinding.dob.setOnClickListener {
            hideKeyboard()
            showDatePickerDialog()
        }
    }

    private val dateSetListener =
        DatePickerDialog.OnDateSetListener { view, year, month, dayOfMonth ->
            prevdate.set(Calendar.YEAR, year)
            prevdate.set(Calendar.MONTH, month)
            prevdate.set(Calendar.DAY_OF_MONTH, dayOfMonth)

            //TODO date
            if (dayOfMonth < 10) {
                if (month + 1 < 10) {
                    activitySetupProfileBinding.dob.setText(
                        String.format(
                            "0%d/0%d/%d",
                            month + 1,
                            dayOfMonth,
                            year
                        )
                    )
                } else {
                    activitySetupProfileBinding.dob.setText(
                        String.format(
                            "%d/0%d/%d",
                            month + 1,
                            dayOfMonth,
                            year
                        )
                    )
                }
            } else if (month + 1 < 10) {
                activitySetupProfileBinding.dob.setText(
                    String.format(
                        "0%d/%d/%d",
                        month + 1,
                        dayOfMonth,
                        year
                    )
                )
            } else {
                activitySetupProfileBinding.dob.setText(
                    String.format(
                        "%d/%d/%d",
                        month + 1,
                        dayOfMonth,
                        year
                    )
                )
            }
        }

    private fun showDatePickerDialog() {
        val datePickerDialog = DatePickerDialog(
            requireActivity(),
            dateSetListener,
            // set DatePickerDialog to point to today's date when it loads up
            prevdate.get(Calendar.YEAR),
            prevdate.get(Calendar.MONTH),
            prevdate.get(Calendar.DAY_OF_MONTH)
        )

        val maxCalender = Calendar.getInstance()
        maxCalender.set(Calendar.YEAR, maxCalender.get(Calendar.YEAR) - 18)
        maxCalender.get(Calendar.MONTH)
        maxCalender.get(Calendar.DAY_OF_MONTH)
        datePickerDialog.datePicker.maxDate = maxCalender.timeInMillis
        datePickerDialog.show()
    }

    private fun validations(): Boolean {

        if (mainSuffixID == null) {
            shakeView(activitySetupProfileBinding.prefixNameSpinner)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.mainLinear
            )
            showToast(resources.getString(R.string.please_select_suffix))
            return false
        }

        mainFirstName = activitySetupProfileBinding.firstName.text.toString().trim()
        if (TextUtils.isEmpty(mainFirstName)) {
            shakeView(activitySetupProfileBinding.firstName)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.mainLinear
            )
            showToast(resources.getString(R.string.please_enter_first_name))
            return false
        }

        mainMiddleName = activitySetupProfileBinding.middleName.text.toString().trim()
        if (TextUtils.isEmpty(mainMiddleName)) {
            shakeView(activitySetupProfileBinding.middleName)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.mainLinear
            )
            showToast(resources.getString(R.string.please_enter_middle_name))
            return false
        }

        mainLastName = activitySetupProfileBinding.lastName.text.toString().trim()
        if (TextUtils.isEmpty(mainLastName)) {
            shakeView(activitySetupProfileBinding.lastName)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.mainLinear
            )
            showToast(resources.getString(R.string.please_enter_last_name))
            return false
        }

        if (activitySetupProfileBinding.addMoreMainLayout.isVisible) {

            if (activitySetupProfileBinding.addMoreLayout1.isVisible) {

                isAddMoreFirst = true
                if (mainSuffix1ID == null) {
                    shakeView(activitySetupProfileBinding.prefixNameSpinner1)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.lastName
                    )
                    showToast(resources.getString(R.string.please_select_suffix))
                    return false
                }

                addMore1FirstName = activitySetupProfileBinding.firstName1.text.toString().trim()
                if (TextUtils.isEmpty(addMore1FirstName)) {
                    shakeView(activitySetupProfileBinding.firstName1)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.lastName
                    )
                    showToast(resources.getString(R.string.please_enter_first_name))
                    return false
                }

                addMore1MiddleName = activitySetupProfileBinding.middleName1.text.toString().trim()
                if (TextUtils.isEmpty(addMore1MiddleName)) {
                    shakeView(activitySetupProfileBinding.middleName1)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.firstName1
                    )
                    showToast(resources.getString(R.string.please_enter_middle_name))
                    return false
                }

                addMore1LastName = activitySetupProfileBinding.lastName1.text.toString().trim()
                if (TextUtils.isEmpty(addMore1LastName)) {
                    shakeView(activitySetupProfileBinding.lastName1)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.middleName1
                    )
                    showToast(resources.getString(R.string.please_enter_last_name))
                    return false
                }
            }

            if (activitySetupProfileBinding.addMoreLayout2.isVisible) {

                isAddMoreSecond = true
                if (mainSuffix2ID == null) {
                    shakeView(activitySetupProfileBinding.prefixNameSpinner2)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.lastName1
                    )
                    showToast(resources.getString(R.string.please_select_suffix))
                    return false
                }

                addMore2FirstName = activitySetupProfileBinding.firstName2.text.toString().trim()
                if (TextUtils.isEmpty(addMore2FirstName)) {
                    shakeView(activitySetupProfileBinding.firstName2)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.lastName1
                    )
                    showToast(resources.getString(R.string.please_enter_first_name))
                    return false
                }

                addMore2MiddleName = activitySetupProfileBinding.middleName2.text.toString().trim()
                if (TextUtils.isEmpty(addMore2MiddleName)) {
                    shakeView(activitySetupProfileBinding.middleName2)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.firstName2
                    )
                    showToast(resources.getString(R.string.please_enter_middle_name))
                    return false
                }

                addMore2LastName = activitySetupProfileBinding.lastName2.text.toString().trim()
                if (TextUtils.isEmpty(addMore2LastName)) {
                    shakeView(activitySetupProfileBinding.lastName2)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.middleName2

                    )
                    showToast(resources.getString(R.string.please_enter_last_name))
                    return false
                }
            }

            if (activitySetupProfileBinding.addMoreLayout3.isVisible) {

                isAddMoreThird = true
                if (mainSuffix3ID == null) {
                    shakeView(activitySetupProfileBinding.prefixNameSpinner3)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.lastName2
                    )
                    showToast(resources.getString(R.string.please_select_suffix))
                    return false
                }

                addMore3FirstName = activitySetupProfileBinding.firstName3.text.toString().trim()
                if (TextUtils.isEmpty(addMore3FirstName)) {
                    shakeView(activitySetupProfileBinding.firstName3)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.lastName2
                    )
                    showToast(resources.getString(R.string.please_enter_first_name))
                    return false
                }

                addMore3MiddleName = activitySetupProfileBinding.middleName3.text.toString().trim()
                if (TextUtils.isEmpty(addMore3MiddleName)) {
                    shakeView(activitySetupProfileBinding.middleName3)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.firstName3
                    )
                    showToast(resources.getString(R.string.please_enter_middle_name))
                    return false
                }

                addMore3LastName = activitySetupProfileBinding.lastName3.text.toString().trim()
                if (TextUtils.isEmpty(addMore3LastName)) {
                    shakeView(activitySetupProfileBinding.lastName3)
                    scrollToView(
                        activitySetupProfileBinding.mainScrollview,
                        activitySetupProfileBinding.middleName3
                    )
                    showToast(resources.getString(R.string.please_enter_last_name))
                    return false
                }
            }
        } else {
            isAddMoreFirst = false
            isAddMoreSecond = false
            isAddMoreThird = false
        }
        telephoneHome = activitySetupProfileBinding.telephoneHome.text.toString().trim()
        if (TextUtils.isEmpty(telephoneHome)) {
            shakeView(activitySetupProfileBinding.telephoneHome)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.telephoneHome
            )
            showToast(resources.getString(R.string.please_enter_telephone_home_number))
            return false
        }

        telephoneCell = activitySetupProfileBinding.telephoneCell.text.toString().trim()
        if (TextUtils.isEmpty(telephoneCell)) {
            shakeView(activitySetupProfileBinding.telephoneCell)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.telephoneHome
            )
            showToast(resources.getString(R.string.please_enter_telephone_cell_number))
            return false
        }

        driverLicense = activitySetupProfileBinding.driverLicense.text.toString().trim()
        if (TextUtils.isEmpty(driverLicense)) {
            shakeView(activitySetupProfileBinding.driverLicense)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.telephoneCell
            )
            showToast(resources.getString(R.string.please_enter_telephone_driver_license_number))
            return false
        }

        dateOfBirth = activitySetupProfileBinding.dob.text.toString().trim()
        if (TextUtils.isEmpty(dateOfBirth)) {
            shakeView(activitySetupProfileBinding.dob)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.driverLicense
            )
            showToast(resources.getString(R.string.please_enter_telephone_dob))
            return false
        }

        emailPerson = activitySetupProfileBinding.email.text.toString().trim()
        if (TextUtils.isEmpty(emailPerson)) {
            shakeView(activitySetupProfileBinding.email)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.dob
            )
            showToast(resources.getString(R.string.please_enter_email))
            return false
        }

        if (isSSN) {
            ssnNumber = activitySetupProfileBinding.socialSecurityNumber.text.toString().trim()
            if (TextUtils.isEmpty(ssnNumber)) {
                shakeView(activitySetupProfileBinding.socialSecurityNumber)
                scrollToView(
                    activitySetupProfileBinding.mainScrollview,
                    activitySetupProfileBinding.email
                )
                showToast(resources.getString(R.string.please_enter_ssn_number))
                return false
            }
        } else {
            itinNumber = activitySetupProfileBinding.itinNo.text.toString().trim()
            if (TextUtils.isEmpty(itinNumber)) {
                shakeView(activitySetupProfileBinding.itinNo)
                scrollToView(
                    activitySetupProfileBinding.mainScrollview,
                    activitySetupProfileBinding.email
                )
                showToast(resources.getString(R.string.please_enter_itin_number))
                return false
            }
        }

        address = activitySetupProfileBinding.address.text.toString().trim()
        if (TextUtils.isEmpty(address)) {
            shakeView(activitySetupProfileBinding.address)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.dontHaveSsn
            )
            showToast(resources.getString(R.string.please_enter_address))
            return false
        }

        city = activitySetupProfileBinding.city.text.toString().trim()
        if (TextUtils.isEmpty(city)) {
            shakeView(activitySetupProfileBinding.city)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.address
            )
            showToast(resources.getString(R.string.please_enter_city))
            return false
        }

        country = activitySetupProfileBinding.country.text.toString().trim()
        if (TextUtils.isEmpty(country)) {
            shakeView(activitySetupProfileBinding.country)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.city
            )
            showToast(resources.getString(R.string.please_enter_country))
            return false
        }

        if (state == null) {
            shakeView(activitySetupProfileBinding.selectState)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.country
            )
            showToast(resources.getString(R.string.please_enter_state))
            return false
        }

        zipcode = activitySetupProfileBinding.zip.text.toString().trim()
        if (TextUtils.isEmpty(zipcode)) {
            shakeView(activitySetupProfileBinding.zip)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.selectState
            )
            showToast(resources.getString(R.string.please_enter_zipcode))
            return false
        }

        if (maritalStatusID == null) {
            shakeView(activitySetupProfileBinding.maritalStatusRadioGroup)
            scrollToView(
                activitySetupProfileBinding.mainScrollview,
                activitySetupProfileBinding.zip
            )
            showToast(resources.getString(R.string.please_enter_marital_status))
            return false
        }
        return true
    }

    private fun logoutPopup(string: String) {
        MaterialAlertDialogBuilder(requireActivity())
            .setTitle(resources.getString(R.string.logout))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                logoutAPI()
                dialog.cancel()
                // Respond to positive button press

            }
            .show()
    }

    private fun logoutAPI() {

        showLoading()
        AndroidNetworking.get(LOGOUT)
            .setTag("LOGOUT")
            .setPriority(Priority.HIGH)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .build()
            .getAsString(object : StringRequestListener {
                override fun onResponse(response: String?) {
                    println("ResponseeeeS${response}")
                    hideLoading()
                    var deviceToken = SharedData.getString(DEVICE_TOKEN);
                    SharedData.clearSharedPreference()
                    SharedData.saveString(DEVICE_TOKEN, deviceToken)
                    val mainIntent = Intent(requireActivity(), SplashActivity::class.java)
                    startActivity(mainIntent)
                    requireActivity().finishAffinity()
                }

                override fun onError(anError: ANError?) {
                    println("ResponseeeeE${anError?.message}")

                }
            });
//            .getAsObject(
//                LogoutResponse::class.java,
//                object : ParsedRequestListener<LogoutResponse?> {
//                    override fun onResponse(response: LogoutResponse?) {
//                        hideLoading()
//                        SharedData.clearSharedPreference()
//                        val mainIntent = Intent(requireActivity(), SplashActivity::class.java)
//                        startActivity(mainIntent)
//                        requireActivity().finishAffinity()
//
//                    }
//
//                    override fun onError(anError: ANError) {
//                        hideLoading()
//                        anError.message?.let { showToast(it) }
//                    }
//                })
    }


    private fun addMaritalStatus() {
        var count = 1
        activitySetupProfileBinding.maritalStatusRadioGroup.orientation = LinearLayout.VERTICAL;
        for (configurationMarital in configurationMaritalStatusList) {
            val rdbtn = RadioButton(requireActivity())
            rdbtn.id = count
            count++
            val buttonLayoutParams: LinearLayout.LayoutParams =
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            buttonLayoutParams.setMargins(0, 10, 0, 0)
            rdbtn.layoutParams = buttonLayoutParams
            rdbtn.text = configurationMarital.value
            rdbtn.setOnClickListener {
                maritalStatusID = it.id
            }
            activitySetupProfileBinding.maritalStatusRadioGroup.addView(rdbtn)
        }
    }

    private fun dontHaveSSN() {
        activitySetupProfileBinding.dontHaveSsn.setOnCheckedChangeListener { _, isChecked ->
            run {
                if (isChecked) {
                    isSSN = false
                    activitySetupProfileBinding.ITINLayout.isVisible = true
                    activitySetupProfileBinding.SSNLayout.isVisible = false
                } else {
                    isSSN = true
                    activitySetupProfileBinding.ITINLayout.isVisible = false
                    activitySetupProfileBinding.SSNLayout.isVisible = true
                }
            }
        }
    }

    private fun deleteMoreLayout() {
        activitySetupProfileBinding.delete.setOnClickListener {
            when (countNames) {
                3 -> {
                    activitySetupProfileBinding.addMoreLayout3.isVisible = false
                    clearNames(3)
                    countNames--
                }
                2 -> {
                    activitySetupProfileBinding.addMoreLayout2.isVisible = false
                    clearNames(2)
                    countNames--
                }
                1 -> {
                    showToast(resources.getString(R.string.minimum_one_entry))
                }
            }
        }
    }

    private fun clearNames(count: Int) {
        when (count) {
            3 -> {
                isAddMoreThird = false
                activitySetupProfileBinding.prefixNameSpinner3.setText(R.string.none)
                activitySetupProfileBinding.firstName3.setText("")
                activitySetupProfileBinding.middleName3.setText("")
                activitySetupProfileBinding.lastName3.setText("")
            }
            2 -> {
                isAddMoreSecond = false
                activitySetupProfileBinding.prefixNameSpinner2.setText(R.string.none)
                activitySetupProfileBinding.firstName2.setText("")
                activitySetupProfileBinding.middleName2.setText("")
                activitySetupProfileBinding.lastName2.setText("")
            }
            1 -> {
                isAddMoreFirst = false
                activitySetupProfileBinding.prefixNameSpinner1.setText(R.string.none)
                activitySetupProfileBinding.firstName1.setText("")
                activitySetupProfileBinding.middleName1.setText("")
                activitySetupProfileBinding.lastName1.setText("")
            }
        }
    }

    private fun addMoreLayout() {
        activitySetupProfileBinding.AddMore.setOnClickListener {
            when (countNames) {
                1 -> {
                    isAddMoreSecond = true
                    activitySetupProfileBinding.addMoreLayout2.isVisible = true
                    countNames++
                }
                2 -> {
                    isAddMoreThird = true
                    activitySetupProfileBinding.addMoreLayout3.isVisible = true
                    countNames++
                }
                3 -> {
                    showToast(resources.getString(R.string.you_can_insert_only_3_properties))
                }
            }
        }
    }

    private fun addAddressDays() {
        activitySetupProfileBinding.addressRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.yes_add) {
                //your code logic
                isAddress180 = true
            } else
                if (checkedId == R.id.no_add) {
                    //your code logic
                    isAddress180 = false
                }
        }
    }

    private fun addMoreNames() {
        activitySetupProfileBinding.pastEightYear.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.yes) {
                isPast8Years = true
                activitySetupProfileBinding.addMoreMainLayout.isVisible = true
                isAddMoreFirst = true
                if (countNames <= 0) {
                    countNames = 1
                }
            } else if (checkedId == R.id.no) {
                isPast8Years = false
                isAddMoreFirst = false
                isAddMoreSecond = false
                isAddMoreThird = false
                activitySetupProfileBinding.addMoreMainLayout.isVisible = false
            }
        }
    }

    private fun suffixMenu() {
        activitySetupProfileBinding.prefixNameSpinner.setOnClickListener {
            val popupMenu =
                PopupMenu(requireActivity(), activitySetupProfileBinding.prefixNameSpinner)
            for (item in configurationSuffixList) {
                popupMenu.menu.add(Menu.NONE, item.id, item.id, item.value)
            }
            popupMenu.setOnMenuItemClickListener { item ->
                mainSuffixID = item.itemId
                activitySetupProfileBinding.prefixNameSpinner.text = item.title
                true
            }
            popupMenu.show()
        }
        activitySetupProfileBinding.prefixNameSpinner1.setOnClickListener {
            val popupMenu =
                PopupMenu(requireActivity(), activitySetupProfileBinding.prefixNameSpinner1)
            for (item in configurationSuffixList) {
                popupMenu.menu.add(Menu.NONE, item.id, item.id, item.value)
            }
            popupMenu.setOnMenuItemClickListener { item ->
                mainSuffix1ID = item.itemId
                activitySetupProfileBinding.prefixNameSpinner1.text = item.title
                true
            }
            popupMenu.show()
        }
        activitySetupProfileBinding.prefixNameSpinner2.setOnClickListener {
            val popupMenu =
                PopupMenu(requireActivity(), activitySetupProfileBinding.prefixNameSpinner2)
            for (item in configurationSuffixList) {
                popupMenu.menu.add(Menu.NONE, item.id, item.id, item.value)
            }
            popupMenu.setOnMenuItemClickListener { item ->
                mainSuffix2ID = item.itemId
                activitySetupProfileBinding.prefixNameSpinner2.text = item.title
                true
            }
            popupMenu.show()
        }
        activitySetupProfileBinding.prefixNameSpinner3.setOnClickListener {
            val popupMenu =
                PopupMenu(requireActivity(), activitySetupProfileBinding.prefixNameSpinner3)
            for (item in configurationSuffixList) {
                popupMenu.menu.add(Menu.NONE, item.id, item.id, item.value)
            }
            popupMenu.setOnMenuItemClickListener { item ->
                mainSuffix3ID = item.itemId
                activitySetupProfileBinding.prefixNameSpinner3.text = item.title
                true
            }
            popupMenu.show()
        }
    }

    private fun setLocalConfiguration() {
        val configuration =
            SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)
        configuration?.let {
            configuration.suffix?.let {
                configurationSuffixList = configuration.suffix!!
                suffixMenu()
            }
            configuration.states?.let {
                configurationStateList = configuration.states!!
            }
            configuration.maritalStatus?.let {
                configurationMaritalStatusList = configuration.maritalStatus!!
                addMaritalStatus()
            }
        }
    }

    private fun showSelectStateDialog() {
        val dialog = Dialog(requireActivity())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.state_list_dialog)
        val stateListView = dialog.findViewById(R.id.state_list_view) as ListView
        val myListAdapter = MyStateListAdapter(requireActivity(), configurationStateList)
        stateListView.adapter = myListAdapter

        stateListView.setOnItemClickListener { adapterView, _, position, _ ->
            val itemAtPos: ConfigurationState =
                adapterView.getItemAtPosition(position) as ConfigurationState
            activitySetupProfileBinding.selectState.setText(itemAtPos.stateName)
            state = itemAtPos.stateCode
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun submitDetailsWS() {

        hideKeyboard()
        showLoading()

        val updateProfileInfo = UpdateProfileInfo()
        if (basicinfo_parta_id != "") {
            updateProfileInfo.basicinfoPartaId = basicinfo_parta_id.toInt()
        }
        updateProfileInfo.suffix = mainSuffixID.toString()
        updateProfileInfo.name = mainFirstName
        updateProfileInfo.middleName = mainMiddleName
        updateProfileInfo.lastName = mainLastName
        updateProfileInfo.hasSecurityNumber = if (isSSN) "1" else "0"
        updateProfileInfo.securityNumber = ssnNumber
        updateProfileInfo.itin = itinNumber
        updateProfileInfo.dateOfBirth = dateOfBirth
        updateProfileInfo.licenseNumber = driverLicense
        updateProfileInfo.state = state
        updateProfileInfo.address = address
        updateProfileInfo.city = city
        updateProfileInfo.country = country
        updateProfileInfo.zip = zipcode
        updateProfileInfo.livedAddressFrom180 = if (isAddress180) "1" else "0"
        updateProfileInfo.maritalStatus = maritalStatusID.toString()
        updateProfileInfo.pastEight = if (isPast8Years) "1" else "0"
        updateProfileInfo.anyOtherName = if (isPast8Years) "1" else "0"

        val updateProfileAnyOtherName = UpdateProfileAnyOtherName()
        if (basicinfo_anyothername_id != "") {
            updateProfileAnyOtherName.basicinfoAnyothernameId = basicinfo_anyothername_id.toInt()
        }

        updateProfileAnyOtherName.home = telephoneHome
        updateProfileAnyOtherName.cell = telephoneCell
        updateProfileAnyOtherName.email = emailPerson
        updateProfileAnyOtherName.dateOfBirth = dateOfBirth

        if (isPast8Years) {
            if (isAddMoreFirst) {
                updateProfileAnyOtherName.suffix.add(mainSuffix1ID.toString())
                updateProfileAnyOtherName.name.add(addMore1FirstName.toString())
                updateProfileAnyOtherName.middleName.add(addMore1MiddleName.toString())
                updateProfileAnyOtherName.lastName.add(addMore1LastName.toString())
            }
            if (isAddMoreSecond) {
                updateProfileAnyOtherName.suffix.add(mainSuffix2ID.toString())
                updateProfileAnyOtherName.name.add(addMore2FirstName.toString())
                updateProfileAnyOtherName.middleName.add(addMore2MiddleName.toString())
                updateProfileAnyOtherName.lastName.add(addMore2LastName.toString())
            }
            if (isAddMoreThird) {
                updateProfileAnyOtherName.suffix.add(mainSuffix3ID.toString())
                updateProfileAnyOtherName.name.add(addMore3FirstName.toString())
                updateProfileAnyOtherName.middleName.add(addMore3MiddleName.toString())
                updateProfileAnyOtherName.lastName.add(addMore3LastName.toString())
            }
        }

        val updateProfileRequest = UpdateProfileRequest()
        updateProfileRequest.basicInfoPartA = updateProfileInfo
        updateProfileRequest.basicInfoAnyOtherName = updateProfileAnyOtherName

        AndroidNetworking.post(UPDATE_PROFILE)
            .addApplicationJsonBody(updateProfileRequest)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("UPDATE_PROFILE")
            .setPriority(Priority.HIGH)
            .build()
            .getAsObject(
                UpdateProfileResponse::class.java,
                object : ParsedRequestListener<UpdateProfileResponse?> {
                    override fun onResponse(response: UpdateProfileResponse?) {
                        hideLoading()
                        responseUpdateProfile(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun responseUpdateProfile(response: UpdateProfileResponse?) {
        response?.let {
            if (response.status!!) {
                response.message?.let { it1 -> showToast(it1) }
                scrollToView(
                    activitySetupProfileBinding.mainScrollview,
                    activitySetupProfileBinding.mainLinear
                )
            } else {
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

    private fun getProfileDetailsWS() {
        AndroidNetworking.get(GET_PROFILE)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("GET_PROFILE")
            .setPriority(Priority.HIGH)
            .build()
            .getAsObject(
                GetProfileMainResponse::class.java,
                object : ParsedRequestListener<GetProfileMainResponse?> {
                    override fun onResponse(response: GetProfileMainResponse?) {
                        hideLoading()
                        successGetProfileAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successGetProfileAPI(response: GetProfileMainResponse?) {
        response?.let {
            if (response.status!!) {

                scrollToView(
                    activitySetupProfileBinding.mainScrollview,
                    activitySetupProfileBinding.mainLinear
                )
                response.data?.let {
                    response.data!!.basicInfoPartA?.let {
                        val basicInfoPartA: GetProfileBasicInfo = response.data!!.basicInfoPartA!!

                        basicInfoPartA.id?.let {
                            basicinfo_parta_id = basicInfoPartA.id.toString()
                        }

                        configurationSuffixList.let {
                            for (item in it) {
                                if (item.id == basicInfoPartA.suffix?.toInt() ?: 0) {
                                    mainSuffixID = item.id
                                    activitySetupProfileBinding.prefixNameSpinner.text = item.value
                                    break
                                }
                            }
                        }

                        basicInfoPartA.name?.let {
                            activitySetupProfileBinding.firstName.setText(
                                basicInfoPartA.name
                            )
                        }
                        basicInfoPartA.middleName?.let {
                            activitySetupProfileBinding.middleName.setText(
                                basicInfoPartA.middleName
                            )
                        }
                        basicInfoPartA.lastName?.let {
                            activitySetupProfileBinding.lastName.setText(
                                basicInfoPartA.lastName
                            )
                        }

                        if (basicInfoPartA.hasSecurityNumber.equals("1")) {
                            isSSN = true
                            activitySetupProfileBinding.ITINLayout.isVisible = false
                            activitySetupProfileBinding.SSNLayout.isVisible = true
                            activitySetupProfileBinding.dontHaveSsn.isChecked = false
                            activitySetupProfileBinding.socialSecurityNumber.setText(basicInfoPartA.securityNumber)
                        } else {
                            isSSN = false
                            activitySetupProfileBinding.ITINLayout.isVisible = true
                            activitySetupProfileBinding.SSNLayout.isVisible = false
                            activitySetupProfileBinding.dontHaveSsn.isChecked = true
                            activitySetupProfileBinding.itinNo.setText(basicInfoPartA.itin)
                        }

                        basicInfoPartA.address?.let {
                            activitySetupProfileBinding.address.setText(
                                basicInfoPartA.address
                            )
                        }
                        basicInfoPartA.city?.let {
                            activitySetupProfileBinding.city.setText(
                                basicInfoPartA.city
                            )
                        }
                        basicInfoPartA.country?.let {
                            activitySetupProfileBinding.country.setText(
                                basicInfoPartA.country
                            )
                        }

                        configurationStateList.let {
                            for (item in it) {
                                if (item.stateCode.equals(basicInfoPartA.state, true)) {
                                    state = item.stateCode
                                    activitySetupProfileBinding.selectState.setText(item.stateName)
                                    break
                                }
                            }
                        }

                        basicInfoPartA.zip?.let {
                            activitySetupProfileBinding.zip.setText(
                                basicInfoPartA.zip
                            )
                        }
                        basicInfoPartA.licenseNumber?.let {
                            activitySetupProfileBinding.driverLicense.setText(
                                basicInfoPartA.licenseNumber
                            )
                        }

                        if (basicInfoPartA.livedAddressFrom180.equals("1")) {
                            isAddress180 = true
                            activitySetupProfileBinding.addressRadioGroup.apply { check(getChildAt(1).id) }
                        } else {
                            isAddress180 = false
                            activitySetupProfileBinding.addressRadioGroup.apply { check(getChildAt(0).id) }
                        }
                        if (basicInfoPartA.anyOtherName.equals("1")) {
                            isPast8Years = true
                            activitySetupProfileBinding.pastEightYear.apply { check(getChildAt(1).id) }
                        } else {
                            isPast8Years = false
                            activitySetupProfileBinding.pastEightYear.apply { check(getChildAt(0).id) }
                        }

                        var maritalStatus = basicInfoPartA.maritalStatus?.toInt()
                        if (maritalStatus == 0) {
                            maritalStatus = 1
                        }
                        if (maritalStatus!! > 3) {
                            maritalStatus = 3
                        }
                        activitySetupProfileBinding.maritalStatusRadioGroup.apply {
                            check(
                                getChildAt(
                                    maritalStatus - 1
                                ).id
                            )
                            maritalStatusID = maritalStatus
                        }
                    }

                    response.data!!.basicInfoAnyOtherName?.let {
                        val basicProfileBasicInfoOtherName: GetProfileBasicInfoOtherName =
                            response.data!!.basicInfoAnyOtherName!!

                        basicProfileBasicInfoOtherName.id?.let {
                            basicinfo_anyothername_id = basicProfileBasicInfoOtherName.id.toString()
                        }

                        basicProfileBasicInfoOtherName.home?.let {
                            activitySetupProfileBinding.telephoneHome.setText(
                                basicProfileBasicInfoOtherName.home
                            )
                        }

                        basicProfileBasicInfoOtherName.cell?.let {
                            activitySetupProfileBinding.telephoneCell.setText(
                                basicProfileBasicInfoOtherName.cell
                            )
                        }

                        basicProfileBasicInfoOtherName.email?.let {
                            activitySetupProfileBinding.email.setText(basicProfileBasicInfoOtherName.email)
                        }

                        basicProfileBasicInfoOtherName.dateOfBirth?.let {
                            activitySetupProfileBinding.dob.setText(basicProfileBasicInfoOtherName.dateOfBirth)
                        }

                        if (isPast8Years) {
                            if (basicProfileBasicInfoOtherName.suffix != null && basicProfileBasicInfoOtherName.suffix?.size!! > 0) {
                                activitySetupProfileBinding.addMoreMainLayout.isVisible = true
                                basicProfileBasicInfoOtherName.suffix?.let {
                                    countNames = basicProfileBasicInfoOtherName.suffix?.size!!

                                    when (countNames) {
                                        1 -> {
                                            activitySetupProfileBinding.addMoreLayout1.isVisible =
                                                true
                                            addFirstData(basicProfileBasicInfoOtherName)
                                        }
                                        2 -> {
                                            addFirstData(basicProfileBasicInfoOtherName)
                                            addSecondData(basicProfileBasicInfoOtherName)
                                            activitySetupProfileBinding.addMoreLayout1.isVisible =
                                                true
                                            activitySetupProfileBinding.addMoreLayout2.isVisible =
                                                true
                                        }
                                        3 -> {
                                            addFirstData(basicProfileBasicInfoOtherName)
                                            addSecondData(basicProfileBasicInfoOtherName)
                                            addThirdData(basicProfileBasicInfoOtherName)
                                            activitySetupProfileBinding.addMoreLayout1.isVisible =
                                                true
                                            activitySetupProfileBinding.addMoreLayout2.isVisible =
                                                true
                                            activitySetupProfileBinding.addMoreLayout3.isVisible =
                                                true
                                        }
                                    }
                                }
                            } else {
                                activitySetupProfileBinding.addMoreMainLayout.isVisible = false
                            }
                        } else {
                            activitySetupProfileBinding.addMoreMainLayout.isVisible = false
                        }
                    }
                }
            } else {
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

    private fun addFirstData(basicProfileBasicInfoOtherName: GetProfileBasicInfoOtherName) {
        for (item in configurationSuffixList) {
            if (item.id == basicProfileBasicInfoOtherName.suffix?.get(0)
                    ?.toInt() ?: 0
            ) {
                mainSuffix1ID = item.id
                activitySetupProfileBinding.prefixNameSpinner1.text =
                    item.value
                break
            }
        }

        activitySetupProfileBinding.firstName1.setText(
            basicProfileBasicInfoOtherName.name?.get(0) ?: ""
        )
        activitySetupProfileBinding.middleName1.setText(
            basicProfileBasicInfoOtherName.middleName?.get(0) ?: ""
        )
        activitySetupProfileBinding.lastName1.setText(
            basicProfileBasicInfoOtherName.lastName?.get(0) ?: ""
        )
    }

    private fun addSecondData(basicProfileBasicInfoOtherName: GetProfileBasicInfoOtherName) {
        for (item in configurationSuffixList) {
            if (item.id == basicProfileBasicInfoOtherName.suffix?.get(1)
                    ?.toInt() ?: 1
            ) {
                mainSuffix2ID = item.id
                activitySetupProfileBinding.prefixNameSpinner2.text =
                    item.value
                break
            }
        }

        activitySetupProfileBinding.firstName2.setText(
            basicProfileBasicInfoOtherName.name?.get(1) ?: ""
        )
        activitySetupProfileBinding.middleName2.setText(
            basicProfileBasicInfoOtherName.middleName?.get(1) ?: ""
        )
        activitySetupProfileBinding.lastName2.setText(
            basicProfileBasicInfoOtherName.lastName?.get(1) ?: ""
        )
    }

    private fun addThirdData(basicProfileBasicInfoOtherName: GetProfileBasicInfoOtherName) {
        for (item in configurationSuffixList) {
            if (item.id == basicProfileBasicInfoOtherName.suffix?.get(2)
                    ?.toInt() ?: 1
            ) {
                mainSuffix3ID = item.id
                activitySetupProfileBinding.prefixNameSpinner3.text =
                    item.value
                break
            }
        }

        activitySetupProfileBinding.firstName3.setText(
            basicProfileBasicInfoOtherName.name?.get(2) ?: ""
        )
        activitySetupProfileBinding.middleName3.setText(
            basicProfileBasicInfoOtherName.middleName?.get(2) ?: ""
        )
        activitySetupProfileBinding.lastName3.setText(
            basicProfileBasicInfoOtherName.lastName?.get(2) ?: ""
        )
    }

    private fun getProfileSetupWS() {
        showLoading()
        AndroidNetworking.get(CONFIGURATION)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("CONFIGURATION")
            .setPriority(Priority.MEDIUM)
            .build()
            .getAsObject(
                ConfigurationMainResponse::class.java,
                object : ParsedRequestListener<ConfigurationMainResponse?> {
                    override fun onResponse(response: ConfigurationMainResponse?) {
                        successConfigurationAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                        setLocalConfiguration()
                    }
                })
    }

    private fun successConfigurationAPI(response: ConfigurationMainResponse?) {
        response?.let {
            if (response.status!!) {
                response.suffix?.let {
                    configurationSuffixList = response.suffix!!
                    suffixMenu()
                }
                response.states?.let {
                    configurationStateList = response.states!!
                }
                response.maritalStatus?.let {
                    configurationMaritalStatusList = response.maritalStatus!!
                    addMaritalStatus()
                }

                SharedData.saveObject(Configuration_Object, response)

                if (isNetworkConnected(requireActivity())) {
                    getProfileDetailsWS()
                } else {
                    showToast(resources.getString(R.string.internet_not_available))
                }
            } else {
                hideLoading()
                setLocalConfiguration()
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }
}
