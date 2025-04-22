package com.bkassistant.scannerapp.documents.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.FragmentDocumentNewDesignBinding
import com.bkassistant.scannerapp.databinding.ItemDocumentListNameBinding
import com.bkassistant.scannerapp.documents.DocumentsListDesignAdapter
import com.bkassistant.scannerapp.documents.DocumentsListDesignAdapter.OnItemClickListener
import com.bkassistant.scannerapp.model.documentslist.CategoryBasedListItem

class DocumentListNameParentAdapter(
    private val  notOwn: List<String>?,
    private val categoryList: ArrayList<CategoryBasedListItem>,
    private val documentsListItemListener: DocumentsListItemListener,
    private val mContext: Context,
    private val clickListener: OnItemClickListener
) :
    RecyclerView.Adapter<DocumentListNameParentAdapter.ParentViewHolder>() {

    inner class ParentViewHolder(val binding: ItemDocumentListNameBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ParentViewHolder {
        val binding = ItemDocumentListNameBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ParentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ParentViewHolder, position: Int) {
        val category = categoryList[position]
        holder.binding.tvCategoryTitle.text = category.categoryHeading
        if (category.categoryHeading.contains("requested document",true)){
            holder.binding.ivWarning.visibility = View.VISIBLE
            holder.binding.ivWarning1.visibility = View.VISIBLE
            blinkIcon(holder.binding.ivWarning)
            blinkIcon(holder.binding.ivWarning1)
        }else{
            holder.binding.ivWarning.visibility = View.GONE
            holder.binding.ivWarning1.visibility = View.GONE
        }
        if (category.categoryHeading.contains("tax returns",true)){
            holder.binding.lblTaxReturnsSubTitle.visibility = View.VISIBLE
        }else{
            holder.binding.lblTaxReturnsSubTitle.visibility = View.GONE

        }
        holder.binding.rvChild.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = DocumentsListDesignAdapter(notOwn,
                category.documentList!!, documentsListItemListener, mContext, clickListener
            )
        }
    }

    override fun getItemCount(): Int = categoryList.size

    fun blinkIcon(imageView: ImageView) {
        val blinkAnimation = AlphaAnimation(0.0f, 1.0f).apply {
            duration = 500 // duration for one cycle (in ms)
            startOffset = 20
            repeatMode = Animation.REVERSE
            repeatCount = Animation.INFINITE
        }

        imageView.startAnimation(blinkAnimation)
    }
}