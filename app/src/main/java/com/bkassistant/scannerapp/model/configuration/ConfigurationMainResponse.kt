package com.bkassistant.scannerapp.model.configuration

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class ConfigurationMainResponse {
    @SerializedName("scanner_guide_images")
    @Expose
    var scanner_guide_images: List<ScannerGuideImage>? = null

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

    @SerializedName("Vehical_info_video_id")
    @Expose
    var Vehical_info_video_id: String? = null

    @SerializedName("Derivers_Iic_video_id")
    @Expose
    var Derivers_Iic_video_id: String? = null

    @SerializedName("app_tutorial_video_id")
    @Expose
    var app_tutorial_video_id: String? = null

    @SerializedName("video_id_sp")
    @Expose
    var video_id_sp: String? = null

    @SerializedName("Vehical_info_video_id_sp")
    @Expose
    var Vehical_info_video_id_sp: String? = null

    @SerializedName("Derivers_Iic_video_id_sp")
    @Expose
    var Derivers_Iic_video_id_sp: String? = null

    @SerializedName("app_tutorial_video_id_sp")
    @Expose
    var app_tutorial_video_id_sp: String? = null

    @SerializedName("status")
    @Expose
    var status: Boolean? = null

    @SerializedName("attorney_logo")
    @Expose
    var attorneyLogo: String? = null

    @SerializedName("client_id")
    @Expose
    var client_id: Int = 0

    @SerializedName("forogot_password_page")
    @Expose
    var forogot_password_page: String = ""

    @SerializedName("drop_box_link")
    @Expose
    var drop_box_link: String = ""

    @SerializedName("manual_doc_upload_link")
    @Expose
    var manual_doc_upload_link: String = ""

    @SerializedName("android_tutorial_video")
    @Expose
    var android_tutorial_video: String = ""

    @SerializedName("android_share_video")
    @Expose
    var android_share_video: String = ""

    @SerializedName("ios_tutorial_video")
    @Expose
    var ios_tutorial_video: String = ""

    @SerializedName("attorney_welcome_mobile_video_url")
    @Expose
    var attorney_welcome_mobile_video_url: String = ""
}