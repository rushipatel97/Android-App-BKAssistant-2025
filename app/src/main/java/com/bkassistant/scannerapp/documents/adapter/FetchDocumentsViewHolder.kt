package com.bkassistant.scannerapp.documents.adapter

import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.callback.FetchDocumentsItemListener
import com.bkassistant.scannerapp.databinding.ItemViewDocumentListBinding
import com.bkassistant.scannerapp.model.getdocuments.GetDocument
import com.bumptech.glide.Glide

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class FetchDocumentsViewHolder(private val itemBinding: ItemViewDocumentListBinding) :
    RecyclerView.ViewHolder(itemBinding.root) {

    fun bind(
        getDocument: GetDocument,
        fetchDocumentsItemListener: FetchDocumentsItemListener,
        context: Context
    ) {
        Glide.with(context).load(getDocument.image)
            .thumbnail(Glide.with(context).load(R.drawable.image_loader))
            .fitCenter()
            .into(itemBinding.documentImage)

        itemBinding.itemClick.setOnClickListener {
            fetchDocumentsItemListener.onItemSelected(
                getDocument
            )
        }
    }
}

