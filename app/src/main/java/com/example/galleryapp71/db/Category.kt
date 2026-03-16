package com.example.galleryapp71.db

import org.greenrobot.greendao.DaoException
import org.greenrobot.greendao.annotation.*
import java.io.Serializable
import kotlin.jvm.Transient

@Entity
class Category : Serializable {

    @Id(autoincrement = true)
    var id: Long? = null

    @Unique
    @NotNull
    var name: String = ""

    @NotNull
    var privacy: String = ""

    // Связь с фотографиями - используем @get:JvmName
    @ToMany(referencedJoinProperty = "categoryId")
    @get:JvmName("getPhotosInternal")
    var photos: List<Photo>? = null

    // --- Конструкторы ---
    @Generated(hash = 1756515024)
    constructor()

    @Generated(hash = 2108740578)
    constructor(id: Long?, name: String, privacy: String) {
        this.id = id
        this.name = name
        this.privacy = privacy
    }

    // --- Служебные поля GreenDAO ---
    @field:Transient @Generated(hash = 2040040024)
    private var daoSession: DaoSession? = null

    @field:Transient @Generated(hash = 186636372)
    private var myDao: CategoryDao? = null

    // --- Метод для получения связанных фото ---
    fun getPhotos(): List<Photo> {
        if (photos == null) {
            val dao = myDao
                ?: throw DaoException("Entity is detached from DAO context")

            val newPhotos = dao._queryCategory_Photos(id)
            photos = newPhotos
        }
        return photos!!
    }

    // --- CRUD методы ---
    @Generated(hash = 128553479)
    fun delete() {
        if (myDao == null) {
            throw DaoException("Entity is detached from DAO context")
        }
        myDao!!.delete(this)
    }

    @Generated(hash = 1933414484)
    fun update() {
        if (myDao == null) {
            throw DaoException("Entity is detached from DAO context")
        }
        myDao!!.update(this)
    }

    @Generated(hash = 1972068434)
    fun refresh() {
        if (myDao == null) {
            throw DaoException("Entity is detached from DAO context")
        }
        myDao!!.refresh(this)
    }

    // --- Инициализация DAO сессии ---
    @Generated(hash = 86603028)
    fun __setDaoSession(daoSession: DaoSession) {
        this.daoSession = daoSession
        myDao = if (daoSession != null) daoSession.categoryDao else null
    }
}