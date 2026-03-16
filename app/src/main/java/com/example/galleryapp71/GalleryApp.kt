package com.example.galleryapp71

import android.app.Application
import android.database.sqlite.SQLiteDatabase
import com.example.galleryapp71.db.DaoMaster
import com.example.galleryapp71.db.DaoSession

class GalleryApp : Application() {

    companion object {
        lateinit var instance: GalleryApp
            private set
    }

    lateinit var daoSession: DaoSession

    override fun onCreate() {
        super.onCreate()
        instance = this
        initGreenDAO()
    }

    private fun initGreenDAO() {
        val helper = DaoMaster.DevOpenHelper(this, "gallery-db")
        val db: SQLiteDatabase = helper.writableDatabase

        val daoMaster = DaoMaster(db)

        daoSession = daoMaster.newSession()
    }
}