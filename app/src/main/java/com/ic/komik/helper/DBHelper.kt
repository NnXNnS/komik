package com.ic.komik.helper

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.icu.util.Calendar
import android.util.Log
import com.ic.komik.entity.Chapter
import com.ic.komik.entity.Komik
import java.text.SimpleDateFormat
import java.util.Date

class DBHelper (context: Context, factory: SQLiteDatabase.CursorFactory?) :
    SQLiteOpenHelper(context, DATABASE_NAME, factory, DATABASE_VERSION) {

    // below is the method for creating a database by a sqlite query
    override fun onCreate(db: SQLiteDatabase) {
        // below is a sqlite query, where column names
        // along with their data types is given
        val query = ("CREATE TABLE " + TABEL_KOMIK + " ("
                + ID_COL + " INTEGER PRIMARY KEY, " +
                KOMIK_NAME + " TEXT," +
                KOMIK_BOOKMARK + " INTEGER," +
                KOMIK_LAST_CHAPTER + " TEXT," +
                KOMIK_LAST_UPDATE + " TEXT," +
                KOMIK_IMAGE + " TEXT," +
                KOMIK_IMAGE_DETAIL + " TEXT," +
                KOMIK_URL + " TEXT," +
                KOMIK_READED + " INTEGER," +
                KOMIK_READED_UPDATE + " TEXT," +
                KOMIK_LAST_UPDATE_DATE + " TEXT," +
                KOMIK_LAST_READ_CHAPTER + " TEXT" + ")")
        val queryChapter = ("CREATE TABLE " + TABEL_CHAPTER + " ("
                + CHAPTER_ID_COL + " INTEGER PRIMARY KEY, " +
                CHAPTER_ID_KOMIK + " INTEGER," +
                CHAPTER_NAME + " TEXT," +
                CHAPTER_URL + " TEXT," +
                CHAPTER_LAST_UPDATE + " TEXT," +
                CHAPTER_READED + " INTEGER" + ")")
        // we are calling sqlite
        // method for executing our query
        db.execSQL(queryChapter)
        db.execSQL(query)

    }

    override fun onUpgrade(db: SQLiteDatabase, p1: Int, p2: Int) {
        // this method is to check if table already exists
        db.execSQL("DROP TABLE IF EXISTS " + TABEL_KOMIK)
        db.execSQL("DROP TABLE IF EXISTS " + TABEL_CHAPTER)
        onCreate(db)
    }

    // This method is for adding data in our database
    fun addKomik(komik:Komik){

        // below we are creating
        // a content values variable
        val values = ContentValues()

        // we are inserting our values
        // in the form of key-value pair
        values.put(KOMIK_NAME, komik.komikName)
        values.put(KOMIK_BOOKMARK, komik.komikBookmark)
        values.put(KOMIK_LAST_CHAPTER, komik.komikLastChapter)
        values.put(KOMIK_LAST_UPDATE, komik.komikLastUpdate)
        values.put(KOMIK_IMAGE, komik.komikImg)
        values.put(KOMIK_IMAGE_DETAIL, komik.komikImgDetail)
        values.put(KOMIK_URL, komik.komikUrl)
        values.put(KOMIK_READED, komik.komikReaded)

        val dateFormat= SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        komik.komikLastUpdateDate=Date()
        var cal= Calendar.getInstance()
        cal.time=komik.komikLastUpdateDate
        Log.d("last update",komik.komikLastUpdate)
        if(komik.komikLastUpdate.toLowerCase().contains("minggu")){
            var indays=(komik.komikLastUpdate.filter { it.isDigit() }.toInt())*7
            Log.d("Check ini "+komik.komikName,indays.toString())
            cal.add(Calendar.DAY_OF_MONTH,-indays)
            komik.komikLastUpdateDate=cal.time
        }else if(komik.komikLastUpdate.toLowerCase().contains("min")){
            cal.add(Calendar.MINUTE,-(komik.komikLastUpdate.filter { it.isDigit() }.toInt()))
            komik.komikLastUpdateDate=cal.time
        }else if(komik.komikLastUpdate.toLowerCase().contains("jam")){
            cal.add(Calendar.HOUR,-(komik.komikLastUpdate.filter { it.isDigit() }.toInt()))
            komik.komikLastUpdateDate=cal.time
        }else if(komik.komikLastUpdate.toLowerCase().contains("hari")){
            cal.add(Calendar.DAY_OF_MONTH,-(komik.komikLastUpdate.filter { it.isDigit() }.toInt()))
            komik.komikLastUpdateDate=cal.time
        }else if(komik.komikLastUpdate.toLowerCase().contains("bulan")){
            cal.add(Calendar.MONTH,-(komik.komikLastUpdate.filter { it.isDigit() }.toInt()))
            komik.komikLastUpdateDate=cal.time
        }else if(komik.komikLastUpdate.toLowerCase().contains("tahun")){
            cal.add(Calendar.YEAR,-(komik.komikLastUpdate.filter { it.isDigit() }.toInt()))
            komik.komikLastUpdateDate=cal.time
        }
        values.put(KOMIK_LAST_UPDATE_DATE, dateFormat.format(komik.komikLastUpdateDate))
        values.put(KOMIK_LAST_READ_CHAPTER, komik.komikLastReadChapter)
        if(komik.komikReadUpdate!=null){
            values.put(KOMIK_READED_UPDATE, dateFormat.format(komik.komikReadUpdate))
        }

        // here we are creating a
        // writable variable of
        // our database as we want to
        // insert value in our database
        val db = this.writableDatabase

        // all values are inserted into database
        db.insert(TABEL_KOMIK, null, values)

        // at last we are
        // closing our database
        db.close()
    }
    fun updateKomikBookmark(komik:Komik){

        // below we are creating
        // a content values variable
        val values = ContentValues()

        // we are inserting our values
        // in the form of key-value pair
        values.put(KOMIK_BOOKMARK, komik.komikBookmark)

        // here we are creating a
        // writable variable of
        // our database as we want to
        // insert value in our database
        val db = this.writableDatabase

        // all values are inserted into database
        var res=db.update(TABEL_KOMIK,values, KOMIK_NAME+"=?", arrayOf(komik.komikName))

        // at last we are
        // closing our database
        db.close()
        Log.d("DB Update Komik",res.toString())
    }
    fun updateKomikChapter(komik:Komik){

        // below we are creating
        // a content values variable
        val values = ContentValues()

        // we are inserting our values
        // in the form of key-value pair
        values.put(KOMIK_NAME, komik.komikName)
        values.put(KOMIK_BOOKMARK, komik.komikBookmark)
        values.put(KOMIK_LAST_CHAPTER, komik.komikLastChapter)
        values.put(KOMIK_LAST_UPDATE, komik.komikLastUpdate)
        values.put(KOMIK_IMAGE, komik.komikImg)
        values.put(KOMIK_IMAGE_DETAIL, komik.komikImgDetail)
        values.put(KOMIK_URL, komik.komikUrl)
        values.put(KOMIK_READED, komik.komikReaded)

        val dateFormat= SimpleDateFormat("yyyy-MM-dd HH:mm:ss")


        values.put(KOMIK_LAST_UPDATE_DATE, dateFormat.format(komik.komikLastUpdateDate))
        values.put(KOMIK_LAST_READ_CHAPTER, komik.komikLastReadChapter)
        if(komik.komikReadUpdate!=null){
            values.put(KOMIK_READED_UPDATE, dateFormat.format(komik.komikReadUpdate))
        }

        // here we are creating a
        // writable variable of
        // our database as we want to
        // insert value in our database
        val db = this.writableDatabase

        // all values are inserted into database
        var res=db.update(TABEL_KOMIK,values, KOMIK_NAME+"=?", arrayOf(komik.komikName))

        // at last we are
        // closing our database
        db.close()
        Log.d("DB Update Komik",res.toString())
    }
    fun updateKomikIcon(komik:Komik){

        // below we are creating
        // a content values variable
        val values = ContentValues()

        // we are inserting our values
        // in the form of key-value pair
        values.put(KOMIK_NAME, komik.komikName)
        values.put(KOMIK_BOOKMARK, komik.komikBookmark)
        values.put(KOMIK_LAST_CHAPTER, komik.komikLastChapter)
        values.put(KOMIK_LAST_UPDATE, komik.komikLastUpdate)
        values.put(KOMIK_IMAGE, komik.komikImg)
        values.put(KOMIK_IMAGE_DETAIL, komik.komikImgDetail)
        values.put(KOMIK_URL, komik.komikUrl)
        values.put(KOMIK_READED, komik.komikReaded)
        val dateFormat= SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        if(komik.komikLastUpdateDate!=null)
            values.put(KOMIK_LAST_UPDATE_DATE, dateFormat.format(komik.komikLastUpdateDate))
        values.put(KOMIK_LAST_READ_CHAPTER, komik.komikLastReadChapter)
        if(komik.komikReadUpdate!=null){
            values.put(KOMIK_READED_UPDATE, dateFormat.format(komik.komikReadUpdate))
        }

        // here we are creating a
        // writable variable of
        // our database as we want to
        // insert value in our database
        val db = this.writableDatabase

        // all values are inserted into database
        var res=db.update(TABEL_KOMIK,values, KOMIK_NAME+"=?", arrayOf(komik.komikName))

        // at last we are
        // closing our database
        db.close()
        Log.d("DB Update Komik",res.toString())
    }

    // below method is to get
    // all data from our database
    @SuppressLint("Range", "SimpleDateFormat")
    fun getKomiks(): List<Komik> {

        // here we are creating a readable
        // variable of our database
        // as we want to read value from it
        val db = this.readableDatabase

        var listKomik= mutableListOf<Komik>()
        var res =db.rawQuery("SELECT * FROM " + TABEL_KOMIK +" ORDER BY datetime("+ KOMIK_LAST_UPDATE_DATE+")", null)
        res.moveToFirst();
        var simpleDateFormat=SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        while(res.isAfterLast() == false) {
            var komik=Komik()
            komik.komikName=res.getString(res.getColumnIndex(DBHelper.KOMIK_NAME))
            komik.komikBookmark=res.getInt(res.getColumnIndex(DBHelper.KOMIK_BOOKMARK))
            komik.komikLastChapter=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_CHAPTER))
            komik.komikLastUpdate=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_UPDATE))
            komik.komikImg=res.getString(res.getColumnIndex(DBHelper.KOMIK_IMAGE))
            komik.komikImgDetail=res.getString(res.getColumnIndex(DBHelper.KOMIK_IMAGE_DETAIL))
            komik.komikUrl=res.getString(res.getColumnIndex(DBHelper.KOMIK_URL))
            komik.komikReaded=res.getInt(res.getColumnIndex(DBHelper.KOMIK_READED))
            komik.komikLastReadChapter=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_READ_CHAPTER))
            var komikReadedUpdate=res.getString(res.getColumnIndex(DBHelper.KOMIK_READED_UPDATE))
            var komikLastUpdateDate=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_UPDATE_DATE))
            if(komikReadedUpdate!=null)
                komik.komikReadUpdate= simpleDateFormat.parse(komikReadedUpdate)
            if(komikLastUpdateDate!=null)
                komik.komikLastUpdateDate=simpleDateFormat.parse(komikLastUpdateDate)
            listKomik.add(komik)
            res.moveToNext();
            Log.d("Last Read Chapter",komik.komikLastReadChapter)
        }
        // below code returns a cursor to
        // read data from the database
        db.close()
        return listKomik.asReversed()

    }
    @SuppressLint("Range")
    fun getKomiksReaded(): List<Komik> {

        // here we are creating a readable
        // variable of our database
        // as we want to read value from it
        val db = this.readableDatabase
        var simpleDateFormat=SimpleDateFormat("yyyy-MM-dd HH:mm:ss")

        var listKomik= mutableListOf<Komik>()
        var res =db.rawQuery("SELECT * FROM " + TABEL_KOMIK +" WHERE "+ KOMIK_READED+"=1 ORDER BY datetime("+ KOMIK_READED_UPDATE+")", null)
        res.moveToFirst();
        while(res.isAfterLast() == false) {
            Log.d("DB Log",res.getString(res.getColumnIndex(DBHelper.KOMIK_NAME)))
            var komik=Komik()
            komik.komikName=res.getString(res.getColumnIndex(DBHelper.KOMIK_NAME))
            komik.komikBookmark=res.getInt(res.getColumnIndex(DBHelper.KOMIK_BOOKMARK))
            komik.komikLastChapter=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_CHAPTER))
            komik.komikLastUpdate=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_UPDATE))
            komik.komikImg=res.getString(res.getColumnIndex(DBHelper.KOMIK_IMAGE))
            komik.komikImgDetail=res.getString(res.getColumnIndex(DBHelper.KOMIK_IMAGE_DETAIL))
            komik.komikUrl=res.getString(res.getColumnIndex(DBHelper.KOMIK_URL))
            komik.komikReaded=res.getInt(res.getColumnIndex(DBHelper.KOMIK_READED))
            komik.komikLastReadChapter=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_READ_CHAPTER))
            var komikReadedUpdate=res.getString(res.getColumnIndex(DBHelper.KOMIK_READED_UPDATE))
            var komikLastUpdateDate=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_UPDATE_DATE))
            if(komikReadedUpdate!=null)
                komik.komikReadUpdate= simpleDateFormat.parse(komikReadedUpdate)
            if(komikLastUpdateDate!=null)
                komik.komikLastUpdateDate=simpleDateFormat.parse(komikLastUpdateDate)
            Log.d("Date sql",komikReadedUpdate)

            listKomik.add(komik)
            res.moveToNext();
        }
        // below code returns a cursor to
        // read data from the database
        db.close()
        return listKomik.asReversed()

    }
    @SuppressLint("Range")
    fun getKomiksBookmarked(): List<Komik> {

        // here we are creating a readable
        // variable of our database
        // as we want to read value from it
        val db = this.readableDatabase
        var simpleDateFormat=SimpleDateFormat("yyyy-MM-dd HH:mm:ss")

        var listKomik= mutableListOf<Komik>()
        var res =db.rawQuery("SELECT * FROM " + TABEL_KOMIK +" WHERE "+ KOMIK_BOOKMARK+"=1 ORDER BY datetime("+ KOMIK_LAST_UPDATE_DATE+")", null)
        res.moveToFirst();
        while(res.isAfterLast() == false) {
            Log.d("DB Log",res.getString(res.getColumnIndex(DBHelper.KOMIK_NAME)))
            var komik=Komik()
            komik.komikName=res.getString(res.getColumnIndex(DBHelper.KOMIK_NAME))
            komik.komikBookmark=res.getInt(res.getColumnIndex(DBHelper.KOMIK_BOOKMARK))
            komik.komikLastChapter=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_CHAPTER))
            komik.komikLastUpdate=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_UPDATE))
            komik.komikImg=res.getString(res.getColumnIndex(DBHelper.KOMIK_IMAGE))
            komik.komikImgDetail=res.getString(res.getColumnIndex(DBHelper.KOMIK_IMAGE_DETAIL))
            komik.komikUrl=res.getString(res.getColumnIndex(DBHelper.KOMIK_URL))
            komik.komikReaded=res.getInt(res.getColumnIndex(DBHelper.KOMIK_READED))
            komik.komikLastReadChapter=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_READ_CHAPTER))
            var komikReadedUpdate=res.getString(res.getColumnIndex(DBHelper.KOMIK_READED_UPDATE))
            var komikLastUpdateDate=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_UPDATE_DATE))
            if(komikReadedUpdate!=null)
                komik.komikReadUpdate= simpleDateFormat.parse(komikReadedUpdate)
            if(komikLastUpdateDate!=null)
                komik.komikLastUpdateDate=simpleDateFormat.parse(komikLastUpdateDate)
//            Log.d("Date sql",komikReadedUpdate)

            listKomik.add(komik)
            res.moveToNext();
        }
        // below code returns a cursor to
        // read data from the database
        db.close()
        return listKomik.asReversed()

    }
    @SuppressLint("Range")
    fun findKomik(komikName:String): Komik {

        // here we are creating a readable
        // variable of our database
        // as we want to read value from it
        val db = this.readableDatabase
        var simpleDateFormat=SimpleDateFormat("yyyy-MM-dd HH:mm:ss")

        // below code returns a cursor to
        // read data from the database
        var komik=Komik()
        var que="SELECT * FROM " + TABEL_KOMIK  + " WHERE "+ KOMIK_NAME+"=?"
        var res =db.rawQuery(que,arrayOf(komikName))
        res.moveToFirst();
        while(res.isAfterLast() == false) {
            komik.komikName=res.getString(res.getColumnIndex(DBHelper.KOMIK_NAME))
            komik.komikBookmark=res.getInt(res.getColumnIndex(DBHelper.KOMIK_BOOKMARK))
            komik.komikLastChapter=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_CHAPTER))
            komik.komikLastUpdate=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_UPDATE))
            komik.komikImg=res.getString(res.getColumnIndex(DBHelper.KOMIK_IMAGE))
            komik.komikImgDetail=res.getString(res.getColumnIndex(DBHelper.KOMIK_IMAGE_DETAIL))
            komik.komikUrl=res.getString(res.getColumnIndex(DBHelper.KOMIK_URL))
            komik.komikReaded=res.getInt(res.getColumnIndex(DBHelper.KOMIK_READED))
            komik.komikLastReadChapter=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_READ_CHAPTER))
            var komikReadedUpdate=res.getString(res.getColumnIndex(DBHelper.KOMIK_READED_UPDATE))
            var komikLastUpdateDate=res.getString(res.getColumnIndex(DBHelper.KOMIK_LAST_UPDATE_DATE))
            if(komikReadedUpdate!=null)
                komik.komikReadUpdate= simpleDateFormat.parse(komikReadedUpdate)
            if(komikLastUpdateDate!=null)
                komik.komikLastUpdateDate=simpleDateFormat.parse(komikLastUpdateDate)

            var listChapter= mutableListOf<Chapter>()
            var chapRes=db.rawQuery("SELECT * FROM " + TABEL_CHAPTER  + " WHERE "+ CHAPTER_ID_KOMIK+"="
                    +res.getInt(res.getColumnIndex(DBHelper.ID_COL))+"", null)
            chapRes.moveToFirst();
            while(chapRes.isAfterLast() == false) {
                var chapter=Chapter()
                chapter.chapterName=chapRes.getString(chapRes.getColumnIndex(DBHelper.CHAPTER_NAME))
                chapter.chapterUrl=chapRes.getString(chapRes.getColumnIndex(DBHelper.CHAPTER_URL))
                chapter.chapterLastUpdate=chapRes.getString(chapRes.getColumnIndex(DBHelper.CHAPTER_LAST_UPDATE))
                chapter.chapterReaded=chapRes.getInt(chapRes.getColumnIndex(DBHelper.CHAPTER_READED))
                listChapter.add(chapter)
                chapRes.moveToNext();
            }
            komik.komikListChapters.addAll(listChapter)
            res.moveToNext();
        }
        db.close()
        return komik

    }

    @SuppressLint("Range")
    fun findKomikId(komikName:String): Int {

        // here we are creating a readable
        // variable of our database
        // as we want to read value from it
        val db = this.readableDatabase

        // below code returns a cursor to
        // read data from the database
        var komikId=-1
        var res =db.rawQuery("SELECT * FROM " + TABEL_KOMIK  + " WHERE "+ KOMIK_NAME+"='"+komikName+"'", null)
        res.moveToFirst();
        while(res.isAfterLast() == false) {
            komikId=res.getInt(res.getColumnIndex(DBHelper.ID_COL))
            res.moveToNext();
        }
        db.close()
        return komikId

    }

    fun updateKomikReaded(komik:Komik){
        val valuesKomik = ContentValues()

        // we are inserting our values
        // in the form of key-value pair
        valuesKomik.put(KOMIK_NAME, komik.komikName)
        valuesKomik.put(KOMIK_BOOKMARK, komik.komikBookmark)
        valuesKomik.put(KOMIK_LAST_CHAPTER, komik.komikLastChapter)
        valuesKomik.put(KOMIK_LAST_UPDATE, komik.komikLastUpdate)
        valuesKomik.put(KOMIK_IMAGE, komik.komikImg)
        valuesKomik.put(KOMIK_IMAGE_DETAIL, komik.komikImgDetail)
        valuesKomik.put(KOMIK_URL, komik.komikUrl)
        valuesKomik.put(KOMIK_READED, 1)
        valuesKomik.put(KOMIK_LAST_READ_CHAPTER, komik.komikLastReadChapter)
        val dateFormat= SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        valuesKomik.put(KOMIK_LAST_UPDATE_DATE, dateFormat.format(komik.komikLastUpdateDate))
        valuesKomik.put(KOMIK_READED_UPDATE, dateFormat.format(Date()))


        val dbKomik=this.writableDatabase
        var res=dbKomik.update(TABEL_KOMIK,valuesKomik, KOMIK_NAME+"=?", arrayOf(komik.komikName))
        dbKomik.close()
        Log.d("DB Update Komik read",komik.komikLastReadChapter)
    }

    //Chapter

    fun addChapter(chapter:Chapter,idKomik:Int){

        // below we are creating
        // a content values variable
        val values = ContentValues()

        // we are inserting our values
        // in the form of key-value pair
        values.put(CHAPTER_ID_KOMIK, idKomik)
        values.put(CHAPTER_NAME, chapter.chapterName)
        values.put(CHAPTER_URL, chapter.chapterUrl)
        values.put(CHAPTER_LAST_UPDATE, chapter.chapterLastUpdate)
        values.put(CHAPTER_READED, chapter.chapterReaded)

        // here we are creating a
        // writable variable of
        // our database as we want to
        // insert value in our database
        val db = this.writableDatabase

        // all values are inserted into database
        db.insert(TABEL_CHAPTER, null, values)

        // at last we are
        // closing our database
        db.close()
    }

    @SuppressLint("Range")
    fun findChapter(chapterName:String,idKomik: Int): Chapter {

        // here we are creating a readable
        // variable of our database
        // as we want to read value from it
        val db = this.readableDatabase

        // below code returns a cursor to
        // read data from the database
        var chapter=Chapter()
        var res =db.rawQuery("SELECT * FROM " + TABEL_CHAPTER  + " WHERE "+ CHAPTER_NAME+"='"+chapterName+"'" +
                " AND "+ CHAPTER_ID_KOMIK  +"="+idKomik, null)
        res.moveToFirst();
        while(res.isAfterLast() == false) {
            chapter.chapterName=res.getString(res.getColumnIndex(DBHelper.CHAPTER_NAME))
            chapter.chapterUrl=res.getString(res.getColumnIndex(DBHelper.CHAPTER_URL))
            chapter.chapterLastUpdate=res.getString(res.getColumnIndex(DBHelper.CHAPTER_LAST_UPDATE))
            chapter.chapterReaded=res.getInt(res.getColumnIndex(DBHelper.CHAPTER_READED))
            res.moveToNext();
        }
        db.close()
        return chapter

    }

    fun updateChapterReaded(komikId:Int,chapter:Chapter){

        // below we are creating
        // a content values variable
        val valuesChapter = ContentValues()

        // we are inserting our values
        // in the form of key-value pair
        valuesChapter.put(CHAPTER_NAME, chapter.chapterName)
        valuesChapter.put(CHAPTER_URL, chapter.chapterUrl)
        valuesChapter.put(CHAPTER_LAST_UPDATE, chapter.chapterLastUpdate)
        valuesChapter.put(CHAPTER_READED, 1)


        // here we are creating a
        // writable variable of
        // our database as we want to
        // insert value in our database
        val db = this.writableDatabase
        val args = arrayOf<String>(komikId.toString(), chapter.chapterName)
        // all values are inserted into database
        var res=db.update(TABEL_CHAPTER,valuesChapter, CHAPTER_ID_KOMIK+"=? AND "+CHAPTER_NAME+"=?",args)

        // at last we are
        // closing our database
        db.close()
        Log.d("DB Update Chapter",res.toString())

    }
    companion object{
        // here we have defined variables for our database

        // below is variable for database name
        private val DATABASE_NAME = "KomikDB"

        // below is the variable for database version
        private val DATABASE_VERSION = 1

        // below is the variable for table name
        val TABEL_KOMIK = "tbl_komik"

        // below is the variable for id column
        val ID_COL = "id"
        val KOMIK_NAME="komikName"
        val KOMIK_BOOKMARK="komikBookmark"
        val KOMIK_LAST_CHAPTER="komikLastChapter"
        val KOMIK_LAST_UPDATE="komikLastUpdate"
        val KOMIK_IMAGE="komikImage"
        val KOMIK_IMAGE_DETAIL="komikImageDetail"
        val KOMIK_URL="komikUrl"
        val KOMIK_READED="komikReaded"
        val KOMIK_READED_UPDATE="komikReadedUpdate"
        val KOMIK_LAST_UPDATE_DATE="komikLastUpdateDate"
        val KOMIK_LAST_READ_CHAPTER="komikLastReadChapter"

        val TABEL_CHAPTER = "tbl_chapter"

        // below is the variable for id column
        val CHAPTER_ID_COL = "id"
        val CHAPTER_ID_KOMIK = "komikId"
        val CHAPTER_NAME="chapterName"
        val CHAPTER_URL="chapterUrl"
        val CHAPTER_LAST_UPDATE="chapterLastUpdate"
        val CHAPTER_READED="chapterReaded"
    }
}