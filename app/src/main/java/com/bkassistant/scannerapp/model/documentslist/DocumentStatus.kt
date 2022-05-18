package com.bkassistant.scannerapp.model.documentslist

import androidx.annotation.StringRes
import com.bkassistant.scannerapp.R

enum class DocumentStatus(value: String, @StringRes textResId: Int) {
    NOT_UPLOADED("", R.string.status_not_uploaded),
    UPLOADED("0", R.string.status_uploaded),
    ACCEPTED("1", R.string.status_accepted),
    DECLINED("2", R.string.status_declined)
}