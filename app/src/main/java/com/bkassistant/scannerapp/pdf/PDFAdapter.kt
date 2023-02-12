package com.bkassistant.scannerapp.pdf


import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.R
import com.github.barteksc.pdfviewer.PDFView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.io.InputStream


class PDFAdapter(
    private val pdfList: List<DocListItem?>,
    private val listner: ((name: String, path: String) -> Unit)
) : RecyclerView.Adapter<PDFAdapter.PDFViewHolder>() {
    var stream: InputStream? = null
    var listSize = pdfList.size
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PDFViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.pdf_item, parent, false)
        return PDFViewHolder(view)
    }

    override fun onBindViewHolder(holder: PDFViewHolder, position: Int) {
        val pdf = pdfList[position]
        holder.pdfTitle.text = pdf?.name

        /*CoroutineScope(Dispatchers.Main).launch {
            try {
                stream = pdf?.path?.let { getPdfInputStream(it) }
                holder.pdfView.fromStream(stream).load()
                //holder.lodigntxt.visibility = View.GONE
            } catch (e: IOException) {


            }

        }*/
        holder.img.setOnClickListener {
            pdf?.name?.let { it1 -> listner.invoke(it1, pdf.path) }
            //  pdf?.path?.let { it1 -> stream?.let { it2 -> listner.invoke(pdf.name, it2) } }
        }
        /* val request = pdf?.path?.let { Request.Builder().url(it).build() }
         if (request != null) {
             client.newCall(request).enqueue(object : Callback {
                 override fun onFailure(call: Call, e: IOException) {

                 }

                 override fun onResponse(call: Call, response: Response) {
                     val inputStream = response.body!!.byteStream()
                     holder.pdfView.fromStream(inputStream)
                         .load()
                 }
             })
         }*/


    }

    override fun getItemCount() = listSize

    inner class PDFViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        //val pdfView: PDFView = itemView.findViewById(R.id.pdf_view)
        val pdfTitle: TextView = itemView.findViewById(R.id.pdf_title)
        //val lodigntxt: TextView = itemView.findViewById(R.id.loading)
        val img = itemView.findViewById<AppCompatImageView>(R.id.image)
    }

    suspend fun getPdfInputStream(url: String): InputStream {
        val client = OkHttpClient()
        val request = Request.Builder().url(url).build()
        return withContext(Dispatchers.IO) {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                response.body!!.byteStream()

            } else {
                throw IOException("Failed to load PDF: ${response.message}")
            }
        }
    }


}
