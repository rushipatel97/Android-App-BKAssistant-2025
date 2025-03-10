package com.bkassistant.scannerapp.model

import com.google.gson.annotations.SerializedName

class QuestionnaireModel {
    @SerializedName("title")
    var title: String? = ""

    @SerializedName("progress")
    var progress: Int? = 0

    @SerializedName("imagePath")
    var imagePath: Int? = 0

    constructor(title: String?, progress: Int?, imagePath: Int?) {
        this.title = title
        this.progress = progress
        this.imagePath = imagePath
    }
}