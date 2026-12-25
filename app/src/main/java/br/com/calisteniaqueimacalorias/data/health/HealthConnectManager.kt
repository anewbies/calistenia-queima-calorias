package br.com.calisteniaqueimacalorias.data.health

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.result.contract.ActivityResultContract
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Energy
import java.time.Instant
import java.time.ZoneId

enum class HealthConnectAvailability {
    AVAILABLE,
    NOT_INSTALLED,
    NOT_SUPPORTED
}

data class HealthConnectStatus(
    val availability: HealthConnectAvailability = HealthConnectAvailability.NOT_SUPPORTED,
    val hasWritePermissions: Boolean = false,
    val hasWeightReadPermission: Boolean = false
)

/**
 * Gerencia a integração 100% local com o Health Connect do Android,
 * permitindo que Google Fit, Samsung Health e outros apps sincronizem automaticamente
 * os treinos de calistenia e as calorias estimadas.
 */
class HealthConnectManager(private val context: Context) {

    fun checkAvailability(): HealthConnectAvailability {
        val status = runCatching {
            HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE_NAME)
        }.getOrDefault(HealthConnectClient.SDK_UNAVAILABLE)

        return when (status) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED ->
                HealthConnectAvailability.NOT_INSTALLED
            else -> HealthConnectAvailability.NOT_SUPPORTED
        }
    }

    private fun getClientOrNull(): HealthConnectClient? {
        if (checkAvailability() != HealthConnectAvailability.AVAILABLE) return null
        return runCatching { HealthConnectClient.getOrCreate(context) }.getOrNull()
    }

    fun createPermissionsContract(): ActivityResultContract<Set<String>, Set<String>> {
        return PermissionController.createRequestPermissionResultContract()
    }

    suspend fun getStatus(): HealthConnectStatus {
        val availability = checkAvailability()
        if (availability != HealthConnectAvailability.AVAILABLE) {
            return HealthConnectStatus(availability = availability)
        }
        val client = getClientOrNull()
            ?: return HealthConnectStatus(availability = HealthConnectAvailability.NOT_SUPPORTED)

        val granted = runCatching {
            client.permissionController.getGrantedPermissions()
        }.getOrDefault(emptySet())

        return HealthConnectStatus(
            availability = availability,
            hasWritePermissions = granted.containsAll(WRITE_PERMISSIONS),
            hasWeightReadPermission = granted.contains(WEIGHT_READ_PERMISSION)
        )
    }

    /**
     * Grava a sessão de treino de calistenia e as calorias estimadas no Health Connect.
     */
    suspend fun writeWorkoutSession(
        circuitName: String,
        startTimeMillis: Long,
        endTimeMillis: Long,
        estimatedKcal: Double,
        exercisesCompleted: Int
    ): Result<Unit> = runCatching {
        val client = getClientOrNull()
            ?: error("Health Connect não está disponível neste aparelho.")

        val granted = client.permissionController.getGrantedPermissions()
        if (!granted.containsAll(WRITE_PERMISSIONS)) {
            error("Permissões de escrita no Health Connect não foram concedidas.")
        }

        val safeEndMillis = endTimeMillis.coerceAtLeast(startTimeMillis + 1000L)
        val startInstant = Instant.ofEpochMilli(startTimeMillis)
        val endInstant = Instant.ofEpochMilli(safeEndMillis)
        val zoneId = ZoneId.systemDefault()
        val startOffset = zoneId.rules.getOffset(startInstant)
        val endOffset = zoneId.rules.getOffset(endInstant)

        val records = buildList {
            add(
                ExerciseSessionRecord(
                    startTime = startInstant,
                    startZoneOffset = startOffset,
                    endTime = endInstant,
                    endZoneOffset = endOffset,
                    metadata = Metadata.manualEntry(),
                    exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_CALISTHENICS,
                    title = circuitName,
                    notes = "Calistenia Queima Calorias • $exercisesCompleted etapas concluídas"
                )
            )
            if (estimatedKcal > 0.0) {
                add(
                    TotalCaloriesBurnedRecord(
                        startTime = startInstant,
                        startZoneOffset = startOffset,
                        endTime = endInstant,
                        endZoneOffset = endOffset,
                        energy = Energy.kilocalories(estimatedKcal),
                        metadata = Metadata.manualEntry()
                    )
                )
            }
        }

        client.insertRecords(records)
    }

    /**
     * Lê o peso corporal mais recente salvo no Health Connect (em kg), caso autorizado pelo usuário.
     */
    suspend fun readLatestWeightKg(): Result<Double?> = runCatching {
        val client = getClientOrNull()
            ?: error("Health Connect não está disponível neste aparelho.")

        val granted = client.permissionController.getGrantedPermissions()
        if (!granted.contains(WEIGHT_READ_PERMISSION)) {
            error("Permissão de leitura de peso não concedida.")
        }

        val request = ReadRecordsRequest(
            recordType = WeightRecord::class,
            timeRangeFilter = TimeRangeFilter.before(Instant.now().plusSeconds(60)),
            ascendingOrder = false,
            pageSize = 1
        )
        val response = client.readRecords(request)
        response.records.firstOrNull()?.weight?.inKilograms
    }

    /**
     * Abre as configurações do Health Connect no aparelho (ou a página de instalação na Play Store em Android 9-13).
     */
    fun buildOpenHealthConnectIntent(): Intent {
        val availability = checkAvailability()
        if (availability == HealthConnectAvailability.NOT_INSTALLED) {
            val uriString =
                "market://details?id=$PROVIDER_PACKAGE_NAME&url=healthconnect%3A%2F%2Fonboarding"
            return Intent(Intent.ACTION_VIEW, Uri.parse(uriString)).apply {
                setPackage("com.android.vending")
                putExtra("overlay", true)
                putExtra("callerId", context.packageName)
            }
        }

        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            "android.health.connect.action.HEALTH_HOME_SETTINGS"
        } else {
            HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS
        }
        return Intent(action)
    }

    companion object {
        const val PROVIDER_PACKAGE_NAME = "com.google.android.apps.healthdata"

        val WRITE_EXERCISE_PERMISSION: String =
            HealthPermission.getWritePermission(ExerciseSessionRecord::class)

        val WRITE_CALORIES_PERMISSION: String =
            HealthPermission.getWritePermission(TotalCaloriesBurnedRecord::class)

        val WEIGHT_READ_PERMISSION: String =
            HealthPermission.getReadPermission(WeightRecord::class)

        val WRITE_PERMISSIONS: Set<String> = setOf(
            WRITE_EXERCISE_PERMISSION,
            WRITE_CALORIES_PERMISSION
        )

        val ALL_PERMISSIONS: Set<String> = setOf(
            WRITE_EXERCISE_PERMISSION,
            WRITE_CALORIES_PERMISSION,
            WEIGHT_READ_PERMISSION
        )
    }
}
