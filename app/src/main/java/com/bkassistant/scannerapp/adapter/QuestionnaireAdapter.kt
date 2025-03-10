package com.bkassistant.scannerapp.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.model.QuestionnaireModel
import com.bkassistant.scannerapp.utils.BkUtils.Companion.getProgressColor
import me.zhouzhuo.zzhorizontalprogressbar.ZzHorizontalProgressBar

class QuestionnaireAdapter(
    private val itemList: ArrayList<QuestionnaireModel>,
    private val context: Context
) :
    RecyclerView.Adapter<QuestionnaireAdapter.ItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_questionnaire, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val currentItem = itemList[position]
        holder.itemTitleTv.text = currentItem.title
        var percentage = currentItem.progress!!.toString()
        if (percentage.equals("100")) {
            percentage = "Completed"
            holder.progressCountTv.text = percentage
        } else {
            holder.progressCountTv.text = percentage + "%"
        }

        holder.itemPb.progress = currentItem.progress!!
        holder.itemPb.progressColor = getProgressColor(currentItem.progress!!, context)
        holder.progressCountTv.setTextColor(getProgressColor(currentItem.progress!!, context))
        holder.itemsImageIv.setImageDrawable(context.resources.getDrawable(currentItem.imagePath!!))
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    inner class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val itemTitleTv: TextView = itemView.findViewById(R.id.itemTitleTv)
        val progressCountTv: TextView = itemView.findViewById(R.id.progressCountTv)
        val itemsImageIv: ImageView = itemView.findViewById(R.id.itemsImageIv)
        val arrowIv: ImageView = itemView.findViewById(R.id.arrowIv)
        val itemPb: ZzHorizontalProgressBar = itemView.findViewById(R.id.itemPb)
    }
}
