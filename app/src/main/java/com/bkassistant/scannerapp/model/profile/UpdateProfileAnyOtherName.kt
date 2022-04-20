package com.bkassistant.scannerapp.model.profile

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class UpdateProfileAnyOtherName {
    @SerializedName("basicinfo_anyothername_id")
    @Expose
    var basicinfoAnyothernameId: Int? = null

    @SerializedName("suffix")
    @Expose
    var suffix: ArrayList<String> = arrayListOf()

    @SerializedName("name")
    @Expose
    var name: ArrayList<String> = arrayListOf()

    @SerializedName("middle_name")
    @Expose
    var middleName: ArrayList<String> = arrayListOf()

    @SerializedName("last_name")
    @Expose
    var lastName: ArrayList<String> = arrayListOf()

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