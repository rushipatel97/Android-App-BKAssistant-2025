package com.bkassistant.scannerapp.pdf

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import kotlinx.android.parcel.RawValue
import java.io.InputStream

@Parcelize
data class ParcelData(
    val name: String,
    val stream: String
):Parcelable