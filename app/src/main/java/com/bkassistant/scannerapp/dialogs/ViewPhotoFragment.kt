package com.bkassistant.scannerapp.dialogs

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseDialogFragment
import com.bkassistant.scannerapp.databinding.ViewPhotoDialogBinding
import com.bkassistant.scannerapp.load


class ViewPhotoFragment : BaseDialogFragment() {

    private lateinit var mBinding: ViewPhotoDialogBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = ViewPhotoDialogBinding.inflate(inflater, container, false)
        return mBinding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpUi()
    }


    private fun setUpUi() {
        mBinding.ivImage.load(arguments?.getString(getString(R.string.image_url)))
        mBinding.ivCancel.setOnClickListener {
            dismiss()
        }


    }
}

