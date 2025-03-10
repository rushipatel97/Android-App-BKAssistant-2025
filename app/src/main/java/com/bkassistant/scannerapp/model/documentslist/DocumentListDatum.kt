package com.bkassistant.scannerapp.model.documentslist

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class DocumentListDatum : Serializable {

    @SerializedName("tutorial_video")
    @Expose
    val tutorialVideo: TutorialVideoModel? = null

    @SerializedName("type")
    @Expose
    var type: String? = null

    @SerializedName("title")
    @Expose
    var title: String? = null

    @SerializedName("payroll_login_link")
    @Expose
    var payroll_login_link: String = ""

    @SerializedName("is_uploaded")
    @Expose
    var isUploaded: Boolean? = null

    @SerializedName("category")
    @Expose
    var category: Int? = null

    @SerializedName("document_enable_reupload")
    @Expose
    var documentEnableReupload: String? = ""

    @SerializedName("document_status")
    @Expose
    var documentStatus: String? = ""

    @SerializedName("document_decline_reason")
    @Expose
    var documentDeclineReason: String? = ""

    @SerializedName("sample_img")
    @Expose
    var sampleImg: String? = null

    @SerializedName("ocr_needed")
    @Expose
    var ocrNeeded: Boolean? = null

    @SerializedName("is_attorney_doc")
    @Expose
    var is_attorney_doc: Int = 0

}