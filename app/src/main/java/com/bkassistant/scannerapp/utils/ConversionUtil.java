package com.bkassistant.scannerapp.utils;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;

import com.kerols.pdfconverter.CallBacks;
import com.kerols.pdfconverter.ImageToPdf;
import com.kerols.pdfconverter.InSize;
import com.kerols.pdfconverter.PdfImageSetting;
import com.kerols.pdfconverter.PdfPage;
import com.kerols.pdfconverter.Value;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;

public class ConversionUtil {

    public interface PdfReady {
        void onReady(String path, int which,String docName);
    }
    public static String convertImageToPdf(final Context context, final Uri uri, int which){
       return convertImageToPdf(context,uri,which,null);
    }
    public static String convertImageToPdf(final Context context, final Uri uri, int which, String docName) {
        if (uri != null && uri.getPath() != null && uri.getPath().contains(".pdf")) {
            PdfReady pdfReady = (PdfReady) context;
            pdfReady.onReady(uri.getPath(), which,docName);
            Log.e("checkFile", "uri: "+uri.getPath() );
            return "";
        }

        String TAG = "BKASSISTANCE";
        try {
            PdfPage pdfPage = new PdfPage(context);
           // pdfPage.setPageSize(Value.PAGE_A4);
            PdfImageSetting mPdfImageSetting = new PdfImageSetting();
            // Custom Image Size

            mPdfImageSetting.setImageSize(InSize.IMAGE_SIZE);
            pdfPage.add(mPdfImageSetting);

            // you Can Use the original  Image Size
            // mPdfImageSetting.setImageSize(InSize.IMAGE_SIZE);
            ImageToPdf imageToPdf = new ImageToPdf(pdfPage, context);

            File pdfFile = getFileName(true);

            ArrayList<String> array = new ArrayList<>();
            if (uri != null) {
                array.add(uri.getPath());
            }

            if (uri != null) {
                imageToPdf.PathsToPDF(array, pdfFile, new CallBacks() {
                    @Override
                    public void onFinish(String path) {
                        PdfReady pdfReady = (PdfReady) context;
                        pdfReady.onReady(path, which,docName);
                    }

                    @Override
                    public void onError(Throwable throwable) {
                        Log.d(TAG, "onError: ", throwable);
                    }

                    @Override
                    public void onProgress(int progress, int max) {
                        Log.d(TAG, "onProgress: " + progress + "  " + max);
                    }

                    @Override
                    public void onCancel() {
                    }

                    @Override
                    public void onStart() {
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }

    static File getFileName(boolean isPdf) {
        File bitmapFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "BkAssistance");

        if (!bitmapFile.exists()) {
            bitmapFile.mkdirs();
        }

        File logFile;

        if (isPdf) {
            logFile = new File(bitmapFile.getAbsolutePath(), "BKAssistance_" + Calendar.getInstance().getTimeInMillis() + ".pdf");
        } else {
            logFile = new File(bitmapFile.getAbsolutePath(), "BKAssistance_" + Calendar.getInstance().getTimeInMillis() + ".jpg");
        }

        if (!logFile.exists()) {
            try {
                logFile.createNewFile();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return logFile;
    }
}