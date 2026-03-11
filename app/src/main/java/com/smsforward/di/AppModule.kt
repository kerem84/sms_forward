package com.smsforward.di

import android.content.Context
import androidx.room.Room
import com.smsforward.data.local.AppDatabase
import com.smsforward.data.local.dao.ForwardingRuleDao
import com.smsforward.data.local.dao.MessageLogDao
import com.smsforward.data.local.dao.SmtpConfigDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "sms_forward.db"
        ).build()
    }

    @Provides
    fun provideForwardingRuleDao(db: AppDatabase): ForwardingRuleDao = db.forwardingRuleDao()

    @Provides
    fun provideMessageLogDao(db: AppDatabase): MessageLogDao = db.messageLogDao()

    @Provides
    fun provideSmtpConfigDao(db: AppDatabase): SmtpConfigDao = db.smtpConfigDao()
}
