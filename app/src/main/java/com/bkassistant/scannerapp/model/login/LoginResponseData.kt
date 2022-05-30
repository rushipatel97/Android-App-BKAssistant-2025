package com.bkassistant.scannerapp.model.login

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
data class LoginResponseData(
    @SerializedName("name")
    @Expose
    var name: String = "",

    @SerializedName("attorney_username")
    @Expose
    var attorney_name: String = "",

    @SerializedName("email")
    @Expose
    var email: String = "",

    @SerializedName("created_at")
    @Expose
    var createdAt: String = "",

    @SerializedName("updated_at")
    @Expose
    var updatedAt: String = "",

    @SerializedName("token")
    @Expose
    var token: String = "",

    @SerializedName("socket_token")
    @Expose
    var socket_token: String = "",

    @SerializedName("link")
    @Expose
    var link: String = ""
)
