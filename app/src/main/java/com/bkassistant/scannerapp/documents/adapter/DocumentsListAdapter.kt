package com.bkassistant.scannerapp.documents.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.ItemDocumentsListBinding
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.utils.ConstantUtils

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class DocumentsListAdapter(private val documentsLists: List<DocumentListDatum>,
    private val documentsListItemListener: DocumentsListItemListener, private val context: Context) :
    RecyclerView.Adapter<DocumentsListViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DocumentsListViewHolder {
        val itemBinding =
            ItemDocumentsListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DocumentsListViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: DocumentsListViewHolder, position: Int) {
        if (documentsLists[position].type!!.contains(ConstantUtils.Co_Debtor_Pay_Stubs) ||
            documentsLists[position].type!!.contains(ConstantUtils.Co_Debtor_Bank_Assistance)) {
            for (dl in documentsLists) {
                if (dl.type!!.contains("Mortgage_Statement")) {
                    documentsLists[position].tutorialVideo!!.en = dl.tutorialVideo!!.en
                    documentsLists[position].tutorialVideo!!.sp = dl.tutorialVideo.sp
                    break
                }
            }
        } else if (documentsLists[position].type!!.contains(ConstantUtils.Debtor_Pay_Stubs) ||
            documentsLists[position].type!!.contains(ConstantUtils.Debtor_Bank_Assistance)) {
            for (dl in documentsLists) {
                if (dl.type!!.contains("Auto_Loan")) {
                    documentsLists[position].tutorialVideo!!.en = dl.tutorialVideo!!.en
                    documentsLists[position].tutorialVideo!!.sp = dl.tutorialVideo.sp
                    break
                }
            }
        }

        Log.e("checkDocumentType", "title: "+documentsLists[position].title+" type "+documentsLists[position].type )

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