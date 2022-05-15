package com.bkassistant.scannerapp.callback


import com.bkassistant.scannerapp.model.getdocuments.GetDocument

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
interface FetchDocumentsItemListener {
    fun onItemSelected(getDocument: GetDocument)
}
