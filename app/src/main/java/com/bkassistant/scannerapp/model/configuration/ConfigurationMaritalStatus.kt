package com.bkassistant.scannerapp.model.configuration

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class ConfigurationMaritalStatus {
    @SerializedName("id")
    @Expose
    var id: Int? = null

    @SerializedName("value")
    @Expose
    var value: String? = null
}