package com.bkassistant.scannerapp.base

import android.app.Dialog
import android.os.Bundle
import android.view.View
import androidx.fragment.app.DialogFragment
import com.bkassistant.scannerapp.R


abstract class BaseDialogFragment : DialogFragment() {

    var dialogg: Dialog? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        sharedElementEnterTransition = TransitionInflater.from(context).inflateTransition(android.R.transition.slide_top)
        setStyle(STYLE_NO_TITLE, R.style.BottomSheetStyle)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        dialogg = super.onCreateDialog(savedInstanceState)
        dialogg?.getWindow()
            ?.setBackgroundDrawableResource(R.drawable.background_transparent_dialog);

        return dialogg!!
    }

    protected open fun onDialogSlide(bottomSheet: View, slideOffset: Float) {}


}