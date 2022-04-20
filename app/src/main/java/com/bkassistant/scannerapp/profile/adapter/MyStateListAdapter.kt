package com.bkassistant.scannerapp.profile.adapter

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.model.configuration.ConfigurationState

class MyStateListAdapter(
    private val context: Activity,
    private val stateNameList: List<ConfigurationState>
) : ArrayAdapter<ConfigurationState>(context, R.layout.states_cell_item, stateNameList) {

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {
        val inflater = context.layoutInflater
        val rowView = inflater.inflate(R.layout.states_cell_item, null, true)

        val stateName = rowView.findViewById(R.id.state_name) as TextView
        stateName.text = stateNameList[position].stateName

        return rowView
    }
}