package com.example.galleryapp71.db

import org.greenrobot.greendao.DaoException
import org.greenrobot.greendao.annotation.*
import kotlin.jvm.Transient

@Entity
class Photo {

    @Id(autoincrement = true)
    var id: Long? = null

    @NotNull
    var imagePath: String = ""

    var description: String = ""

    @Index
    @NotNull
    var categoryId: Long = 0

    @ToOne(joinProperty = "categoryId")
    @get:JvmName("getCategoryInternal")
    @set:JvmName("setCategoryInternal")
    var category: Category? = null

    @Generated(hash = 1916361848)
    constructor() : this(null, "", "", 0L)

    @Generated(hash = 383307524)
    constructor(id: Long?, imagePath: String, description: String, categoryId: Long) {
        this.id = id
        this.imagePath = imagePath
        this.description = description
        this.categoryId = categoryId
    }

    @field:Transient @Generated(hash = 2040040024)
    private var daoSession: DaoSession? = null

    @field:Transient @Generated(hash = 1294870530)
    private var category__resolved: Category? = null

    @Generated(hash = 1357662804)
    fun getCategory(): Category? {
        val __entity = category__resolved
        if (__entity != null) {
            return __entity
        }
        val daoSession = this.daoSession
            ?: throw DaoException("Entity is detached from DAO context")
        val dao = daoSession.categoryDao
        val otherKey = categoryId
        val __resolved = dao.load(otherKey)
        synchronized(this) {
            category__resolved = __resolved
        }
        return __resolved
    }

    @Generated(hash = 1667086846)
    fun setCategory(category: Category?) {
        synchronized(this) {
            this.category = category
            categoryId = category?.id ?: 0L
            category__resolved = null
        }
    }

    @Generated(hash = 1804246830)
    fun __setDaoSession(daoSession: DaoSession) {
        this.daoSession = daoSession
    }
}