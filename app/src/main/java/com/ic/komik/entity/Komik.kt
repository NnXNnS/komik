package com.ic.komik.entity

import android.util.Log
import com.ic.komik.LoadingDialog
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.select.Elements
import java.io.IOException
import java.util.Date

class Komik{
    var komikName=""
    var komikBookmark=0
    var komikLastChapter=""
    var komikLastUpdate=""
    var komikImg=""
    var komikImgDetail=""
    var komikUrl=""
    var komikReaded=0
    var komikReadUpdate:Date?=null
    var komikLastUpdateDate:Date?=null
    var komikLastReadChapter=""
    var komikListChapters= mutableListOf<Chapter>()
//    fun getKomikDetail()= Thread {
//        try {
//            getDataFromUrl(loadingDialog)
//        } catch (e: IOException) {
//            e.printStackTrace()
//        }
//    }.start()
    fun getDataFromUrl(loadingDialog: LoadingDialog) {
        val document =  Jsoup.connect(komikUrl).get()
        komikImgDetail=document.getElementsByClass("thumb").select("img").first().absUrl("src")
        var listChapter=document.getElementsByClass("bxcl  scrolling").select("li")
        Log.d("CChapter Detail ImgDetail",komikImgDetail)
        getData(listChapter,loadingDialog)
    }
    fun getData(listChapter: Elements, loadingDialog: LoadingDialog){
        komikListChapters.removeAll(komikListChapters)
        var idx=1.0
        for(chap: Element in listChapter){
            var ch = Chapter()
            //temp var from page
            val chapterName=chap.getElementsByClass("lchx").text()
            val chapterUrl=chap.getElementsByClass("lchx").select("a").first().absUrl("href")
            val chapterLastUpdate=chap.getElementsByClass("dt").text()

            //from temp to Object
            ch.chapterName=chapterName
            ch.chapterUrl=chapterUrl
            ch.chapterLastUpdate=chapterLastUpdate
            komikListChapters.add(ch)

//            if(komikListChapters.last().chapterName=="Chapter 182"){
//                Log.d("ChapterImage Detail","masuk")
//                komikListChapters.last().getChapterDetail()
//            }

            Log.d("CChapter Detail Name"+komikListChapters.size,komikListChapters.last().chapterName)
            Log.d("CChapter Detail Url"+komikListChapters.size,komikListChapters.last().chapterUrl)
            Log.d("CChapter Detail LastUpdate"+komikListChapters.size,komikListChapters.last().chapterLastUpdate)
            var percentage= idx/listChapter.size*100.00
            loadingDialog.setText(loadingDialog.loadingPercent,String.format("%.2f", percentage)+"%")
            idx++
        }
    }
}