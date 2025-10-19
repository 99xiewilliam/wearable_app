package researchstack.data.repository.sensor

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import researchstack.backend.integration.GrpcHealthDataSynchronizer
import researchstack.data.datasource.local.pref.SyncTimePref.SyncTimePrefKey
import researchstack.data.datasource.local.room.dao.TimestampEntityBaseDao
import researchstack.data.datasource.sensor.SensorTracker
import researchstack.domain.model.sensor.Gyroscope
import researchstack.domain.model.sensor.TrackerDataType
import researchstack.domain.model.shealth.HealthDataModel
import researchstack.domain.repository.sensor.GyroRepository
import javax.inject.Inject

class GyroRepositoryImpl @Inject constructor(
    sensorManager: SensorManager,
    override val timestampEntityBaseDao: TimestampEntityBaseDao<Gyroscope>,
    override val grpcHealthDataSynchronizer: GrpcHealthDataSynchronizer<HealthDataModel>,
    dataStore: DataStore<Preferences>,
) : GyroRepository, SensorTracker<Gyroscope>(sensorManager, Sensor.TYPE_GYROSCOPE, dataStore) {
    override val syncTimePrefKey: SyncTimePrefKey = SyncTimePrefKey.GYROSCOPE_SYNC
    override val trackerDataType: TrackerDataType = TrackerDataType.GYROSCOPE
    override fun SensorEvent.toModel(accuracy: Int): Gyroscope = Gyroscope(values[0], values[1], values[2])
}