package researchstack.data.repository.study

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import researchstack.BuildConfig
import researchstack.data.datasource.grpc.GrpcStudyDataSource
import researchstack.data.datasource.grpc.mapper.toEntity
import researchstack.data.datasource.local.room.dao.ParticipationRequirementDao
import researchstack.data.datasource.local.room.mapper.toDomain
import researchstack.domain.model.InformedConsent
import researchstack.domain.model.ParticipationRequirement
import researchstack.domain.model.eligibilitytest.EligibilityTestResult
import researchstack.domain.model.sensor.TrackerDataType
import researchstack.domain.model.priv.PrivDataType
import researchstack.domain.repository.ParticipationRequirementRepository

class ParticipationRequirementRepositoryImpl(
    private val participationRequirementDao: ParticipationRequirementDao,
    private val grpcStudyDataSource: GrpcStudyDataSource,
) : ParticipationRequirementRepository {
    override suspend fun getParticipationRequirement(studyId: String): Result<ParticipationRequirement> =
        withContext(Dispatchers.IO) {
            runCatching {
                val requirement = participationRequirementDao.getParticipationRequirement(studyId)
                if (requirement != null) {
                    val domain = requirement.toDomain()
                    val patched = if (BuildConfig.ENABLE_DEV_GYROSCOPE_TYPES) {
                        domain.copy(
                            trackerDataTypes = (domain.trackerDataTypes + TrackerDataType.GYROSCOPE).distinct(),
                            privDataTypes = (domain.privDataTypes + PrivDataType.WEAR_GYROSCOPE).distinct(),
                        )
                    } else domain
                    return@runCatching patched
                }

                fetchParticipationRequirementFromNetwork(studyId)

                participationRequirementDao.getParticipationRequirement(studyId)
                    ?.toDomain()
                    ?: throw IllegalStateException("")
            }
        }

    override suspend fun fetchParticipationRequirementFromNetwork(studyId: String) {
        grpcStudyDataSource.getParticipationRequirement(studyId)
            .onSuccess { requirement ->
                val patched = if (BuildConfig.ENABLE_DEV_GYROSCOPE_TYPES) {
                    requirement.copy(
                        trackerDataTypes = (requirement.trackerDataTypes + TrackerDataType.GYROSCOPE).distinct(),
                        privDataTypes = (requirement.privDataTypes + PrivDataType.WEAR_GYROSCOPE).distinct(),
                    )
                } else requirement

                participationRequirementDao.insertAll(listOf(patched.toEntity(studyId)))
            }
            .onFailure {
                Log.e(TAG, "fail to fetchParticipationRequirementFromNetwork : ${it.message}")
            }
    }

    override suspend fun saveParticipationRequirementResultToLocal(
        studyId: String,
        eligibilityTestResult: EligibilityTestResult,
        signedInformedConsent: InformedConsent,
    ) = runCatching {
        participationRequirementDao.setResult(
            studyId,
            eligibilityTestResult.surveyResult,
            signedInformedConsent.imageUrl
        )
    }.onFailure {
        Log.e(
            TAG,
            "fail to saveParticipationRequirementResultToLocal : ${it.message}"
        )
    }

    companion object {
        private val TAG = ParticipationRequirementRepositoryImpl::class.simpleName
    }
}
