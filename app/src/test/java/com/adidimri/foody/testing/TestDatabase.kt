package com.adidimri.foody.testing

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.adidimri.foody.data.local.FoodyDatabase

fun inMemoryDatabase(): FoodyDatabase =
    Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), FoodyDatabase::class.java)
        .allowMainThreadQueries()
        .build()
