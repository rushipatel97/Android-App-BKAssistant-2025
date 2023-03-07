package com.bkassistant.scannerapp.model

import android.graphics.Rect

class OCRRectValueResponse {
    var boundingRect: Rect = Rect()
    var text: String = ""

    constructor(boundingRect: Rect, text: String) {
        this.boundingRect = boundingRect
        this.text = text
    }
}