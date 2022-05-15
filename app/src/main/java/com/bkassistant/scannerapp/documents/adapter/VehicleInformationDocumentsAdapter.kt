package com.bkassistant.scannerapp.documents.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.callback.FetchDocumentsItemListener
import com.bkassistant.scannerapp.databinding.ItemVehicleInformationBinding
import com.bkassistant.scannerapp.model.getdocuments.GetDocument


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class VehicleInformationDocumentsAdapter(
    private val getDocumentLists: List<GetDocument>,
    private val fetchDocumentsItemListener: FetchDocumentsItemListener,
    private val context: Context
) :
    RecyclerView.Adapter<VehicleInformationListViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VehicleInformationListViewHolder {
        val itemBinding =
            ItemVehicleInformationBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        return VehicleInformationListViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: VehicleInformationListViewHolder, position: Int) {
        holder.bind(getDocumentLists[position], fetchDocumentsItemListener, context)
    }

    override fun getItemCount(): Int {
        return getDocumentLists.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }
}