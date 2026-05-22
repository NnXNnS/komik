package com.ic.komik.entity

import android.content.Context
import android.util.Log
import com.ic.komik.LoadingDialog
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.select.Elements
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.FileReader

class Skraper {
    var urlKomik = "https://komikindo2.com/komik-terbaru/page/"
    var page = 1
    var listKomiks = mutableListOf<Komik>()
    var fileName = "urlPath.txt"
    var filePath = "urlDir"

    //    fun getUrlData() = Thread {
//        try {
//            while(page<=5) {
//                var listKomik = getDataFromUrl()
//                getData(listKomik)
//                page++
//            }
//        } catch (e: IOException) {
//            e.printStackTrace()
//        }
//    }.start()
    fun getCheckDataUrl(context: Context): String {
        var urlKomikData = urlKomik
        if (isFileExists(context)) {
            var urlFile = File(context.getExternalFilesDir(filePath), fileName)
            var stringBuffer: StringBuffer = StringBuffer()
            try {
                var fr = FileReader(urlFile)
                var br = BufferedReader(fr)
                var line = br.readLine()
                while (line != null) {
                    stringBuffer.append(line)
                    line = br.readLine()
                }
            } finally {
                urlKomikData = stringBuffer.toString()
            }
        } else {
            var urlFile = File(context.getExternalFilesDir(filePath), fileName)
            var fos = FileOutputStream(urlFile)
            fos.write(urlKomikData.toByteArray())
        }
        return urlKomikData
    }

    fun isFileExists(context: Context): Boolean {
        var urlFile = File(context.getExternalFilesDir(filePath), fileName)
        if (urlFile.exists()) {
            return true
        }
        return false
    }

    fun getDataFromUrl(): Elements {
        var checkUrl=urlKomik+page+"/"
        Log.d("check url",checkUrl)
        val document = Jsoup.connect(checkUrl)
            .userAgent("Mozilla/5.0 (Macintosh; Intel Mac OS X 10_9_2) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/33.0.1750.152 Safari/537.36")
            .get()
        var listKomik = document.getElementsByClass("animposx")
        return listKomik
    }

    fun getData(listKomik: Elements, loadingDialog: LoadingDialog) {
        var total: Double = (page.toDouble() - 1) / 5 * 100.0
        var idx: Double = 1.00
        for (komik: Element in listKomik) {
            var kom = Komik()
            //temp var from page
            val komikName = komik.getElementsByClass("tt").text()
            val komikLastChapter = komik.getElementsByClass("lsch").select("a").text()
            val komikLastUpdate = komik.getElementsByClass("datech").text()
            val komikImgItem = komik.select("img").first()
            val komikUrl = komik.select("a").first().absUrl("href")
            var komikImg = ""
            if (komikImgItem != null) {
                komikImg = komikImgItem.absUrl("src")
            }
            //from temp to Object
            kom.komikName = komikName
            kom.komikUrl = komikUrl
            kom.komikImg = komikImg
            kom.komikLastChapter = komikLastChapter
            kom.komikLastUpdate = komikLastUpdate
            listKomiks.add(kom)
//            if(listKomiks.last().komikName == "Yuukyuu no Gusha Asley no, Kenja no Susume") {
//                listKomiks.last().getKomikDetail()
//            }
            Log.d("Text is " + listKomik.size, komik.text())
            Log.d("Text is a " + idx, komik.text())
            Log.d("Komik Detail Name" + listKomiks.size, listKomiks.last().komikName)
            Log.d("Komik Detail Img" + listKomiks.size, listKomiks.last().komikImg)
            Log.d("Komik Detail Url" + listKomiks.size, listKomiks.last().komikUrl)
            Log.d("Komik Detail Chapter" + listKomiks.size, listKomiks.last().komikLastChapter)
            Log.d("Komik Detail Updated" + listKomiks.size, listKomiks.last().komikLastUpdate)
            var section: Double = idx / listKomik.size * 100.00/5
            idx++
            var percentage: Double = total + section
            loadingDialog.setText(loadingDialog.loadingPercent,String.format("%.2f", percentage)+"%")
        }
    }
    fun getNewUrl():String{
        var checkUrl="https://www.google.com/search?q=komikindo"
        Log.d("check url",checkUrl)
        val document = Jsoup.connect(checkUrl)
            .userAgent("Mozilla/5.0 (Macintosh; Intel Mac OS X 10_9_2) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/33.0.1750.152 Safari/537.36")
            .get()
        var listLink = document.body().text()
        Log.d("JSoup",listLink)
        return "test"
    }
}