package com.bkassistant.scannerapp.model.configuration

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class ConfigurationMainResponse {
    @SerializedName("states")
    @Expose
    var states: List<ConfigurationState>? = null

    @SerializedName("suffix")
    @Expose
    var suffix: List<ConfigurationSuffix>? = null

    @SerializedName("marital_status")
    @Expose
    var maritalStatus: List<ConfigurationMaritalStatus>? = null

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("video_id")
    @Expose
    var videoId: String? = null

    @SerializedName("status")
    @Expose
    var status: Boolean? = null

    @SerializedName("attorney_logo")
    @Expose
    var attorneyLogo: String? = null
}