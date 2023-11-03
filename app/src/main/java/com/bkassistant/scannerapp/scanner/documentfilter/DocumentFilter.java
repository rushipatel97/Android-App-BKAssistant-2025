package com.bkassistant.scannerapp.scanner.documentfilter;

import android.graphics.Bitmap;

import com.bkassistant.scannerapp.scanner.android.OpenCVLoader;
import com.bkassistant.scannerapp.scanner.documentfilter.Filters.BlackAndWhiteFilter;
import com.bkassistant.scannerapp.scanner.documentfilter.Filters.GreyScaleFilter;
import com.bkassistant.scannerapp.scanner.documentfilter.Filters.LightenFilter;
import com.bkassistant.scannerapp.scanner.documentfilter.Filters.MagicFilter;
import com.bkassistant.scannerapp.scanner.documentfilter.Filters.ShadowRemovelFilter;

public class DocumentFilter{

    public interface CallBack<Bitmap>{
        void onCompleted(Bitmap bitmap);
    }

    static {
        OpenCVLoader.initDebug();
    }

    public void getMagicFilter(Bitmap bitmap, final CallBack<Bitmap> myCallBack) {
        if(bitmap == null) throw new NullPointerException("Bitmap is Null");
        MagicFilter.getMagicFilteredImage(bitmap, myCallBack::onCompleted);
    }

    public void getShadowRemoval(Bitmap bitmap, final CallBack<Bitmap> myCallBack) {
        if(bitmap == null) throw new NullPointerException("Bitmap is Null");
        ShadowRemovelFilter.getShadowFilteredImage(bitmap, myCallBack::onCompleted);
    }

    public void getGreyScaleFilter(Bitmap bitmap, final CallBack<Bitmap> myCallBack) {
        if(bitmap == null) throw new NullPointerException("Bitmap is Null");
        GreyScaleFilter.getGreyFilteredImage(bitmap, myCallBack::onCompleted);
    }

    public void getLightenFilter(Bitmap bitmap, final CallBack<Bitmap> myCallBack) {
        if(bitmap == null) throw new NullPointerException("Bitmap is Null");
        LightenFilter.getLightenFilteredImage(bitmap, myCallBack::onCompleted);
    }

    public void getBlackAndWhiteFilter(Bitmap bitmap, final CallBack<Bitmap> myCallBack) {
        if(bitmap == null) throw new NullPointerException("Bitmap is Null");
        BlackAndWhiteFilter.getBlackAndWhiteFilteredImage(bitmap, myCallBack::onCompleted);
    }
}
