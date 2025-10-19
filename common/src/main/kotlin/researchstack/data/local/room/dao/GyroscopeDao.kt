package researchstack.data.local.room.dao

import androidx.room.Dao
import researchstack.domain.model.priv.GYROSCOPE_TABLE_NAME
import researchstack.domain.model.priv.Gyroscope

@Dao
abstract class GyroscopeDao : PrivDao<Gyroscope>(GYROSCOPE_TABLE_NAME)