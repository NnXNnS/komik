package com.ic.komik

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.ic.komik.adapter.MainKomikAdapter
import com.ic.komik.entity.Komik
import com.ic.komik.helper.DBHelper

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HistoryFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class HistoryFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null


    lateinit var grid_list_komik_history: RecyclerView
    var listKomik:MutableList<Komik> = mutableListOf()
    lateinit var mainKomikAdapter: MainKomikAdapter
    var gson= Gson()
    lateinit var mContext: Context


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_history, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        mContext=requireContext()
        grid_list_komik_history=this.requireView().findViewById(R.id.grid_list_komik_history)
//        context=this
        val db = DBHelper(requireContext(), null)
        listKomik=db.getKomiksReaded().toMutableList()
        Log.d("DB Log",listKomik.size.toString())
        mainKomikAdapter= MainKomikAdapter (listKomik)
        var gridLayoutManager= GridLayoutManager(context,3)
        grid_list_komik_history.layoutManager=gridLayoutManager
        grid_list_komik_history.adapter=mainKomikAdapter
        mainKomikAdapter.setOnClickListener(object :
            MainKomikAdapter.OnClickListener {
            override fun onClick(position: Int, model: Komik) {
                val intent = Intent((activity as MainActivity), KomikDetailActivity::class.java)
                // Passing the data to the
                // EmployeeDetails Activity
                var komik=db.findKomik(model.komikName)
                Log.d("DB Log",komik.komikImgDetail)
                var jsonModel=gson.toJson(komik)
                intent.putExtra(MainActivity.NEXT_SCREEN, jsonModel)
                startActivity(intent)
            }
        })
        mainKomikAdapter.notifyDataSetChanged()
    }

    fun refreshData(){
        Log.d("context",mContext.toString())
        val db = DBHelper(mContext, null)

        listKomik.clear()
        listKomik=db.getKomiksReaded().toMutableList()
        mainKomikAdapter.notifyDataSetChanged()
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HistoryFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HistoryFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}