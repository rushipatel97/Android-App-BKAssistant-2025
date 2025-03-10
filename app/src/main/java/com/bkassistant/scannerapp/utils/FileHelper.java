package com.bkassistant.scannerapp.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.OpenableColumns;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class FileHelper {

    private static final String TAG = "FileHelper";

    // Method to create a file from a content URI
    public static File createFileFromUri(Context context, Uri uri) {
        File file = null;
        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            ContentResolver contentResolver = context.getContentResolver();
            String fileName = getFileName(context, uri);
            String[] splitName = splitFileName(fileName);
            file = File.createTempFile(splitName[0], splitName[1]);
            inputStream = contentResolver.openInputStream(uri);
            if (inputStream == null) {
                throw new IOException("Failed to open input stream from URI");
            }
            outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }
            outputStream.flush();
        } catch (IOException e) {
            Log.e(TAG, "Error creating file from URI", e);
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                Log.e(TAG, "Error closing streams", e);
            }
        }
        return file;
    }

    // Method to get the file name from a content URI
    private static String getFileName(Context context, Uri uri) {
        String fileName = null;
        Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                fileName = cursor.getString(cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME));
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return fileName;
    }

    // Method to split file name and extension
    private static String[] splitFileName(String fileName) {
        String name = fileName;
        String extension = "";
        int dotIndex = fileName.lastIndexOf(".");
        if (dotIndex > 0) {
            name = fileName.substring(0, dotIndex);
            extension = fileName.substring(dotIndex);
        }
        return new String[]{name, extension};
    }
}
