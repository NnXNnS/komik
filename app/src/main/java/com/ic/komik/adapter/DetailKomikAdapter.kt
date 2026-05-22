package com.ic.komik.adapter

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.ic.komik.R
import com.ic.komik.entity.Chapter
import com.ic.komik.entity.Komik

class DetailKomikAdapter(var komik: Komik, var listChapter: List<Chapter>): RecyclerView.Adapter<DetailKomikAdapter.DetailKomikHolder>(){
    private var onClickListener: OnClickListener? = null
    lateinit var view: View
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DetailKomikAdapter.DetailKomikHolder {
        view= LayoutInflater.from(parent.context).inflate(R.layout.row_grid_chapter,parent,false)
        return DetailKomikHolder(view)
    }

    override fun onBindViewHolder(holder: DetailKomikAdapter.DetailKomikHolder, position: Int) {
        holder.txtKomikLastChapter.text=listChapter[position].chapterName
        holder.txtKomikLastUpdated.text=listChapter[position].chapterLastUpdate
        if(listChapter[position].chapterReaded==1){
            holder.relativeLayoutChapter.setBackgroundColor(Color.GRAY)
        }
        else{
            holder.relativeLayoutChapter.setBackgroundColor(Color.WHITE)
        }

        Log.d("DB Log Detail Komik Adapter",listChapter[position].chapterName+" "+listChapter[position].chapterReaded)
        holder.itemView.setOnClickListener {
            onClickListener?.onClick(position,listChapter[position],komik)
        }
    }

    override fun getItemCount(): Int {
        return listChapter.size
    }
    fun setOnClickListener(listener: OnClickListener?) {
        this.onClickListener = listener
    }

    // Interface for the click listener
    interface OnClickListener {
        fun onClick(position: Int, model: Chapter,komik:Komik)
    }
    class DetailKomikHolder: ViewHolder {
        lateinit var txtKomikLastChapter: TextView
        lateinit var txtKomikLastUpdated: TextView
        lateinit var relativeLayoutChapter: RelativeLayout
        constructor(itemView: View):super(itemView){
            txtKomikLastChapter=itemView.findViewById(R.id.txt_detail_komik_lastChapter)
            txtKomikLastUpdated=itemView.findViewById(R.id.txt_detail_komik_lastUpdated)
            relativeLayoutChapter=itemView.findViewById(R.id.rl_detail_chapter)

        }
    }
}