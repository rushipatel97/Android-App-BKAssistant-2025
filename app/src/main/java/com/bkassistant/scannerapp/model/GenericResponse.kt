package com.bkassistant.scannerapp.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class GenericResponse {
    @SerializedName("phone_no_call")
    @Expose
    var phone_no_call: String = ""

    @SerializedName("phone_no_text")
    @Expose
    var phone_no_text: String = ""

    @SerializedName("email")
    @Expose
    var email: String = ""

    @SerializedName("appointment_link")
    @Expose
    var appointment_link: String = ""
}