package researchstack.data.repository

import com.samsung.android.service.health.tracking.data.DataPoint
import com.samsung.android.service.health.tracking.data.HealthTrackerType
import com.samsung.android.service.health.tracking.data.ValueKey
import kotlinx.coroutines.flow.map
import researchstack.data.local.file.FileRepository
import researchstack.domain.model.priv.Gyroscope
import researchstack.domain.repository.WearableDataRepository
import javax.inject.Inject

class PrivGyroscopeRepository @Inject constructor(
    override val fileRepository: FileRepository<Gyroscope>
) :
    WearableDataRepository<Gyroscope>, PrivRepository<Gyroscope>() {
    override val healthTrackerType: HealthTrackerType = HealthTrackerType.GYROSCOPE

    override fun receiveDataFlow() = receiveDataPoints().flatten().map { it.toModel() }

    private fun DataPoint.toModel() = Gyroscope(
        timestamp,
        getValue(ValueKey.GyroscopeSet.GYROSCOPE_X),
        getValue(ValueKey.GyroscopeSet.GYROSCOPE_Y),
        getValue(ValueKey.GyroscopeSet.GYROSCOPE_Z)
    )
}