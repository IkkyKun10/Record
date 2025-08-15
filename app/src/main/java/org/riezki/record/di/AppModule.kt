package org.riezki.record.di

import android.content.Context
import androidx.room.Room
import org.riezki.record.core.data.local.data_store.SenpressDataStoreImpl
import org.riezki.record.core.data.local.db.SenpressDb
import org.riezki.record.core.domain.local_persistent.SenpressDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSenpressDataStore(@ApplicationContext context: Context) : SenpressDataStore {
        return SenpressDataStoreImpl(context)
    }

    @Provides
    @Singleton
    fun provideSenpressDb(@ApplicationContext context: Context) : SenpressDb {
        return Room.databaseBuilder(
            context,
            SenpressDb::class.java,
            "record.db"
        ).fallbackToDestructiveMigration()
            .build()
    }

//    @Singleton
//    @Provides
//    fun providesHttpClient() : HttpClient {
//        return HttpClient(OkHttp) {
//            install(Logging) {
//                logger = object : io.ktor.client.plugins.logging.Logger {
//                    override fun log(message: String) {
//                        Log.d("HTTP Client", message)
//                    }
//                }
//            }
//            install(WebSockets)
//            install(ContentNegotiation) {
//                json(Json {
//                    prettyPrint = true
//                    isLenient = true
//                    ignoreUnknownKeys = true
//                    encodeDefaults = true
//                })
//            }
//        }
//    }
//
//    @Provides
//    @Singleton
//    fun provideWebSocketDataSource(httpClient: HttpClient) : RemoteDataSource {
//        return WebSocketDataSource(httpClient)
//    }

//    @Provides
//    @Singleton
//    fun provideApiClient(httpClient: HttpClient) : ApiClient {
//        return ApiClient(httpClient)
//    }
//
//    @Provides
//    @Singleton
//    fun provideLocationManager(@ApplicationContext context: Context) : ILocationManager {
//        return LocationAndroidTracker(context)
//    }

}