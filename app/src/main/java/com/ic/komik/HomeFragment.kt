package com.ic.komik

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.AsyncTask
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.ic.komik.adapter.MainKomikAdapter
import com.ic.komik.entity.Komik
import com.ic.komik.entity.Skraper
import com.ic.komik.helper.DBHelper
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent.setEventListener
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener
import java.io.IOException
import java.util.Date
import java.util.Locale


// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HomeFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class HomeFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    val skraper = Skraper()
    lateinit var grid_list_komik: RecyclerView
    var listKomik: MutableList<Komik> = mutableListOf()
    lateinit var mainKomikAdapter: MainKomikAdapter
    var gson = Gson()
    lateinit var mContext: Context
    lateinit var searchView: SearchView
    var searchList: MutableList<Komik> = mutableListOf()
    lateinit var loadingDialog: LoadingDialog
    lateinit var renewUrlDialog: RenewUrlDialog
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

        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        mContext = requireContext()
        val main = activity as MainActivity?
        loadingDialog = LoadingDialog(main!!)
        skraper.urlKomik=skraper.getCheckDataUrl(mContext)
        renewUrlDialog = RenewUrlDialog(main,skraper)
        grid_list_komik = this.requireView().findViewById(R.id.grid_list_komik)
        searchView = this.requireView().findViewById(R.id.txt_search)
//        context=this
        val db = DBHelper(requireContext(), null)
        listKomik = db.getKomiks().toMutableList()
        searchList.addAll(listKomik)
        mainKomikAdapter = MainKomikAdapter(searchList)
        var gridLayoutManager = GridLayoutManager(context, 3)
        grid_list_komik.layoutManager = gridLayoutManager
        grid_list_komik.adapter = mainKomikAdapter
        mainKomikAdapter.setOnClickListener(object :
            MainKomikAdapter.OnClickListener {
            override fun onClick(position: Int, model: Komik) {
                val intent = Intent((activity as MainActivity), KomikDetailActivity::class.java)
                // Passing the data to the
                // EmployeeDetails Activity
                var komik = db.findKomik(model.komikName)
                Log.d("DB Log", komik.komikImgDetail)
                var jsonModel = gson.toJson(komik)
                intent.putExtra(MainActivity.NEXT_SCREEN, jsonModel)
                startActivity(intent)
            }
        })
        loadingDialog.startLoadingDialog()
        LoadListKomik(
            skraper,
            mainKomikAdapter,
            db,
            listKomik,
            requireContext(),
            searchList,
            loadingDialog,
            renewUrlDialog
        ).execute()
        searchView.clearFocus()
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(p0: String?): Boolean {
                searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(p0: String?): Boolean {
                searchList.clear()
                val searchText = p0!!.toLowerCase(Locale.getDefault())
                if (searchText.isNotEmpty()) {
                    listKomik.forEach {
                        if (it.komikName.toLowerCase(Locale.getDefault()).contains(searchText)) {
                            searchList.add(it)
                        }
                    }
                    grid_list_komik.adapter!!.notifyDataSetChanged()
                } else {
                    searchList.clear()
                    searchList.addAll(listKomik)
                    grid_list_komik.adapter!!.notifyDataSetChanged()
                }
                return false
            }

        })
        setEventListener(
            requireActivity(),
            object : KeyboardVisibilityEventListener {
                override fun onVisibilityChanged(isOpen: Boolean) {
                    if (!isOpen) {
//                        Toast.makeText(context,"keyboard close",Toast.LENGTH_LONG).show()
                        searchView.clearFocus()

                    }
                }
            })
    }

    fun refreshData() {
        Log.d("context", mContext.toString())
        val db = DBHelper(mContext, null)
        Toast.makeText(mContext, "Reload", Toast.LENGTH_LONG).show()
        searchView.setQuery("", false);
        searchView.clearFocus()
        skraper.listKomiks.clear()
//        mainKomikAdapter.notifyDataSetChanged()
        loadingDialog.startLoadingDialog()
        LoadListKomik(
            skraper,
            mainKomikAdapter,
            db,
            listKomik,
            mContext,
            searchList,
            loadingDialog,
            renewUrlDialog
        ).execute()
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HomeFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HomeFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    class LoadListKomik(
        private val skraper: Skraper,
        private val mainKomikAdapter: MainKomikAdapter,
        private val db: DBHelper,
        private var listKomik: MutableList<Komik>,
        private var context: Context,
        private var searchList: MutableList<Komik>,
        private var loadingDialog: LoadingDialog,
        private var renewUrlDialog: RenewUrlDialog
    ) : AsyncTask<String, Void, String>() {
        private var errorCheck = true
        override fun doInBackground(vararg p0: String?): String? {
            try {
                var i = 0
                while (i < 5) {
                    var listKomik = skraper.getDataFromUrl()
                    skraper.getData(listKomik, loadingDialog)
                    skraper.page++
                    i++
                }
                skraper.page = skraper.page - i
                errorCheck = false
            } catch (e: IOException) {
                Log.d("error", e.message!!)
                errorCheck = true
            }
            return null
        }

        @SuppressLint("Range")
        override fun onPostExecute(result: String?) {
            for (komik: Komik in skraper.listKomiks.asReversed()) {
                var komikFind = db.findKomik(komik.komikName)
                if (komikFind.komikName == "") {
                    db.addKomik(komik)
//                    Log.d("DB Log","Added")
                } else {
                    komik.komikBookmark = komikFind.komikBookmark
                    komik.komikReaded = komikFind.komikReaded
                    komik.komikLastReadChapter = komikFind.komikLastReadChapter
                    if (komik.komikLastChapter == komikFind.komikLastChapter) {
                        komik.komikLastUpdateDate = komikFind.komikLastUpdateDate
                    } else {
                        komik.komikLastUpdateDate = Date()
//        komik.komikLastUpdateDate=Date()
                        var cal = Calendar.getInstance()
                        cal.time = komik.komikLastUpdateDate
                        Log.d("last update", komik.komikLastUpdate)
                        if (komik.komikLastUpdate.toLowerCase().contains("minggu")) {
                            var indays = (komik.komikLastUpdate.filter { it.isDigit() }.toInt()) * 7
                            Log.d("Check ini " + komik.komikName, indays.toString())
                            cal.add(Calendar.DAY_OF_MONTH, -indays)
                            komik.komikLastUpdateDate = cal.time
                        } else if (komik.komikLastUpdate.toLowerCase().contains("min")) {
                            cal.add(
                                Calendar.MINUTE,
                                -(komik.komikLastUpdate.filter { it.isDigit() }.toInt())
                            )
                            komik.komikLastUpdateDate = cal.time
                        } else if (komik.komikLastUpdate.toLowerCase().contains("jam")) {
                            cal.add(
                                Calendar.HOUR,
                                -(komik.komikLastUpdate.filter { it.isDigit() }.toInt())
                            )
                            komik.komikLastUpdateDate = cal.time
                        } else if (komik.komikLastUpdate.toLowerCase().contains("hari")) {
                            cal.add(
                                Calendar.DAY_OF_MONTH,
                                -(komik.komikLastUpdate.filter { it.isDigit() }.toInt())
                            )
                            komik.komikLastUpdateDate = cal.time
                        } else if (komik.komikLastUpdate.toLowerCase().contains("bulan")) {
                            cal.add(
                                Calendar.MONTH,
                                -(komik.komikLastUpdate.filter { it.isDigit() }.toInt())
                            )
                            komik.komikLastUpdateDate = cal.time
                        } else if (komik.komikLastUpdate.toLowerCase().contains("tahun")) {
                            cal.add(
                                Calendar.YEAR,
                                -(komik.komikLastUpdate.filter { it.isDigit() }.toInt())
                            )
                            komik.komikLastUpdateDate = cal.time
                        }
                    }
                    db.updateKomikChapter(komik)
                    Log.d("DB Log", komik.komikName + " " + komik.komikReaded)
                }
            }
            listKomik.clear()
            searchList.clear()
            listKomik.addAll(db.getKomiks())
            searchList.addAll(listKomik)
//            Log.d("DB Log",listKomik.size.toString())
            mainKomikAdapter.notifyDataSetChanged()
            loadingDialog.dismissDialog()
            if (errorCheck) {
                renewUrlDialog.startLoadingDialog()
                renewUrlDialog.txtRenewUrl.setText(skraper.urlKomik)
                Toast.makeText(context, "Read Data Error", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "Read Data Done", Toast.LENGTH_LONG).show()
            }
        }
    }
}