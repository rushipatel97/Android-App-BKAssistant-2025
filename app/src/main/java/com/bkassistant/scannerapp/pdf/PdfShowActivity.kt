package com.bkassistant.scannerapp.pdf

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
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

class PdfShowActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_show)

        val name = intent.getStringExtra("name")
        val path = intent.getStringExtra("path")
        val pdf = findViewById<PDFView>(R.id.pdf_view)
        val title=findViewById<AppCompatTextView>(R.id.title_name)
        val back=findViewById<AppCompatImageView>(R.id.back)

        back.setOnClickListener {
            onBackPressed()
        }
        val loading=findViewById<AppCompatTextView>(R.id.loading)

        CoroutineScope(Dispatchers.Main).launch {
            try {
                title.text = name
                val stream = path?.let { getPdfInputStream(it) }
                pdf.fromStream(stream).load()
                loading.visibility=View.GONE
            } catch (e: Exception) {
                loading.setText("Unable to load pdf")
                Toast.makeText(this@PdfShowActivity, "Unable to load pdf", Toast.LENGTH_LONG).show()
            }
        }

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

    override fun onBackPressed() {
        finish()
        super.onBackPressed()
    }
}