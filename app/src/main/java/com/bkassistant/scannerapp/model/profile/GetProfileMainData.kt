package com.bkassistant.scannerapp.model.profile

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetProfileMainData {
    @SerializedName("BasicInfoPartA")
    @Expose
    var basicInfoPartA: GetProfileBasicInfo? = null

    @SerializedName("BasicInfo_AnyOtherName")
    @Expose
    var basicInfoAnyOtherName: GetProfileBasicInfoOtherName? = null
}