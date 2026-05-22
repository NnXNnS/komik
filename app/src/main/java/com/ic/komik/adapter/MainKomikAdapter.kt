package com.ic.komik.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.ic.komik.GlideApp
import com.ic.komik.R
import com.ic.komik.entity.Komik
import java.text.SimpleDateFormat
import java.util.Date

class MainKomikAdapter(var listKomik:List<Komik>):RecyclerView.Adapter<MainKomikAdapter.MainKomikHolder>(){
    private var onClickListener: OnClickListener? = null
    lateinit var view: View
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MainKomikAdapter.MainKomikHolder {
        view=LayoutInflater.from(parent.context).inflate(R.layout.row_grid_komik,parent,false)
        return MainKomikHolder(view)
    }

    override fun onBindViewHolder(holder: MainKomikAdapter.MainKomikHolder, position: Int) {
        holder.txtKomikTitle.text=listKomik[position].komikName
        holder.txtKomikLastChapter.text=listKomik[position].komikLastChapter
//        holder.txtKomikLastChapter.text=""
        val dateFormat= SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        val datedb=listKomik[position].komikLastUpdateDate
        val datenow= Date()
        val diff: Long = datenow.getTime() - datedb!!.getTime()
        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24
        val weeks = days/7
        val months= days/30
        val years=months/12
        Log.d("Date check","Second  : "+seconds+", minutes   :"+minutes+", hours   :"+hours+", days   :"+days+", weeks   :"+weeks+", months   :"+months+", years   :"+years)
        if(years>0){
            holder.txtKomikLastUpdated.text=years.toString()+" tahun lalu"
        }else if(months>0){
            holder.txtKomikLastUpdated.text=months.toString()+" bulan lalu"
        }else if(weeks>0){
            holder.txtKomikLastUpdated.text = weeks.toString() + " minggu lalu"
        }else if(days>0){
            holder.txtKomikLastUpdated.text = days.toString() + " hari lalu"
        }else if(hours>0){
            holder.txtKomikLastUpdated.text = hours.toString() + " jam lalu"
        }else if(minutes>0){
            holder.txtKomikLastUpdated.text = minutes.toString() + " min lalu"
        }else if(seconds>0){
            holder.txtKomikLastUpdated.text = seconds.toString() + " detik lalu"
        }
//        holder.txtKomikLastUpdated.text=dateFormat.format(listKomik[position].komikLastUpdateDate)
        if(listKomik[position].komikLastReadChapter!=""){
            holder.txtKomikLastChapterReadDate.text= listKomik[position].komikLastReadChapter.replace("Chapter ","Ch. ")
        }
        else{
            holder.txtKomikLastChapterReadDate.text= "-"
        }
//            holder.txtKomikLastChapterReadDate.text= listKomik[position].komikLastUpdate
        GlideApp.with(view.context)
            .load(listKomik[position].komikImg)
            .into(holder.imgMainKomik)
        holder.itemView.setOnClickListener {
            onClickListener?.onClick(position, listKomik[position])
        }
    }

    override fun getItemCount(): Int {
        return listKomik.size
    }
    fun setOnClickListener(listener: OnClickListener?) {
        this.onClickListener = listener
    }

    // Interface for the click listener
    interface OnClickListener {
        fun onClick(position: Int, model: Komik)
    }
    class MainKomikHolder:ViewHolder{
        lateinit var imgMainKomik:ImageView
        lateinit var txtKomikTitle:TextView
        lateinit var txtKomikLastChapter:TextView
        lateinit var txtKomikLastUpdated:TextView
        lateinit var txtKomikLastChapterRead:TextView
        lateinit var txtKomikLastChapterReadDate:TextView
        constructor(itemView:View):super(itemView){
            imgMainKomik=itemView.findViewById(R.id.image_main_komik)
            txtKomikTitle=itemView.findViewById(R.id.txt_main_komik_tittle)
            txtKomikLastChapter=itemView.findViewById(R.id.txt_main_komik_lastChapter)
            txtKomikLastUpdated=itemView.findViewById(R.id.txt_main_komik_lastUpdated)
            txtKomikLastChapterRead=itemView.findViewById(R.id.txt_main_komik_lastChapterReaded)
            txtKomikLastChapterReadDate=itemView.findViewById(R.id.txt_main_komik_lastUpdatedRead)
        }
    }
}