package com.bkassistant.scannerapp.documents.adapter

import android.app.Activity
import android.content.Context
import android.os.AsyncTask
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.callback.FetchDocumentsItemListener
import com.bkassistant.scannerapp.databinding.ItemViewDocumentListBinding
import com.bkassistant.scannerapp.model.getdocuments.GetDocument
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Co_Debtor_Pay_Stubs
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Debtor_Pay_Stubs
import com.bumptech.glide.Glide
import com.github.barteksc.pdfviewer.listener.OnTapListener
import java.io.InputStream
import java.net.URL


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class FetchDocumentsViewHolder(private val itemBinding: ItemViewDocumentListBinding) :
    RecyclerView.ViewHolder(itemBinding.root) {

    fun bind(
        getDocument: GetDocument,
        fetchDocumentsItemListener: FetchDocumentsItemListener,
        context: Context,
        type: String
    ) {
        try {
            if (getDocument.image!!.contains(".pdf")) {
                (context as Activity).runOnUiThread(Runnable {
                    try {
                        val input: InputStream = URL(getDocument.image).openStream()
                        itemBinding.pdfView.fromStream(input).onTap {
                            fetchDocumentsItemListener.onItemSelected(getDocument)
                            false
                        }
                            .load()
                        itemBinding.documentImage.visibility = View.GONE
                        itemBinding.pdfView.visibility = View.VISIBLE
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                })
            } else {
                Glide.with(context).load(getDocument.image)
                    .thumbnail(Glide.with(context).load(R.drawable.image_loader))
                    .fitCenter()
                    .into(itemBinding.documentImage)
                itemBinding.pdfView.visibility = View.GONE
                itemBinding.documentImage.visibility = View.VISIBLE

                itemBinding.itemClick.setOnClickListener {
                    fetchDocumentsItemListener.onItemSelected(
                        getDocument
                    )
                }
            }
            if (type.equals(Debtor_Pay_Stubs) == true || type.equals(
                    Co_Debtor_Pay_Stubs
                ) == true
            ) {
                itemBinding.empDateTextView.visibility = View.VISIBLE
                itemBinding.empDateTextView.text = "Pay Date: " + getDocument.display_date
                Log.e("checkDisplayDate", "show: " + getDocument.display_date)
            } else {
                itemBinding.empDateTextView.visibility = View.GONE
                Log.e("checkDisplayDate", "hide: " + getDocument.display_date)
            }
        } catch (e: Exception) {

        }


    }
}

