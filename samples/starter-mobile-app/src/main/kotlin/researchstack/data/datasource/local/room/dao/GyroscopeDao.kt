package researchstack.data.datasource.local.room.dao

import androidx.room.Dao
import researchstack.domain.model.sensor.GYROSCOPE_TABLE_NAME
import researchstack.domain.model.sensor.Gyroscope

@Dao
abstract class GyroscopeDao : TimestampEntityBaseDao<Gyroscope>(GYROSCOPE_TABLE_NAME)