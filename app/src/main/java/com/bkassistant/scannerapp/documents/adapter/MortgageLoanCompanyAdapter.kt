package com.bkassistant.scannerapp.documents.adapter

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.model.documentslist.AutoLoanCompanyListData
import com.bkassistant.scannerapp.model.documentslist.MortgageLoanCompanyListData

class MortgageLoanCompanyAdapter(private val context: Activity, private val mortgageLoanCompanyList: List<MortgageLoanCompanyListData>) :
    ArrayAdapter<MortgageLoanCompanyListData>(context, R.layout.dropdown_item, mortgageLoanCompanyList) {

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {
        val inflater = context.layoutInflater
        val rowView = inflater.inflate(R.layout.dropdown_item, null, true)

        val companyName = rowView.findViewById(R.id.textViewCompanyName) as TextView
        companyName.text = mortgageLoanCompanyList[position].mortgage_name
        println("tesssss"+companyName+mortgageLoanCompanyList.toString())
        return rowView
    }
}