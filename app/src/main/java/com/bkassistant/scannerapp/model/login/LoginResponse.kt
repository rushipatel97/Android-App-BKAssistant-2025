package com.bkassistant.scannerapp.model.login

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
data class LoginResponse(

    @SerializedName("data")
    @Expose
    var data: LoginResponseData? = null,

    @SerializedName("message")
    @Expose
    var message: String = "",

    @SerializedName("status")
    @Expose
    var status: Boolean = false, )
