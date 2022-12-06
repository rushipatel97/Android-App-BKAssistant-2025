package com.bkassistant.scannerapp.documents.adapter

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.model.documentslist.AutoLoanCompanyListData

class AutoLoanCompanyAdapter(private val context: Activity,private val autoLoanCompanyList: List<AutoLoanCompanyListData>) :
    ArrayAdapter<AutoLoanCompanyListData>(context, R.layout.dropdown_item, autoLoanCompanyList) {

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {
        val inflater = context.layoutInflater
        val rowView = inflater.inflate(R.layout.dropdown_item, null, true)

        val companyName = rowView.findViewById(R.id.textViewCompanyName) as TextView
        companyName.text = autoLoanCompanyList[position].alcomp_name
        println("tesssss"+companyName+autoLoanCompanyList.toString())
        return rowView
    }
}