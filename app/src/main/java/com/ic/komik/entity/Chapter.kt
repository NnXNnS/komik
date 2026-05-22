package com.ic.komik.entity

import android.util.Log
import com.ic.komik.LoadingDialog
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.select.Elements
import java.io.IOException

class Chapter {
    var chapterName=""
    var chapterUrl=""
    var chapterLastUpdate=""
    var chapterReaded=0
    var chapterListImage= mutableListOf<String>()
    fun getChapterDetail()= Thread {
        try {

        } catch (e: IOException) {
            e.printStackTrace()
        }
    }.start()
    fun getDataImage() {
        val document =  Jsoup.connect(chapterUrl).get()
        var listChapterImage=document.getElementsByClass("img-landmine").select("img")
        getData(listChapterImage,)
    }
    fun getData(listChapterImage: Elements){
        for(chapterImage: Element in listChapterImage){

            val chapImage=chapterImage.absUrl("src")

            chapterListImage.add(chapImage)
            Log.d("ChapterImage Detail"+chapterListImage.size,chapterListImage.last())
        }
    }
}