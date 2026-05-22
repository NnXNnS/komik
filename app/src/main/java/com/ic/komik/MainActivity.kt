package com.ic.komik

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.get
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.gson.Gson
import com.ic.komik.adapter.FragmentPageAdapter
import com.ic.komik.adapter.MainKomikAdapter
import com.ic.komik.entity.Komik
import com.ic.komik.entity.Skraper


class MainActivity : AppCompatActivity() {
    lateinit var grid_list_komik:RecyclerView
    var gson= Gson()
    val skraper= Skraper()
    lateinit var context:Context
    var listKomik:MutableList<Komik> = mutableListOf()
    lateinit var mainKomikAdapter:MainKomikAdapter

    lateinit var tabLayout:TabLayout
    lateinit var viewPager:ViewPager2
    lateinit var fragmentAdapter:FragmentPageAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)


        //set tab layout
        tabLayout=findViewById(R.id.tabLayout)
        viewPager=findViewById(R.id.viewPager)
        fragmentAdapter= FragmentPageAdapter(supportFragmentManager,lifecycle)
        tabLayout.addTab(tabLayout.newTab().setText("HOME"))
        tabLayout.addTab(tabLayout.newTab().setText("HISTORY"))
        tabLayout.addTab(tabLayout.newTab().setText("BOOKMARK"))
        viewPager.adapter=fragmentAdapter
        tabLayout.addOnTabSelectedListener(object :TabLayout.OnTabSelectedListener{
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if(tab!=null)
                    viewPager.currentItem=tab.position
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }


        })
        viewPager.registerOnPageChangeCallback(object:ViewPager2.OnPageChangeCallback(){
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                tabLayout.selectTab(tabLayout.getTabAt(position))
            }
        })
        //set toolbar
        val toolbar = findViewById<Toolbar>(R.id.xml_toolbar_main)
        setSupportActionBar(toolbar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        onBackPressedDispatcher.addCallback(this) {

        }
    }
    companion object{
        val NEXT_SCREEN="details_screen"
        val READ_SCREEN="reads_screen"
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val inflater = menuInflater
        inflater.inflate(R.menu.top_menu,menu)
        return true
    }
    @Suppress("DEPRECATION")
    fun refreshData(item:MenuItem){
        val fm: FragmentManager = supportFragmentManager
        var homeFragment = fm.findFragmentByTag("f0") as HomeFragment
        homeFragment.refreshData()
        if(fm.findFragmentByTag("f1")!=null) {
            var historyFragment = fm.findFragmentByTag("f1") as HistoryFragment
        }
    }
}