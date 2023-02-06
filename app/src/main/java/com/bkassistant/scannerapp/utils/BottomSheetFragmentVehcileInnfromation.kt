package com.bkassistant.scannerapp.utils

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.pdf.VechileInfromationAdapter
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.bkassistant.scannerapp.databinding.VechileBottomSheetBinding


class BottomSheetFragmentVehcileInnfromation(
    val list: Array<String>,
    private val listner: ((url: Int) -> Unit)
) : BottomSheetDialogFragment() {
    private lateinit var binding: VechileBottomSheetBinding
    var alertDialog: AlertDialog? = null
    var outputFileUri: Uri? = null
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = VechileBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvDismiss.setOnClickListener {
            dismiss()
        }

        val adapter = VechileInfromationAdapter(list) {
            listner.invoke(it)
            dismiss()
        }
        binding.pdfRcv.adapter = adapter
    }

    override fun getTheme(): Int {
        return R.style.CustomBottomSheetDialogTheme
    }

}