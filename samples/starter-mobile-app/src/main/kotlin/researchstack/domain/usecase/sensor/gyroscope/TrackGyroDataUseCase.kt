package researchstack.domain.usecase.sensor.gyroscope

import kotlinx.coroutines.flow.Flow
import researchstack.domain.model.sensor.Gyroscope
import researchstack.domain.repository.sensor.GyroRepository
import javax.inject.Inject

class TrackGyroDataUseCase @Inject constructor(private val gyroRepository: GyroRepository) {
    operator fun invoke(): Flow<Gyroscope> = gyroRepository.startTracking()
}