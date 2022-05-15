package com.bkassistant.scannerapp.model.profile

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class UpdateProfileRequest {
    @SerializedName("BasicInfoPartA")
    @Expose
    var basicInfoPartA: UpdateProfileInfo? = null

    @SerializedName("BasicInfo_AnyOtherName")
    @Expose
    var basicInfoAnyOtherName: UpdateProfileAnyOtherName? = null
}