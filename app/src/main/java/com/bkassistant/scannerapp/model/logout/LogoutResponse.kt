package com.bkassistant.scannerapp.model.logout

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
data class LogoutResponse(
    @SerializedName("message")
    @Expose
    var message: String = "",

    @SerializedName("status")
    @Expose
    var status: Boolean = false,

    )