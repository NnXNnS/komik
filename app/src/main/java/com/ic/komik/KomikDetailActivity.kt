package com.ic.komik

import android.content.Context
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.View.OnClickListener
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.ic.komik.adapter.DetailKomikAdapter
import com.ic.komik.entity.Chapter
import com.ic.komik.entity.Komik
import com.ic.komik.helper.DBHelper


@Suppress("DEPRECATION")
class KomikDetailActivity:AppCompatActivity() {
    var gson= Gson()
    lateinit var grid_list_chapter: RecyclerView
    private lateinit var detailkomikAdapter:DetailKomikAdapter
    var listChapter:MutableList<Chapter> = mutableListOf()
    lateinit var toolbar:Toolbar
    lateinit var komik:Komik
    lateinit var btnResume: Button
    lateinit var loadingDialog: LoadingDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var komikJson=intent.getStringExtra(MainActivity.NEXT_SCREEN)
        komik=gson.fromJson(komikJson,Komik::class.java)
        setContentView(R.layout.activity_komik_detail)
        loadingDialog= LoadingDialog(this)
        loadingDialog.startLoadingDialog()
        toolbar = findViewById(R.id.xml_toolbar_detail)
        if(komik.komikBookmark==0) {
            toolbar.setNavigationIcon(R.drawable.ic_action_bookmark)
            toolbar.tag = "Bookmark"
        }else{
            toolbar.setNavigationIcon(R.drawable.ic_action_bookmarked)
            toolbar.tag = "Bookmarked"
        }
        setSupportActionBar(toolbar)
        supportActionBar?.title=komik.komikName
//        supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_action_bookmark)
        supportActionBar?.setDisplayHomeAsUpEnabled(true);
        grid_list_chapter=findViewById(R.id.grid_list_chapter)
        var txtDetailKomikTitle=findViewById<TextView>(R.id.txt_detail_komik_title)
        var imgDetailKomik=findViewById<ImageView>(R.id.image_detail_komik)

        val db = DBHelper(this, null)
        Log.d("DB Log Detail Komik",komik.komikImgDetail)
        Log.d("DB Log Detail Komik",komik.komikListChapters.size.toString())
        listChapter.addAll(komik.komikListChapters.asReversed())
        detailkomikAdapter= DetailKomikAdapter (komik,listChapter)
        var gridLayoutManager= GridLayoutManager(this,1)
        grid_list_chapter.layoutManager=gridLayoutManager
        grid_list_chapter.adapter=detailkomikAdapter

        txtDetailKomikTitle.text=komik.komikName

        detailkomikAdapter.setOnClickListener(object :
            DetailKomikAdapter.OnClickListener {
            override fun onClick(position: Int, model: Chapter,komik:Komik) {
                val intent = Intent(this@KomikDetailActivity, KomikChapterActivity::class.java)
                // Passing the data to the
                // EmployeeDetails Activity
                var jsonChapterModel=gson.toJson(model)
                var jsonModel=gson.toJson(komik)
                intent.putExtra(MainActivity.READ_SCREEN, jsonChapterModel)
                intent.putExtra(MainActivity.NEXT_SCREEN, jsonModel)
                intent.putExtra("position", position)
                startActivity(intent)
            }
        })
        onBackPressedDispatcher.addCallback(this) {
            val intent = Intent(this@KomikDetailActivity, MainActivity::class.java)
            // Passing the data to the
            // EmployeeDetails Activity
            startActivity(intent)
            finish()
        }
        GlideApp.with(this)
            .load(komik.komikImgDetail)
            .into(imgDetailKomik)
        btnResume=findViewById(R.id.btn_resume)
        btnResumeData()
        LoadListChapter(komik,detailkomikAdapter,this@KomikDetailActivity,imgDetailKomik,db,listChapter,loadingDialog,btnResume).execute()
    }
    fun btnResumeData(){
        if(komik.komikLastReadChapter==""){
        }else {
            btnResume.visibility=View.VISIBLE
            btnResume.text = komik.komikLastReadChapter
            var chapterModel =
                listChapter.find { it -> it.chapterName == komik.komikLastReadChapter }
            var pos = listChapter.indexOfFirst { it.chapterName == komik.komikLastReadChapter }
            Log.d("ini cari",pos.toString())
            btnResume.setOnClickListener(object : OnClickListener {
                override fun onClick(p0: View?) {
                    val intent = Intent(this@KomikDetailActivity, KomikChapterActivity::class.java)
                    // Passing the data to the
                    // EmployeeDetails Activity
                    var jsonChapterModel = gson.toJson(chapterModel)
                    var jsonModel = gson.toJson(komik)
                    intent.putExtra(MainActivity.READ_SCREEN, jsonChapterModel)
                    intent.putExtra(MainActivity.NEXT_SCREEN, jsonModel)
                    intent.putExtra("position", pos)
                    startActivity(intent)
                }
            })
        }
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val inflater = menuInflater
        inflater.inflate(R.menu.top_menu_detail,menu)
        return true
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                if(toolbar.tag=="Bookmark") {
                    toolbar.setNavigationIcon(R.drawable.ic_action_bookmarked)
                    toolbar.tag="Bookmarked"
                    val db = DBHelper(this, null)
                    komik.komikBookmark=1
                    db.updateKomikBookmark(komik)
                    Toast.makeText(this, "Bookmarked..!!", Toast.LENGTH_SHORT).show()
                }
                else {
                    toolbar.setNavigationIcon(R.drawable.ic_action_bookmark)
                    toolbar.tag="Bookmark"
                    val db = DBHelper(this, null)
                    komik.komikBookmark=0
                    db.updateKomikBookmark(komik)
                    Toast.makeText(this, "Remove Bookmark", Toast.LENGTH_SHORT).show()
                }
//                supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_action_bookmarked)
                return true
            }

            else -> return super.onOptionsItemSelected(item)

        }
    }
    fun backToMain(item: MenuItem){
        val intent = Intent(this@KomikDetailActivity, MainActivity::class.java)
        // Passing the data to the
        // EmployeeDetails Activity
        startActivity(intent)
    }

    class LoadListChapter(
        private val komik: Komik,
        private val detailKomikAdapter: DetailKomikAdapter,
        private val context: Context,
        private val imgView: ImageView,
        private val db: DBHelper,
        private val listChapter: MutableList<Chapter>,
        private var loadingDialog: LoadingDialog,
        private var btnResume: Button
    )
        : AsyncTask<String, Void, String>() {
        var gson= Gson()
        override fun doInBackground(vararg p0: String?): String? {
            komik.getDataFromUrl(loadingDialog)
            return null
        }

        override fun onPostExecute(result: String?) {
            for(chapter:Chapter in komik.komikListChapters.asReversed()){
                var komikFindId=db.findKomikId(komik.komikName)
                var chapterFind=db.findChapter(chapter.chapterName,komikFindId)
                if(chapterFind.chapterName==""){
                    db.addChapter(chapter,komikFindId)
//                    Log.d("DB Log","Added "+komikFindId+" "+chapter.chapterName)
                    db.updateKomikIcon(komik)
//                    Log.d("DB Log","Komik Updated "+komikFindId)
                }else{
//                    Log.d("DB Log",chapterFind.chapterName)
                }
            }
            listChapter.clear()
            listChapter.addAll(db.findKomik(komik.komikName).komikListChapters.asReversed())
            detailKomikAdapter.notifyDataSetChanged()
            GlideApp.with(context)
                .load(komik.komikImgDetail)
                .into(imgView)
            loadingDialog.dismissDialog()
            if(komik.komikLastReadChapter==""){
                Log.d("ini cari",listChapter[listChapter.size-1].chapterName)
                var chapterModel =
                    listChapter[listChapter.size-1]
                var pos = listChapter.size-1
                btnResume.text = chapterModel.chapterName
                Log.d("ini cari",pos.toString())
                btnResume.setOnClickListener(object : OnClickListener {
                    override fun onClick(p0: View?) {
                        val intent = Intent(context, KomikChapterActivity::class.java)
                        // Passing the data to the
                        // EmployeeDetails Activity
                        var jsonChapterModel = gson.toJson(chapterModel)
                        var jsonModel = gson.toJson(komik)
                        intent.putExtra(MainActivity.READ_SCREEN, jsonChapterModel)
                        intent.putExtra(MainActivity.NEXT_SCREEN, jsonModel)
                        intent.putExtra("position", pos)
                        context.startActivity(intent)
                    }
                })
            }
        }
    }
}