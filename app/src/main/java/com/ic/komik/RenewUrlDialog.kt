package com.ic.komik

import android.app.Activity
import android.app.AlertDialog
import android.os.AsyncTask
import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import android.widget.TextView
import com.google.android.material.textfield.TextInputEditText
import com.ic.komik.entity.Skraper
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class RenewUrlDialog(myActivity: Activity, mSkraper: Skraper) {
    private var activity: Activity = myActivity
    private var skraper: Skraper = mSkraper
    private lateinit var dialog: AlertDialog
    lateinit var txtRenewUrl: TextInputEditText
    lateinit var btnCancel: Button
    lateinit var btnSave: Button
    var fileName = "urlPath.txt"
    var filePath = "urlDir"
    fun startLoadingDialog() {
        var builder: AlertDialog.Builder = AlertDialog.Builder(activity)
        var inflater: LayoutInflater = activity.layoutInflater
        var view = inflater.inflate(R.layout.activity_renew_file, null)
        builder.setView(view)
        builder.setCancelable(false)

        dialog = builder.create()
        dialog.show()
        txtRenewUrl = view.findViewById(R.id.txt_renew_url)
        btnCancel = view.findViewById(R.id.btn_renew_cancel)
        btnSave = view.findViewById(R.id.btn_renew_save)
        btnCancel.setOnClickListener {
            dismissDialog()
        }
        btnSave.setOnClickListener {
            saveData(txtRenewUrl.text.toString())
            dismissDialog()
        }
        LoadNewURL(skraper).execute()
    }

    fun saveData(urlNewFile: String) {
        var urlFile = File(activity.getExternalFilesDir(filePath), fileName)
        var fos = FileOutputStream(urlFile)
        fos.write(urlNewFile.toByteArray())
        skraper.urlKomik=urlNewFile
    }

    fun setText(text: TextView, value: String) {
        activity.runOnUiThread(Runnable { text.text = value })
    }

    fun dismissDialog() {
        dialog.dismiss()
    }
    class LoadNewURL(
        private val skraper: Skraper
        ): AsyncTask<String, Void, String>() {
        override fun doInBackground(vararg p0: String?): String? {
            try {
                skraper.getNewUrl()
            } catch (e: IOException) {
                Log.d("error", e.message!!)
            }
            return null
        }

    }
}