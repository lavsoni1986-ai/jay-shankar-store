package com.bharatos.jayshankarstore

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.bharatos.jayshankarstore.data.local.AppDatabase
import com.bharatos.jayshankarstore.data.remote.NetworkModule
import com.bharatos.jayshankarstore.data.repository.StoreRepository

class JayShankarApp : Application(), ImageLoaderFactory {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }

    val repository: StoreRepository by lazy {
        StoreRepository(
            api = NetworkModule.apiService,
            storeDao = database.storeDao()
        )
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(40L * 1024 * 1024)
                    .build()
            }
            .crossfade(true)
            .build()
    }
}
