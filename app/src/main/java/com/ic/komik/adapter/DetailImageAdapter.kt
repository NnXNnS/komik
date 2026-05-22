package com.ic.komik.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.ic.komik.GlideApp
import com.ic.komik.R
import com.ic.komik.entity.Chapter
import com.bumptech.glide.load.DecodeFormat;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;

class DetailImageAdapter (var listChapterImage:List<String>): RecyclerView.Adapter<DetailImageAdapter.DetailImageHolder>(){

    lateinit var view: View
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DetailImageAdapter.DetailImageHolder {
        view= LayoutInflater.from(parent.context).inflate(R.layout.row_grid_chapter_image,parent,false)
        return DetailImageHolder(view)
    }

    override fun onBindViewHolder(holder: DetailImageAdapter.DetailImageHolder, position: Int) {
        GlideApp.with(view.context)
            .load(listChapterImage[position])
            .apply(RequestOptions()
                .fitCenter()
                .format(DecodeFormat.PREFER_ARGB_8888)
                .override(Target.SIZE_ORIGINAL))
            .into(holder.imgChapterKomik)
    }

    override fun getItemCount(): Int {
        return listChapterImage.size
    }

    class DetailImageHolder: ViewHolder {
        lateinit var imgChapterKomik: ImageView
        constructor(itemView: View):super(itemView){
            imgChapterKomik=itemView.findViewById(R.id.image_chapter_komik)
        }
    }
}