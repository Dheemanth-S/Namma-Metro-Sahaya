package com.nammametro.sahaya

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

enum class MetroLine { PURPLE, GREEN, YELLOW }
enum class StepType { SECURITY, TOKEN, PLATFORM, BOARD, INTERCHANGE, ALIGHT, EXIT }

@Entity(tableName = "stations")
data class StationEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameKn: String,
    val line: MetroLine,
    val orderIndex: Int,
    val latitude: Double,
    val longitude: Double,
    val exitGate: String,
    val exitPhotoPath: String
)

@Entity(tableName = "saved_routes")
data class SavedRouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceId: String,
    val destinationId: String,
    val summary: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

data class RouteStep(
    val stepType: StepType,
    val photoPath: String,
    val arrowDirection: Int,
    val instructionKn: String,
    val instructionEn: String,
    val stationId: String
)

data class RoutePlan(
    val sourceId: String,
    val destinationId: String,
    val stationIds: List<String>,
    val fare: Int,
    val durationMinutes: Int,
    val interchanges: List<String>,
    val steps: List<RouteStep>
) {
    fun toWireString(): String = listOf(
        sourceId,
        destinationId,
        fare.toString(),
        durationMinutes.toString(),
        interchanges.joinToString(","),
        stationIds.joinToString(",")
    ).joinToString("|")

    companion object {
        fun fromWireString(value: String, allStations: List<StationEntity>): RoutePlan {
            val parts = value.split("|")
            val source = parts.getOrElse(0) { "" }
            val destination = parts.getOrElse(1) { "" }
            val fare = parts.getOrElse(2) { "10" }.toIntOrNull() ?: 10
            val duration = parts.getOrElse(3) { "5" }.toIntOrNull() ?: 5
            val interchanges = parts.getOrElse(4) { "" }.split(",").filter { it.isNotBlank() }
            val stations = parts.getOrElse(5) { "" }.split(",").filter { it.isNotBlank() }
            return RoutePlan(
                sourceId = source,
                destinationId = destination,
                stationIds = stations,
                fare = fare,
                durationMinutes = duration,
                interchanges = interchanges,
                steps = buildSteps(stations, interchanges, allStations)
            )
        }
    }
}

fun buildSteps(stationIds: List<String>, interchanges: List<String>, allStations: List<StationEntity>): List<RouteStep> {
    if (stationIds.isEmpty()) return emptyList()
    val byId = allStations.associateBy { it.id }
    val first = stationIds.first()
    val last = stationIds.last()
    
    val steps = mutableListOf<RouteStep>()
    val source = byId[first]
    val dest = byId[last]
    val firstLeg = boardingLeg(first, stationIds, byId)
    
    // Step 1: Security Check
    steps += RouteStep(
        stepType = StepType.SECURITY,
        photoPath = "assets/img/ai_security.png",
        arrowDirection = 0,
        instructionKn = "ನಿಲ್ದಾಣದ ಪ್ರವೇಶ ದ್ವಾರದಲ್ಲಿ ಬ್ಯಾಗ್ ತಪಾಸಣೆ ಮಾಡಿಸಿಕೊಳ್ಳಿ",
        instructionEn = "Get your bags checked at the station entrance security",
        stationId = first
    )
    
    // Step 2: Token / QR Tap
    steps += RouteStep(
        stepType = StepType.TOKEN,
        photoPath = "assets/img/ai_token_gate.png",
        arrowDirection = 0,
        instructionKn = "ಟೋಕನ್ ಅಥವಾ ಕ್ಯೂಆರ್ ಕೋಡ್ ಅನ್ನು ಗೇಟ್ ಮೇಲೆ ಟ್ಯಾಪ್ ಮಾಡಿ",
        instructionEn = "Tap your token or QR code on the entry gate sensor",
        stationId = first
    )
    
    // Determine initial line
    var currentLine = source?.line
    val initialPlatform = platformNumber(firstLeg.platformStationId, firstLeg.nextStationId, firstLeg.line, byId)
    steps += RouteStep(
        stepType = StepType.BOARD,
        photoPath = currentLine?.stationPhotoPath() ?: "assets/img/ai_platform_boarding.png",
        arrowDirection = platformArrowDirection(firstLeg.platformStationId, firstLeg.nextStationId, byId),
        instructionKn = "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ $initialPlatform ಗೆ ಹೋಗಿ. ${getLineNameKn(currentLine)} ಲೈನ್ ರೈಲು ಹತ್ತಿ",
        instructionEn = "Go to Platform $initialPlatform. Board the ${currentLine?.name ?: "Metro"} Line train",
        stationId = first
    )
    
    // Handle Interchanges
    for (interchangeId in interchanges) {
        val station = byId[interchangeId]
        val idx = stationIds.indexOf(interchangeId)
        val nextStationId = if (idx >= 0 && idx < stationIds.size - 1) stationIds[idx + 1] else null
        val nextLine = byId[nextStationId]?.line
        
        if (nextLine != null && nextLine != currentLine) {
            // Alight current train
            steps += RouteStep(
                stepType = StepType.ALIGHT,
                photoPath = "assets/img/ai_train_alight.png",
                arrowDirection = 1,
                instructionKn = "${station?.nameKn} ನಿಲ್ದಾಣದಲ್ಲಿ ರೈಲು ಇಳಿಯಿರಿ",
                instructionEn = "Alight the train at ${station?.nameEn} station",
                stationId = interchangeId
            )
            
            // Walk to next line platform
            steps += RouteStep(
                stepType = StepType.INTERCHANGE,
                photoPath = interchangePhotoPath(currentLine, nextLine),
                arrowDirection = interchangeArrowDirection(currentLine, nextLine),
                instructionKn = "${getLineNameKn(nextLine)} ಲೈನ್‌ಗೆ ಹೋಗುವ ಮಾರ್ಗಸೂಚಿ ಅನುಸರಿಸಿ",
                instructionEn = "Follow the signs to reach the ${nextLine.name} Line platform",
                stationId = interchangeId
            )
            
            // Board next line train
            val nextLeg = boardingLeg(nextStationId, stationIds, byId)
            val nextPlatform = platformNumber(nextLeg.platformStationId, nextLeg.nextStationId, nextLeg.line, byId)
            steps += RouteStep(
                stepType = StepType.BOARD,
                photoPath = nextLine.stationPhotoPath(),
                arrowDirection = platformArrowDirection(nextLeg.platformStationId, nextLeg.nextStationId, byId),
                instructionKn = "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ $nextPlatform ಗೆ ಹೋಗಿ. ${getLineNameKn(nextLine)} ಲೈನ್ ರೈಲು ಹತ್ತಿ",
                instructionEn = "Go to Platform $nextPlatform. Board the next ${nextLine.name} Line train",
                stationId = nextLeg.platformStationId
            )
            currentLine = nextLine
        }
    }
    
    // Final Alighting
    steps += RouteStep(
        stepType = StepType.ALIGHT,
        photoPath = "assets/img/ai_train_alight.png",
        arrowDirection = 1,
        instructionKn = "ನಿಮ್ಮ ನಿಲ್ದಾಣ ${dest?.nameKn} ಬಂದಾಗ ಇಳಿಯಿರಿ",
        instructionEn = "Alight the train when you reach ${dest?.nameEn}",
        stationId = last
    )
    
    // Step 6: Exit Gate
    steps += RouteStep(
        stepType = StepType.EXIT,
        photoPath = "assets/img/ai_exit_token_qr.png",
        arrowDirection = 0,
        instructionKn = "ಟೋಕನ್ ಅನ್ನು ಗೇಟ್‌ನ ರಂಧ್ರಕ್ಕೆ ಹಾಕಿ ಅಥವಾ ಕ್ಯೂಆರ್ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ ಹೊರಬನ್ನಿ",
        instructionEn = "Drop the token in the gate slot or scan QR to exit",
        stationId = last
    )
    
    return steps
}

private fun getLineNameKn(line: MetroLine?): String = when(line) {
    MetroLine.PURPLE -> "ನೇರಳೆ"
    MetroLine.GREEN -> "ಹಸಿರು"
    MetroLine.YELLOW -> "ಹಳದಿ"
    else -> "ಮೆಟ್ರೋ"
}

private fun MetroLine.stationPhotoPath(): String = when (this) {
    MetroLine.PURPLE -> "assets/img/ai_platform_purple.png"
    MetroLine.GREEN -> "assets/img/ai_platform_green.png"
    MetroLine.YELLOW -> "assets/img/ai_platform_yellow.png"
}

private data class BoardingLeg(
    val platformStationId: String,
    val nextStationId: String?,
    val line: MetroLine?
)

private fun boardingLeg(
    platformStationId: String?,
    stationIds: List<String>,
    byId: Map<String, StationEntity>
): BoardingLeg {
    val platformId = platformStationId ?: return BoardingLeg("", null, null)
    val line = byId[platformId]?.line
    val index = stationIds.indexOf(platformId)
    val nextId = stationIds
        .drop(index + 1)
        .firstOrNull { byId[it]?.line == line }
    return BoardingLeg(platformId, nextId, line)
}

private fun interchangePhotoPath(fromLine: MetroLine?, toLine: MetroLine): String = when {
    fromLine == MetroLine.GREEN && toLine == MetroLine.YELLOW -> "assets/img/ai_interchange_green_yellow.png"
    fromLine == MetroLine.YELLOW && toLine == MetroLine.GREEN -> "assets/img/ai_interchange_green_yellow.png"
    else -> "assets/img/ai_interchange_purple_green.png"
}

private fun platformNumber(
    currentStationId: String,
    nextStationId: String?,
    line: MetroLine?,
    byId: Map<String, StationEntity>
): Int {
    val current = byId[currentStationId] ?: return 1
    val next = nextStationId?.let(byId::get) ?: return 1
    val isTowardsHigherOrder = next.orderIndex > current.orderIndex
    return when (line ?: current.line) {
        MetroLine.PURPLE -> if (isTowardsHigherOrder) 1 else 2
        MetroLine.GREEN -> {
            val platform = if (isTowardsHigherOrder) 2 else 1
            if (current.nameEn == "Majestic Green") platform + 2 else platform
        }
        MetroLine.YELLOW -> if (isTowardsHigherOrder) 1 else 2
    }
}

private fun platformArrowDirection(
    currentStationId: String,
    nextStationId: String?,
    byId: Map<String, StationEntity>
): Int {
    val current = byId[currentStationId] ?: return 0
    val next = nextStationId?.let(byId::get) ?: return 0
    return if (next.orderIndex > current.orderIndex) 3 else 2
}

private fun interchangeArrowDirection(fromLine: MetroLine?, toLine: MetroLine): Int = when {
    fromLine == MetroLine.PURPLE && toLine == MetroLine.GREEN -> 3
    fromLine == MetroLine.GREEN && toLine == MetroLine.PURPLE -> 2
    fromLine == MetroLine.GREEN && toLine == MetroLine.YELLOW -> 3
    fromLine == MetroLine.YELLOW && toLine == MetroLine.GREEN -> 2
    else -> 0
}

@Dao
interface StationDao {
    @Query("SELECT * FROM stations ORDER BY line, orderIndex")
    fun observeStations(): Flow<List<StationEntity>>

    @Query("SELECT * FROM stations ORDER BY line, orderIndex")
    suspend fun getAllStations(): List<StationEntity>

    @Query("SELECT * FROM stations WHERE id = :id LIMIT 1")
    suspend fun getStation(id: String): StationEntity?

    @Query("SELECT COUNT(*) FROM stations")
    suspend fun countStations(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStations(stations: List<StationEntity>)

    @Query("DELETE FROM stations")
    suspend fun deleteAllStations()
}

@Dao
interface SavedRouteDao {
    @Insert
    suspend fun saveRoute(route: SavedRouteEntity)

    @Query("SELECT * FROM saved_routes ORDER BY savedAtMillis DESC")
    fun observeSavedRoutes(): Flow<List<SavedRouteEntity>>
}

@Database(
    entities = [StationEntity::class, SavedRouteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MetroDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
    abstract fun savedRouteDao(): SavedRouteDao
}
