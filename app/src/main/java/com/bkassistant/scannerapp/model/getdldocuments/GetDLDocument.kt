package com.bkassistant.scannerapp.model.getdldocuments

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetDLDocument {

    @SerializedName("id")
    @Expose
    var id: Int? = null

    @SerializedName("front_image")
    @Expose
    var frontImage: String? = null

    @SerializedName("first_name")
    @Expose
    var firstName: String? = null

    @SerializedName("middle_name")
    @Expose
    var middleName: String? = null

    @SerializedName("last_name")
    @Expose
    var lastName: String? = null

    @SerializedName("date_of_birth")
    @Expose
    var dateOfBirth: String? = null

    @SerializedName("license_expiry_date")
    @Expose
    var licenseExpiryDate: String? = null

    @SerializedName("city")
    @Expose
    var city: String? = null

    @SerializedName("state")
    @Expose
    var state: String? = null

    @SerializedName("zip")
    @Expose
    var zip: String? = null

    @SerializedName("address")
    @Expose
    var address: String? = null

    @SerializedName("license_number")
    @Expose
    var licenseNumber: String? = null
}