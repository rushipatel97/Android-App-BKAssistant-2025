package com.bkassistant.scannerapp.documents.adapter

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.callback.FetchDocumentsItemListener
import com.bkassistant.scannerapp.databinding.ItemVehicleInformationBinding
import com.bkassistant.scannerapp.model.getdocuments.GetDocument

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class VehicleInformationListViewHolder(private val itemBinding: ItemVehicleInformationBinding) :
    RecyclerView.ViewHolder(itemBinding.root) {

    fun bind(
        getDocument: GetDocument,
        fetchDocumentsItemListener: FetchDocumentsItemListener,
        context: Context
    ) {

        itemBinding.documentName.text = "VIN Number\n\n${getDocument.vinNumber}"

        itemBinding.itemClick.setOnClickListener {
            fetchDocumentsItemListener.onItemSelected(
                getDocument
            )
        }
    }
}

