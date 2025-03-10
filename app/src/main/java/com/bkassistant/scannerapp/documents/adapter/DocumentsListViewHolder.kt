package com.bkassistant.scannerapp.documents.adapter

import android.content.Context
import android.content.res.ColorStateList
import android.view.View
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.ItemDocumentsListBinding
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.documentslist.DocumentStatus
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.SharedData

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

        val notowned = SharedData.getString(ConstantUtils.NOOWNED)
        var documentStatus = DocumentStatus.valueOf(documentsListItem.documentStatus)

        if (notowned?.contains(documentsListItem.title!!) == true) {
            documentStatus = DocumentStatus.NOT_OWNED
        }

        itemBinding.documentName.setTextColor(
            ContextCompat.getColor(
                context,
                documentStatus.colorResId
            )
        )

        itemBinding.logo.setBackgroundResource(R.drawable.folder_img)
        itemBinding.logo.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(context, documentStatus.colorResId))

        itemBinding.arrow.setBackgroundResource(R.drawable.right_arrow)
        itemBinding.arrow.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(context, documentStatus.colorResId))
        itemBinding.documentName.text = if (documentStatus == DocumentStatus.DECLINED) {
            context.getString(
                R.string.document_name_fromat,
                documentsListItem.title,
                documentsListItem.documentDeclineReason
            )
        } else {
            documentsListItem.title
        }
        if (documentsListItem.type!!.contains(ConstantUtils.Requested_documents)) {
            itemBinding.warningIv.visibility = View.VISIBLE
        } else {
            itemBinding.warningIv.visibility = View.GONE
        }

        itemBinding.itemClick.setOnClickListener {
            documentsListItemListener.onItemSelected(
                documentsListItem
            )
        }
    }
}

