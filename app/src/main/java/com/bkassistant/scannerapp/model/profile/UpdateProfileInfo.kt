package com.bkassistant.scannerapp.model.profile

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class UpdateProfileInfo {
    @SerializedName("basicinfo_parta_id")
    @Expose
    var basicinfoPartaId: Int? = null

    @SerializedName("suffix")
    @Expose
    var suffix: String? = null

    @SerializedName("name")
    @Expose
    var name: String? = null

    @SerializedName("middle_name")
    @Expose
    var middleName: String? = null

    @SerializedName("last_name")
    @Expose
    var lastName: String? = null

    @SerializedName("has_security_number")
    @Expose
    var hasSecurityNumber: String? = null

    @SerializedName("security_number")
    @Expose
    var securityNumber: String? = null

    @SerializedName("license_number")
    @Expose
    var licenseNumber: String? = null

    @SerializedName("license_expiry_date")
    @Expose
    var licenseExpiryDate: String? = null

    @SerializedName("state")
    @Expose
    var state: String? = null

    @SerializedName("past_eight")
    @Expose
    var pastEight: String? = null

    @SerializedName("any_other_name")
    @Expose
    var anyOtherName: String? = null

    @SerializedName("date_of_birth")
    @Expose
    var dateOfBirth: String? = null

    @SerializedName("itin")
    @Expose
    var itin: String? = null

    @SerializedName("Address")
    @Expose
    var address: String? = null

    @SerializedName("City")
    @Expose
    var city: String? = null

    @SerializedName("country")
    @Expose
    var country: String? = null

    @SerializedName("zip")
    @Expose
    var zip: String? = null

    @SerializedName("lived_address_from_180")
    @Expose
    var livedAddressFrom180: String? = null

    @SerializedName("marital_status")
    @Expose
    var maritalStatus: String? = null
}