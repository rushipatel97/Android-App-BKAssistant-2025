package com.bkassistant.scannerapp.adapter

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.model.PayDates

class EmpDateAdapter(
    private val mContext: Context,
    private val items: List<PayDates>
) : RecyclerView.Adapter<EmpDateAdapter.EmpDateViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmpDateViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_emp_date_layout, parent, false)
        return EmpDateViewHolder(view)
    }

    override fun onBindViewHolder(holder: EmpDateViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item, position)
    }

    override fun getItemCount(): Int = items.size

    inner class EmpDateViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val itemText: TextView = itemView.findViewById(R.id.itemText)
        private val tickMark: ImageView = itemView.findViewById(R.id.tickMark)
        private val mainLayout: LinearLayout = itemView.findViewById(R.id.mainLayout)

        fun bind(item: PayDates, position: Int) {
            itemText.text = item.display_date
            tickMark.visibility = if (item.exists) View.VISIBLE else View.GONE

            if (item.exists) {
                itemText.setTextColor(mContext.resources.getColor(R.color.black))
                mainLayout.setBackgroundTintList(ColorStateList.valueOf(mContext.resources.getColor(R.color.green)))
            } else {
                itemText.setTextColor(mContext.resources.getColor(R.color.white))
                mainLayout.setBackgroundTintList(ColorStateList.valueOf(mContext.resources.getColor(R.color.red_light)))
            }

            itemView.setOnClickListener {
                notifyItemChanged(position) // Update the item's UI
            }
        }
    }
}
