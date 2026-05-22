package com.ic.komik

import android.annotation.SuppressLint
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.ic.komik.MainActivity.Companion.NEXT_SCREEN
import com.ic.komik.adapter.DetailImageAdapter
import com.ic.komik.entity.Chapter
import com.ic.komik.entity.Komik
import com.ic.komik.helper.DBHelper


class KomikChapterActivity: AppCompatActivity() {
    var gson= Gson()
    lateinit var grid_list_image: RecyclerView
    lateinit var komik: Komik
    var position:Int = 0
    private lateinit var detailImageAdapter: DetailImageAdapter
    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        position=intent.getIntExtra("position",0)
        Log.d("ini cari 2",position.toString())
        var chapterImageJson=intent.getStringExtra(MainActivity.READ_SCREEN)
        var komikJson=intent.getStringExtra(MainActivity.NEXT_SCREEN)
        var chapterImage=gson.fromJson(chapterImageJson, Chapter::class.java)
        komik=gson.fromJson(komikJson, Komik::class.java)
        setContentView(R.layout.activity_komik_chapter)
        val toolbar = findViewById<Toolbar>(R.id.xml_toolbar_detail)
        setSupportActionBar(toolbar)
        supportActionBar?.title=chapterImage.chapterName
        grid_list_image=findViewById(R.id.grid_list_chapter_image)
        detailImageAdapter= DetailImageAdapter (chapterImage.chapterListImage)
        var gridLayoutManager= GridLayoutManager(this,1)
        grid_list_image.layoutManager=gridLayoutManager
        grid_list_image.adapter=detailImageAdapter
        onBackPressedDispatcher.addCallback(this) {

        }
        val db = DBHelper(this, null)
        var komikId=db.findKomikId(komik.komikName)
        db.updateChapterReaded(komikId,chapterImage)
        komik.komikLastReadChapter=chapterImage.chapterName
        db.updateKomikReaded(komik)
        val upCountDownTimer: CountDownTimer = object : CountDownTimer(Long.MAX_VALUE, 500) {
            override fun onTick(l: Long) {
                grid_list_image.smoothScrollBy(0,grid_list_image.scrollY+100)
            }

            override fun onFinish() {}
        }
        var scrollDown=findViewById<FloatingActionButton>(R.id.scroll_down_btn)
        scrollDown.setOnTouchListener(View.OnTouchListener { view, event ->
            when(event.action){
                MotionEvent.ACTION_DOWN->{
                    upCountDownTimer.start()
                }
                MotionEvent.ACTION_UP->{
                    upCountDownTimer.cancel();
                }
            }
            return@OnTouchListener true
        })
        LoadListImage(chapterImage,detailImageAdapter).execute()

    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val inflater = menuInflater
        inflater.inflate(R.menu.top_menu_chapter_detail,menu)
        return true
    }
    fun refreshData(item:MenuItem){
        Toast.makeText(this,"Reload",Toast.LENGTH_LONG).show()
        detailImageAdapter.notifyDataSetChanged()
    }
    @Suppress("DEPRECATION")
    fun backToListChapter(view: View){
        val intent = Intent(this@KomikChapterActivity, KomikDetailActivity::class.java)
        // Passing the data to the
        // EmployeeDetails Activity
        var jsonModel=gson.toJson(komik)
        intent.putExtra(NEXT_SCREEN, jsonModel)
        startActivity(intent)
    }
    @Suppress("DEPRECATION")
    fun previousChapter(view: View){
        if(position!=komik.komikListChapters.size-1) {
            val intent = Intent(this@KomikChapterActivity, KomikChapterActivity::class.java)
            // Passing the data to the
            // EmployeeDetails Activity
            position++
            var jsonChapterModel = gson.toJson(komik.komikListChapters[position])
            var jsonModel = gson.toJson(komik)
            intent.putExtra(MainActivity.READ_SCREEN, jsonChapterModel)
            intent.putExtra(MainActivity.NEXT_SCREEN, jsonModel)
            intent.putExtra("position", position)
            startActivity(intent)
        }
        else{
            Toast.makeText(this,"First Chapter",Toast.LENGTH_LONG).show()
        }
    }
    @Suppress("DEPRECATION")
    fun nextChapter(view: View){
        if(position!=0) {
            val intent = Intent(this@KomikChapterActivity, KomikChapterActivity::class.java)
            // Passing the data to the
            // EmployeeDetails Activity
            position--
            var jsonChapterModel = gson.toJson(komik.komikListChapters[position])
            var jsonModel = gson.toJson(komik)
            intent.putExtra(MainActivity.READ_SCREEN, jsonChapterModel)
            intent.putExtra(MainActivity.NEXT_SCREEN, jsonModel)
            intent.putExtra("position", position)
            startActivity(intent)
        }
        else{
            Toast.makeText(this,"Last Chapter",Toast.LENGTH_LONG).show()
        }
    }

    fun scrollDown(view: View){
//        Toast.makeText(this,"Scrool Down",Toast.LENGTH_LONG).show()
        grid_list_image.smoothScrollBy(0,grid_list_image.scrollY+100);
    }
    class LoadListImage(
        private val chapter: Chapter,
        private val detailImageAdapter: DetailImageAdapter
    )
        : AsyncTask<String, Void, String>() {
        override fun doInBackground(vararg p0: String?): String? {
            chapter.getDataImage()
            return null
        }

        override fun onPostExecute(result: String?) {
            detailImageAdapter.notifyDataSetChanged()
        }
    }

    fun backToMain(view: View) {}
}