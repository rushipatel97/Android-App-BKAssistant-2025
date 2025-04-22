package com.bkassistant.scannerapp.model.configuration
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
data class ScannerGuideImage(
        @SerializedName("type")
        @Expose
        val type: String,

        @SerializedName("image")
        @Expose
        val image: String? = null,

        @SerializedName("url")
        @Expose
        val url: String? = null,

        @SerializedName("text_obj")
        @Expose
        val textObj: TextObj? = null
    )

data class TextObj(
    @SerializedName("pre_filing_credit_counseling_website")
    @Expose
    val preFilingCreditCounselingWebsite: String? = null,

    @SerializedName("atty_code_for_credit_counseling_website")
    @Expose
    val attyCodeForCreditCounselingWebsite: String? = null
)