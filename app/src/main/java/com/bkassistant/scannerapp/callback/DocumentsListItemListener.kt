package com.bkassistant.scannerapp.callback

import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
interface DocumentsListItemListener {
    fun onItemSelected(documentsListItem: DocumentListDatum)
}
