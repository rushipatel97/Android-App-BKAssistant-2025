package com.bkassistant.scannerapp.model.documentslist


import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
@Parcelize
data class DocumentsListItem(
    val documentName: String = "",
    val isActivated: Boolean = false,
    val documentType: String = ""
) : Parcelable
