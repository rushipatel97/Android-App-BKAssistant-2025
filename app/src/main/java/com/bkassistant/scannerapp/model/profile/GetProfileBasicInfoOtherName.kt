package com.bkassistant.scannerapp.model.profile

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetProfileBasicInfoOtherName {
    @SerializedName("id")
    @Expose
    var id: Int? = null

    @SerializedName("client_id")
    @Expose
    var clientId: String? = null

    @SerializedName("suffix")
    @Expose
    var suffix: List<String>? = null

    @SerializedName("name")
    @Expose
    var name: List<String>? = null

    @SerializedName("middle_name")
    @Expose
    var middleName: List<String>? = null

    @SerializedName("last_name")
    @Expose
    var lastName: List<String>? = null

    @SerializedName("generation")
    @Expose
    var generation: String? = null

    @SerializedName("home")
    @Expose
    var home: String? = null

    @SerializedName("work")
    @Expose
    var work: String? = null

    @SerializedName("cell")
    @Expose
    var cell: String? = null

    @SerializedName("email")
    @Expose
    var email: String? = null

    @SerializedName("date_of_birth")
    @Expose
    var dateOfBirth: String? = null
}