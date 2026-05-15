package com.nammametro.sahaya

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import kotlin.math.pow
import kotlin.math.sqrt

class MetroRepository private constructor(private val db: MetroDatabase) {
    val stations: Flow<List<StationEntity>> = db.stationDao().observeStations()

    suspend fun ensureSeeded() {
        val count = db.stationDao().countStations()
        if (count != MetroSeed.stations.size) {
            db.stationDao().deleteAllStations()
            db.stationDao().insertStations(MetroSeed.stations)
        }
    }

    suspend fun buildRoute(sourceId: String, destinationId: String): RoutePlan {
        ensureSeeded()
        return DijkstraRouteEngine(db.stationDao().getAllStations()).route(sourceId, destinationId)
    }

    suspend fun station(id: String): StationEntity? = db.stationDao().getStation(id)

    suspend fun nearestStation(latitude: Double, longitude: Double): StationEntity? {
        ensureSeeded()
        return db.stationDao().getAllStations().minByOrNull {
            sqrt((it.latitude - latitude).pow(2) + (it.longitude - longitude).pow(2))
        }
    }

    suspend fun saveRoute(route: RoutePlan) {
        db.savedRouteDao().saveRoute(
            SavedRouteEntity(
                sourceId = route.sourceId,
                destinationId = route.destinationId,
                summary = "₹${route.fare} • ${route.durationMinutes} min"
            )
        )
    }

    companion object {
        @Volatile private var instance: MetroRepository? = null

        fun get(context: Context): MetroRepository = instance ?: synchronized(this) {
            instance ?: MetroRepository(
                Room.databaseBuilder(
                    context.applicationContext,
                    MetroDatabase::class.java,
                    "namma_metro_sahaya.db"
                ).fallbackToDestructiveMigration().build()
            ).also { instance = it }
        }
    }
}
