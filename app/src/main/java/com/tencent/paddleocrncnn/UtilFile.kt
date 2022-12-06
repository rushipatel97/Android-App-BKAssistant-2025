package com.tencent.paddleocrncnn

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.lang.Exception

/**
 * Created by Leon on 2017/8/1.
 */
object UtilFile {
    fun CopyDataToSdcard(context: Context, fileName: String?, outFileName: String?): Boolean {
        try {
            val `is` = context.resources.assets.open(fileName!!)
            val size = `is`.available()
            val buffer = ByteArray(size)
            `is`.read(buffer)
            `is`.close()
            val out = File(outFileName)
            //if(!out.exists()){
            //    out.createNewFile();
            //}
            val fos = FileOutputStream(out)
            fos.write(buffer)
            fos.close()
            return true
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }

    fun delFolderContent(dir_name: String?) {
        val dir = File(dir_name)
        if (dir.isDirectory == true) {
            val files = dir.listFiles()
            for (i in files.indices) {
                files[i].delete()
            }
        }
    }
}