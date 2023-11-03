package com.zynksoftware.documentscanner.ui.imageprocessing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.zynksoftware.documentscanner.common.extensions.rotateBitmap
import com.zynksoftware.documentscanner.databinding.FragmentImageProcessingBinding
import com.zynksoftware.documentscanner.ui.base.BaseFragment
import com.zynksoftware.documentscanner.ui.scan.InternalScanActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

internal class ImageProcessingFragment : BaseFragment() {

    companion object {
        private val TAG = ImageProcessingFragment::class.simpleName
        private const val ANGLE_OF_ROTATION = 90

        fun newInstance(): ImageProcessingFragment {
            return ImageProcessingFragment()
        }
    }

    private var isInverted = false
    private lateinit var binding : FragmentImageProcessingBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        binding = FragmentImageProcessingBinding.inflate(inflater)
        //return inflater.inflate(R.layout.fragment_image_processing, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imagePreview.setImageBitmap(getScanActivity().croppedImage)

        initListeners()
    }

    private fun initListeners() {
        binding.closeButton.setOnClickListener {
            closeFragment()
        }
        binding.confirmButton.setOnClickListener {
            selectFinalScannerResults()
        }
        binding.magicButton.setOnClickListener {
            applyGrayScaleFilter()
        }
        binding.rotateButton.setOnClickListener {
            rotateImage()
        }
        Handler().postDelayed({
            binding.confirmButton.performClick()
        }, 200)
    }

    private fun getScanActivity(): InternalScanActivity {
        return (requireActivity() as InternalScanActivity)
    }

    private fun rotateImage() {
        Log.d(TAG, "ZDCrotate starts ${System.currentTimeMillis()}")
        showProgressBar()
        GlobalScope.launch(Dispatchers.IO) {
            if(isAdded) {
                getScanActivity().transformedImage = getScanActivity().transformedImage?.rotateBitmap(ANGLE_OF_ROTATION)
                getScanActivity().croppedImage = getScanActivity().croppedImage?.rotateBitmap(ANGLE_OF_ROTATION)
            }

            if(isAdded) {
                getScanActivity().runOnUiThread {
                    hideProgressBar()
                    if (isInverted) {
                        binding.imagePreview?.setImageBitmap(getScanActivity().transformedImage)
                    } else {
                        binding.imagePreview?.setImageBitmap(getScanActivity().croppedImage)
                    }
                }
            }
            Log.d(TAG, "ZDCrotate ends ${System.currentTimeMillis()}")
        }
    }

    private fun closeFragment() {
        getScanActivity().closeCurrentFragment()
    }

    private fun applyGrayScaleFilter() {
        Log.d(TAG, "ZDCgrayscale starts ${System.currentTimeMillis()}")
        showProgressBar()
        GlobalScope.launch(Dispatchers.IO) {
            if(isAdded) {
                if (!isInverted) {
                    val bmpMonochrome = Bitmap.createBitmap(getScanActivity().croppedImage!!.width, getScanActivity().croppedImage!!.height, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bmpMonochrome)
                    val ma = ColorMatrix()
                    ma.setSaturation(0f)
                    val paint = Paint()
                    paint.colorFilter = ColorMatrixColorFilter(ma)
                    getScanActivity().croppedImage?.let { canvas.drawBitmap(it, 0f, 0f, paint) }
                    getScanActivity().transformedImage = bmpMonochrome.copy(bmpMonochrome.config, true)
                    getScanActivity().runOnUiThread {
                        hideProgressBar()
                        binding.imagePreview.setImageBitmap(getScanActivity().transformedImage)
                    }
                } else {
                    getScanActivity().runOnUiThread {
                        hideProgressBar()
                        binding.imagePreview.setImageBitmap(getScanActivity().croppedImage)
                    }
                }
                isInverted = !isInverted
                Log.d(TAG, "ZDCgrayscale ends ${System.currentTimeMillis()}")
            }
        }
    }

    private fun selectFinalScannerResults() {
        getScanActivity().finalScannerResult()
    }
}