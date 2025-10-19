package researchstack.domain.usecase.sensor.gyroscope

import researchstack.domain.model.sensor.Gyroscope
import researchstack.domain.repository.sensor.GyroRepository
import javax.inject.Inject

class SaveGyroDataUseCase @Inject constructor(private val gyroRepository: GyroRepository) {
    operator fun invoke(data: List<Gyroscope>) = gyroRepository.insertAll(*data.toTypedArray())
}