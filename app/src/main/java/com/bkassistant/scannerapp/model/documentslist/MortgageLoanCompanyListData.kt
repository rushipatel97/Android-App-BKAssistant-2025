package com.bkassistant.scannerapp.model.documentslist

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class MortgageLoanCompanyListData : Serializable {

    @SerializedName("id")
    @Expose
    var id: Int? = null

    @SerializedName("mortgage_name")
    @Expose
    var mortgage_name: String? = ""

    @SerializedName("mortgage_address")
    @Expose
    var mortgage_address: String? = ""

    @SerializedName("mortgage_city")
    @Expose
    var mortgage_city: String? = ""

    @SerializedName("mortgage_state")
    @Expose
    var mortgage_state: String? = ""

    @SerializedName("mortgage_zip")
    @Expose
    var mortgage_zip: String? = ""

    @SerializedName("ocr_sample_image")
    @Expose
    var ocr_sample_image: String? = ""

}