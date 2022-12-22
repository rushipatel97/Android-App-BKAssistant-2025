// Tencent is pleased to support the open source community by making ncnn available.
//
// Copyright (C) 2020 THL A29 Limited, a Tencent company. All rights reserved.
//
// Licensed under the BSD 3-Clause License (the "License"); you may not use this file except
// in compliance with the License. You may obtain a copy of the License at
//
// https://opensource.org/licenses/BSD-3-Clause
//
// Unless required by applicable law or agreed to in writing, software distributed
// under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR
// CONDITIONS OF ANY KIND, either express or implied. See the License for the
// specific language governing permissions and limitations under the License.
package com.tencent.paddleocrncnn

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Bitmap
import android.os.Environment
import android.util.Log
import com.tencent.paddleocrncnn.UtilFile.CopyDataToSdcard
import com.tencent.paddleocrncnn.UtilFile.delFolderContent
import java.io.File

class PaddleOCRNcnn {
    private var PATH = ""
    private var IMAGE_PATH = ""

    external fun Init(mgr: AssetManager?): Boolean
    inner class Obj {
        var x0 = 0f
        var y0 = 0f
        var x1 = 0f
        var y1 = 0f
        var x2 = 0f
        var y2 = 0f
        var x3 = 0f
        var y3 = 0f
        var label: String? = null
        var prob = 0f
    }

    //darknet.exe detector test data/coco.data yolov3.cfg yolov3.weights -i 0 -thresh 0.25 dog.jpg -ext_output
    fun copyFiles(context: Context) {
        Log.e("LCDOCR", "JNI : starting copying files")
        val isSDPresent = Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED
//        if(isSDPresent)
//        {
//            PATH = Environment.getExternalStorageDirectory()+ File.separator + "LCDOCR" + File.separator;
//        }
//        else{
        PATH = context.getFilesDir()
            .getAbsolutePath() + File.separator.toString() + "OCR" + File.separator
//        }
        val file = File(PATH + "mortage_detection.cfg")
        if (file.exists()) {
            delFolderContent(PATH)
            Log.e("LCDOCR", "JNI : Delete all previous files")
            //Log.e("LCDOCR", "JNI : File already exist");
            //return;
        }
        File(PATH).mkdirs()
        CopyDataToSdcard(context, "mortagedetection.cfg", PATH + "mortagedetection.cfg")
        CopyDataToSdcard(context, "mortagedetection.weights", PATH + "mortagedetection.weights")
        CopyDataToSdcard(context, "carddetection.cfg", PATH + "carddetection.cfg")
        CopyDataToSdcard(context, "carddetection.weights", PATH + "carddetection.weights")
        CopyDataToSdcard(context, "taxdetection.cfg", PATH + "taxdetection.cfg")
        CopyDataToSdcard(context, "taxdetection.weights", PATH + "taxdetection.weights")
        Log.e("LCDOCR", "JNI : copy success")
    }
    external fun Detect(bitmap: Bitmap?, use_gpu: Boolean): Array<Obj>
    external fun FieldDetection(
        inputImage: Long,
        width: Int,
        hegith: Int,
        type: Int
    ): Array<Result>

    external fun load(
        mortagedetection_cfgfile: String?, mortagedetection_weightfile: String?,
        carddetection_cfgfile: String?, carddetection_weightfile: String?,
        taxdetection_cfgfile: String?, taxdetection_weightfile: String?
    ): Boolean

    companion object {
        init {
            //System.loadLibrary("paddleocrncnn")
            System.loadLibrary("opencv_java4")
        }
    }
}