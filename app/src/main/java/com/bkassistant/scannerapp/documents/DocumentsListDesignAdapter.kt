package com.bkassistant.scannerapp.documents

import android.content.Context
import android.content.res.ColorStateList
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.ItemNewdocumentsListBinding
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.utils.ConstantUtils

class DocumentsListDesignAdapter(
    private val  notOwn: List<String>?,
    private val documentsLists: List<DocumentListDatum>,
    private val documentsListItemListener: DocumentsListItemListener,
    private val context: Context,
    private val clickListener: OnItemClickListener
) : RecyclerView.Adapter<DocumentsListDesignAdapter.NewDocumentsListViewHolder>() {
    // Define an interface to handle item clicks
    interface OnItemClickListener {
        fun onItemClick(strType: String)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewDocumentsListViewHolder {
        val itemBinding =
            ItemNewdocumentsListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NewDocumentsListViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: NewDocumentsListViewHolder, position: Int) {

        if (documentsLists[position].type!!.contains(ConstantUtils.Co_Debtor_Pay_Stubs) || documentsLists[position].type!!.contains(
                ConstantUtils.Co_Debtor_Bank_Assistance
            )
        ) {
            for (dl in documentsLists) {
                if (dl.type!!.contains("Mortgage_Statement")) {
                    documentsLists[position].tutorialVideo!!.en = dl.tutorialVideo!!.en
                    documentsLists[position].tutorialVideo!!.sp = dl.tutorialVideo.sp
                    break
                }
            }
        } else if (documentsLists[position].type!!.contains(ConstantUtils.Debtor_Pay_Stubs) || documentsLists[position].type!!.contains(
                ConstantUtils.Debtor_Bank_Assistance
            )
        ) {
            for (dl in documentsLists) {
                if (dl.type!!.contains("Auto_Loan")) {
                    documentsLists[position].tutorialVideo!!.en = dl.tutorialVideo!!.en
                    documentsLists[position].tutorialVideo!!.sp = dl.tutorialVideo.sp
                    break
                }
            }
        }

        Log.e(
            "checkDocumentType",
            "title: " + documentsLists[position].title + " type " + documentsLists[position].type
        )
        holder.itemBinding.lblIDont.setOnClickListener {
            clickListener.onItemClick(documentsLists[position].type.toString())
        }
        holder.bind(notOwn,documentsLists[position], documentsListItemListener, context)
    }

    override fun getItemCount(): Int {
        return documentsLists.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    class NewDocumentsListViewHolder( val itemBinding: ItemNewdocumentsListBinding) :
        RecyclerView.ViewHolder(itemBinding.root) {

        fun bind(
            notOwn: List<String>?,
            documentsListItem: DocumentListDatum,
            documentsListItemListener: DocumentsListItemListener,
            context: Context) {
            println("documentStatus => ${documentsListItem.documentStatus}")
            // Ensure switch reflects the correct state
            if (notOwn != null && documentsListItem != null) {
                for (document in notOwn) {
                    // Check if the document type exists in notOwnDocumentTypes
                   if( notOwn.contains(documentsListItem.type)){
                       println("notOwnDocumentTypes $notOwn  ${documentsListItem.title}")
                       val color = ContextCompat.getColor(context, R.color.blue_dark)
                       ViewCompat.setBackgroundTintList(itemBinding.lblIDont, ColorStateList.valueOf(color))
                       itemBinding.lblIDont.setTextColor(ContextCompat.getColor(context, R.color.white))
                   }else{
                       val color = ContextCompat.getColor(context, R.color.gray2)
                       ViewCompat.setBackgroundTintList(itemBinding.lblIDont, ColorStateList.valueOf(color))
                       itemBinding.lblIDont.setTextColor(ContextCompat.getColor(context, R.color.black1))
                   }
                }
            }

            itemBinding.lblDriverLicense.text = documentsListItem.title
            itemBinding.lblDriverLicense1.text = documentsListItem.title
            if (documentsListItem.isUploaded == true) {
                when {
                    documentsListItem.documentStatus.equals("0") || documentsListItem.documentStatus.equals(
                        ""
                    ) -> {
                        itemBinding.rlWithSwitch.visibility = View.GONE
                        itemBinding.rlDocument.visibility = View.VISIBLE

                        itemBinding.rlDocument.setBackgroundResource(R.drawable.bg_wait_approverd)
                        itemBinding.tvApproved.setBackgroundResource(R.drawable.bg_trasp_purple)
                        itemBinding.tvApproved.text = "Waiting for approval"
                        itemBinding.tvApproved.setTextColor(context.getColor(R.color.purple1))

                        itemBinding.ivApproved.setImageDrawable(context.getDrawable(R.drawable.iv_waiting_approv))

                    }

                    documentsListItem.documentStatus.equals("1") -> {
                        itemBinding.rlWithSwitch.visibility = View.GONE
                        itemBinding.rlDocument.visibility = View.VISIBLE

                        itemBinding.rlDocument.setBackgroundResource(R.drawable.bg_approverd)
                        itemBinding.tvApproved.setBackgroundResource(R.drawable.bg_green)
                        itemBinding.tvApproved.text = "Approved"
                        itemBinding.tvApproved.setTextColor(context.getColor(R.color.green1))

                        itemBinding.ivApproved.setImageDrawable(context.getDrawable(R.drawable.iv_approved))

                    }

                    documentsListItem.documentStatus.equals("2") -> {
                        itemBinding.rlWithSwitch.visibility = View.GONE
                        itemBinding.rlDocument.visibility = View.VISIBLE
                        itemBinding.rlDocument.setBackgroundResource(R.drawable.bg_reject_approverd)
                        itemBinding.tvApproved.setBackgroundResource(R.drawable.bg_trasp_red)
                        itemBinding.tvApproved.text = "Rejected"
                        itemBinding.tvApproved.setTextColor(context.getColor(R.color.red1))

                        itemBinding.ivApproved.setImageDrawable(context.getDrawable(R.drawable.iv_reject_approv))

                    }
                }
            } else {
                itemBinding.rlDocument.visibility = View.GONE
                itemBinding.rlWithSwitch.visibility = View.VISIBLE
            }

            itemBinding.root.setOnClickListener {
                documentsListItemListener.onItemSelected(
                    documentsListItem
                )
            }
        }
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }
}

