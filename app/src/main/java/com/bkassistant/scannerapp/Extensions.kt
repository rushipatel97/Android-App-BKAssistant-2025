package com.bkassistant.scannerapp

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.os.Looper
import android.view.View
import android.widget.ImageView
import androidx.annotation.DrawableRes
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DecodeFormat
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.request.RequestOptions
import com.google.gson.Gson
import org.json.JSONObject

const val PLACEHOLDER_RES_ID = R.drawable.placeholderimage
const val USER_AGENT_KEY = "User-Agent"
const val USER_AGENT_VALUE = "BK-Android/${BuildConfig.VERSION_NAME}-${BuildConfig.VERSION_CODE}"


fun <T> toJsonObject(vararg pairs: Pair<String, T>): JSONObject {
    val parentObject = JSONObject()
    pairs.forEach { pair ->
        parentObject.put(pair.first, pair.second)
    }
    return parentObject
}

interface JSONConvertable {
    fun toJSON(): String = Gson().toJson(this)
}


fun ImageView.load(url: String?) { loadWithRequestOption(url, createRequestOption())
}

@SuppressLint("CheckResult")
private fun createRequestOption(@DrawableRes placeholderResId: Int? = PLACEHOLDER_RES_ID): RequestOptions {
    val requestOptions = RequestOptions()
        .diskCacheStrategy(DiskCacheStrategy.ALL)
        .format(DecodeFormat.PREFER_RGB_565)
        .centerInside()

    placeholderResId?.let { resId ->
        requestOptions.placeholder(PLACEHOLDER_RES_ID)
        requestOptions.error(resId)
    }

    return requestOptions
}


//fun ImageView.loadAsGif(url: String?) {
//    if (url.isNullOrBlank()) {
//        setImageResource(PLACEHOLDER_RES_ID); return
//    }
//    val crossFade = DrawableTransitionOptions.withCrossFade()
//    Glide.with(this).load(cnaGlideUrl(url)).asGif().apply(createRequestOption()).transition(crossFade).into(this)
//}

private fun ImageView.loadWithRequestOption(url: String?, requestOptions: RequestOptions) {
    if (url.isNullOrBlank()) {
        setImageResource(PLACEHOLDER_RES_ID); return
    }
    val crossFade = DrawableTransitionOptions.withCrossFade()
    Glide.with(this).load(cnaGlideUrl(url)).apply(requestOptions).transition(crossFade).into(this)
}

inline fun <reified T: JSONConvertable> String.toObject(): T = Gson().fromJson(this, T::class.java)
fun cnaGlideUrl(url: String) = GlideUrl(url) { mapOf(Pair(USER_AGENT_KEY, USER_AGENT_VALUE)) }


fun checkIfHasNetwork(): Boolean {
    val connectivityManager =
        ScannerApplication.get()
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val networkInfo = connectivityManager.activeNetworkInfo
    return networkInfo != null && networkInfo.isConnected
}

fun View.disable() {
    try {
        isEnabled = false
        android.os.Handler(Looper.getMainLooper()).postDelayed({
            isEnabled = true
        }, 1000)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}