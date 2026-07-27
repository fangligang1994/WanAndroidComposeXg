package com.xiaogang.wanandroid.model.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.xiaogang.wanandroid.model.bean.Article
import com.xiaogang.wanandroid.model.bean.Tag

/**
 * 
 */
@Database(entities = [Article::class, Tag::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun readHistoryDao(): ReadHistoryDao
}