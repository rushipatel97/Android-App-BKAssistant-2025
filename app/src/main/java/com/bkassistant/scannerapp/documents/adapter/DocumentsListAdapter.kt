package com.bkassistant.scannerapp.documents.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.ItemDocumentsListBinding
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class DocumentsListAdapter(
    private val documentsLists: List<DocumentListDatum>,
    private val documentsListItemListener: DocumentsListItemListener,
    private val context: Context
) :
    RecyclerView.Adapter<DocumentsListViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocumentsListViewHolder {
        val itemBinding =
            ItemDocumentsListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DocumentsListViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: DocumentsListViewHolder, position: Int) {
        holder.bind(documentsLists[position], documentsListItemListener, context)
    }

    override fun getItemCount(): Int {
        return documentsLists.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }
}