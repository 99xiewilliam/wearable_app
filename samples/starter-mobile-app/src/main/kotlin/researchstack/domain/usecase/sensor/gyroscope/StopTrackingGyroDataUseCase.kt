package researchstack.domain.usecase.sensor.gyroscope

import researchstack.domain.repository.sensor.GyroRepository
import javax.inject.Inject

class StopTrackingGyroDataUseCase @Inject constructor(private val gyroRepository: GyroRepository) {
    operator fun invoke() = gyroRepository.stopTracking()
}