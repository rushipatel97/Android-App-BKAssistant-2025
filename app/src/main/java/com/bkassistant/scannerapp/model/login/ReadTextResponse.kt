package com.bkassistant.scannerapp.model.login

import com.bkassistant.scannerapp.ReadResponseData
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


data class ReadTextResponse(

    @SerializedName("data")
    @Expose
    var data: ReadResponseData? = null,

    @SerializedName("test")
    @Expose
    var test: String = "",

    @SerializedName("test1")
    @Expose
    var test1: String = ""
)
