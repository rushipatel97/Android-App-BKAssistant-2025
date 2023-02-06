package com.bkassistant.scannerapp.pdf


import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.R
import com.github.barteksc.pdfviewer.PDFView
import kotlinx.android.synthetic.main.vehcile_information_item.view.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.io.InputStream


class VechileInfromationAdapter(private val pdfList: Array<String>, private val listner: ((url:Int)-> Unit)) : RecyclerView.Adapter<VechileInfromationAdapter.PDFViewHolder>()  {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PDFViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.vehcile_information_item, parent, false)
        return PDFViewHolder(view)
    }

    override fun onBindViewHolder(holder: PDFViewHolder, position: Int) {
        val pdf = pdfList[position]
        holder.pdfTitle.apply { text = pdf
        setOnClickListener { listner.invoke(position) }}
        if (position==pdfList.size-1){
            holder.view.visibility=View.GONE
        }



    }

    override fun getItemCount() = pdfList.size

    class PDFViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val pdfTitle: TextView = itemView.findViewById(R.id.pdf_title)
        val view:View=itemView.findViewById(R.id.view)

    }
}
