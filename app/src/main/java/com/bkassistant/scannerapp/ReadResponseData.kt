package com.bkassistant.scannerapp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName



data class ReadResponseData(
    @SerializedName("test")
    @Expose
    var test: String = "",

    @SerializedName("test1")
    @Expose
    var test1: String = "",

    )