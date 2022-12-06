package com.bkassistant.scannerapp.model.documentslist

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class AutoLoanCompanyListData : Serializable {

    @SerializedName("id")
    @Expose
    var id: Int? = null

    @SerializedName("alcomp_name")
    @Expose
    var alcomp_name: String? = ""

    @SerializedName("alcomp_address")
    @Expose
    var alcomp_address: String? = ""

    @SerializedName("alcomp_city")
    @Expose
    var alcomp_city: String? = ""

    @SerializedName("alcomp_state")
    @Expose
    var alcomp_state: String? = ""

    @SerializedName("alcomp_zip")
    @Expose
    var alcomp_zip: String? = ""

    @SerializedName("ocr_sample_image")
    @Expose
    var ocr_sample_image: String? = ""



}