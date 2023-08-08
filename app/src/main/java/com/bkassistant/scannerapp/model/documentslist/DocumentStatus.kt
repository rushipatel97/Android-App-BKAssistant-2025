package com.bkassistant.scannerapp.model.documentslist

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.bkassistant.scannerapp.R

enum class DocumentStatus(
    val value: String,
    @StringRes val textResId: Int,
    @ColorRes val colorResId: Int
) {
    NOT_UPLOADED("", R.string.status_not_uploaded, R.color.gray),
    UPLOADED("0", R.string.status_uploaded, R.color.yellow),
    ACCEPTED("1", R.string.status_accepted, R.color.green),
    DECLINED("2", R.string.status_declined, R.color.red),
    NOT_OWNED("3", R.string.not_owned, R.color.green);

    companion object {
        fun valueOf(value: String?): DocumentStatus {
            return values().find { it.value == value } ?: NOT_UPLOADED
        }
    }
}