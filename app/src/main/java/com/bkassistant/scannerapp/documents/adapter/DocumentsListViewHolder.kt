package com.bkassistant.scannerapp.documents.adapter

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.ItemDocumentsListBinding
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class DocumentsListViewHolder(private val itemBinding: ItemDocumentsListBinding) :
    RecyclerView.ViewHolder(itemBinding.root) {

    fun bind(
        documentsListItem: DocumentListDatum,
        documentsListItemListener: DocumentsListItemListener,
        context: Context
    ) {

        if (documentsListItem.isUploaded == true) {
            itemBinding.documentName.setTextColor(
                ContextCompat.getColor(
                    context,
                    R.color.main_color
                )
            )
            itemBinding.logo.setBackgroundResource(R.drawable.ic_folder)
            itemBinding.arrow.setBackgroundResource(R.drawable.ic_arrow)
        } else {
            itemBinding.documentName.setTextColor(ContextCompat.getColor(context, R.color.gray))
            itemBinding.logo.setBackgroundResource(R.drawable.ic_folder_grey)
            itemBinding.arrow.setBackgroundResource(R.drawable.ic_arrow_gray)
        }
        itemBinding.documentName.text = documentsListItem.title
        itemBinding.itemClick.setOnClickListener {
            documentsListItemListener.onItemSelected(
                documentsListItem
            )
        }
    }
}

