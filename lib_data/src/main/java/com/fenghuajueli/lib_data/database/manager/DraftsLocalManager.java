package com.fenghuajueli.lib_data.database.manager;

import android.content.Context;

import com.fenghuajueli.lib_data.database.DaoManager;
import com.fenghuajueli.lib_data.entity.db.DraftRecordEntity;
import com.fenghuajueli.lib_data.entity.db.DraftRecordEntityDao;

import java.util.List;

/**
 * 草稿箱记录表
 */
public class DraftsLocalManager {
    private DaoManager manager;

    public DraftsLocalManager(Context context) {
        manager = DaoManager.getInstance();
        manager.init(context);
    }


    public boolean insertData(DraftRecordEntity draftRecordEntity) {
        return manager.getDaoSession().insertOrReplace(draftRecordEntity) != -1;
    }

    /**
     * 插入多条记录，需要开辟新的线程
     *
     * @param draftRecordEntityList
     * @return flag
     **/
    public boolean insertList(final List<DraftRecordEntity> draftRecordEntityList) {
        boolean flag = false;
        try {
            manager.getDaoSession().runInTx(() -> {
                for (DraftRecordEntity draftRecordEntity : draftRecordEntityList) {
                    manager.getDaoSession().insertOrReplace(draftRecordEntity);
                }
            });
            flag = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }


    public boolean updateData(DraftRecordEntity draftRecordEntity) {
        boolean flag = false;
        try {
            manager.getDaoSession().update(draftRecordEntity);
            flag = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }

    /**
     * @param draftRecordEntity
     * @return flag
     */
    public boolean delete(DraftRecordEntity draftRecordEntity) {
        boolean flag = false;
        try {
            manager.getDaoSession().delete(draftRecordEntity);
            flag = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }


    public void deleteAll(Class cls) {
        manager.getDaoSession().deleteAll(cls);
    }

    /**
     * 返回多行记录 * * @return
     */
    public List<DraftRecordEntity> listAll() {
        return manager.getDaoSession().getDraftRecordEntityDao().queryBuilder().orderDesc(DraftRecordEntityDao.Properties.ModifyTime).list();
    }

    /**
     * 按照主键返回单行记录 * * @param key * @return
     */
    public DraftRecordEntity getOneData(long key) {
        return manager.getDaoSession().load(DraftRecordEntity.class, key);
    }

    /**
     * 查询短语表中所有数据
     */
    public List<DraftRecordEntity> queryAll() {
        return manager.getDaoSession().loadAll(DraftRecordEntity.class);
    }


}
