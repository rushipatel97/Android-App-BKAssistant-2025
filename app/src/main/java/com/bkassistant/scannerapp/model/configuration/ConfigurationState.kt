package com.bkassistant.scannerapp.model.configuration

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class ConfigurationState {
    @SerializedName("state_code")
    @Expose
    var stateCode: String? = null

    @SerializedName("state_name")
    @Expose
    var stateName: String? = null
}