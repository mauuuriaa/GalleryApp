package com.example.galleryapp71.db;

import java.util.Map;

import org.greenrobot.greendao.AbstractDao;
import org.greenrobot.greendao.AbstractDaoSession;
import org.greenrobot.greendao.database.Database;
import org.greenrobot.greendao.identityscope.IdentityScopeType;
import org.greenrobot.greendao.internal.DaoConfig;

import com.example.galleryapp71.db.Category;
import com.example.galleryapp71.db.Photo;

import com.example.galleryapp71.db.CategoryDao;
import com.example.galleryapp71.db.PhotoDao;

public class DaoSession extends AbstractDaoSession {

    private final DaoConfig categoryDaoConfig;
    private final DaoConfig photoDaoConfig;

    private final CategoryDao categoryDao;
    private final PhotoDao photoDao;

    public DaoSession(Database db, IdentityScopeType type, Map<Class<? extends AbstractDao<?, ?>>, DaoConfig>
            daoConfigMap) {
        super(db);

        categoryDaoConfig = daoConfigMap.get(CategoryDao.class).clone();
        categoryDaoConfig.initIdentityScope(type);

        photoDaoConfig = daoConfigMap.get(PhotoDao.class).clone();
        photoDaoConfig.initIdentityScope(type);

        categoryDao = new CategoryDao(categoryDaoConfig, this);
        photoDao = new PhotoDao(photoDaoConfig, this);

        registerDao(Category.class, categoryDao);
        registerDao(Photo.class, photoDao);
    }

    public void clear() {
        categoryDaoConfig.clearIdentityScope();
        photoDaoConfig.clearIdentityScope();
    }

    public CategoryDao getCategoryDao() {
        return categoryDao;
    }

    public PhotoDao getPhotoDao() {
        return photoDao;
    }

}