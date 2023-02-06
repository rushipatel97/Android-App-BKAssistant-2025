package com.bkassistant.scannerapp.pdf

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header

interface Api {
    @GET("documents")
    fun getData(@Header("Authorization") authorization: String): Call<DocumentList>

}
