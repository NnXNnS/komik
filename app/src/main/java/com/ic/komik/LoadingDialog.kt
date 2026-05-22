package com.ic.komik

import android.app.Activity
import android.app.AlertDialog
import android.view.LayoutInflater
import android.widget.TextView

class LoadingDialog(myActivity: Activity) {
    private var activity: Activity = myActivity
    private lateinit var dialog:AlertDialog
    lateinit var loadingPercent:TextView
    fun startLoadingDialog(){
        var builder:AlertDialog.Builder = AlertDialog.Builder(activity)
        var inflater:LayoutInflater = activity.layoutInflater
        var view = inflater.inflate(R.layout.activity_loading,null)
        builder.setView(view)
        builder.setCancelable(false)

        dialog=builder.create()
        dialog.show()
        loadingPercent=view.findViewById(R.id.percentage)
    }
    fun setText(text: TextView, value: String) {
        activity.runOnUiThread(Runnable { text.text = value })
    }
    fun dismissDialog(){
        dialog.dismiss()
    }
}