package researchstack.wearable.standalone.data.datasource.grpc.mapper

import com.google.gson.Gson
import com.google.protobuf.BoolValue
import com.google.protobuf.ByteString
import com.google.protobuf.DoubleValue
import com.google.protobuf.GeneratedMessage
import com.google.protobuf.Int64Value
import com.google.protobuf.StringValue
import com.google.protobuf.Timestamp
import researchstack.backend.grpc.HealthData.Data
import researchstack.backend.grpc.HealthData.HealthDataType
import researchstack.domain.model.events.DeviceStatDataType
import researchstack.domain.model.priv.PrivDataType
import researchstack.domain.model.shealth.HealthDataModel
import researchstack.domain.model.shealth.SHealthDataType
import java.util.concurrent.TimeUnit
import kotlin.Any
import com.google.protobuf.Any as ProtoAny
import researchstack.backend.grpc.HealthData as GrpcHealthData
import researchstack.domain.model.shealth.SHealthDataType as DomainHealthDataType

private fun DomainHealthDataType.toGrpcHealthDataType() = when (this) {
    SHealthDataType.BLOOD_PRESSURE -> HealthDataType.HEALTH_DATA_TYPE_BLOOD_PRESSURE
    SHealthDataType.HEART_RATE -> HealthDataType.HEALTH_DATA_TYPE_HEART_RATE
    SHealthDataType.SLEEP_SESSION -> HealthDataType.HEALTH_DATA_TYPE_SLEEP_SESSION
    SHealthDataType.SLEEP_STAGE -> HealthDataType.HEALTH_DATA_TYPE_SLEEP_STAGE
    SHealthDataType.STEPS -> HealthDataType.HEALTH_DATA_TYPE_STEPS
    SHealthDataType.WEIGHT -> HealthDataType.HEALTH_DATA_TYPE_WEIGHT
    SHealthDataType.OXYGEN_SATURATION -> HealthDataType.HEALTH_DATA_TYPE_OXYGEN_SATURATION
    SHealthDataType.HEIGHT -> HealthDataType.HEALTH_DATA_TYPE_HEIGHT
    SHealthDataType.RESPIRATORY_RATE -> HealthDataType.HEALTH_DATA_TYPE_RESPIRATORY_RATE
    SHealthDataType.TOTAL_CALORIES_BURNED -> HealthDataType.HEALTH_DATA_TYPE_TOTAL_CALORIES_BURNED
    SHealthDataType.BLOOD_GLUCOSE -> HealthDataType.HEALTH_DATA_TYPE_BLOOD_GLUCOSE
    SHealthDataType.EXERCISE -> HealthDataType.HEALTH_DATA_TYPE_EXERCISE
    SHealthDataType.UNSPECIFIED -> HealthDataType.HEALTH_DATA_TYPE_UNSPECIFIED
}

private fun PrivDataType.toGrpcHealthDataType() = when (this) {
    PrivDataType.WEAR_ACCELEROMETER -> HealthDataType.HEALTH_DATA_TYPE_WEAR_ACCELEROMETER
    PrivDataType.WEAR_GYROSCOPE -> HealthDataType.HEALTH_DATA_TYPE_WEAR_GYROSCOPE
    PrivDataType.WEAR_BIA -> HealthDataType.HEALTH_DATA_TYPE_WEAR_BIA
    PrivDataType.WEAR_ECG -> HealthDataType.HEALTH_DATA_TYPE_WEAR_ECG
    PrivDataType.WEAR_PPG_GREEN -> HealthDataType.HEALTH_DATA_TYPE_WEAR_PPG_GREEN
    PrivDataType.WEAR_PPG_IR -> HealthDataType.HEALTH_DATA_TYPE_WEAR_PPG_IR
    PrivDataType.WEAR_PPG_RED -> HealthDataType.HEALTH_DATA_TYPE_WEAR_PPG_RED
    PrivDataType.WEAR_SPO2 -> HealthDataType.HEALTH_DATA_TYPE_WEAR_SPO2
    PrivDataType.WEAR_SWEAT_LOSS -> HealthDataType.HEALTH_DATA_TYPE_WEAR_SWEAT_LOSS
    PrivDataType.WEAR_HEART_RATE -> HealthDataType.HEALTH_DATA_TYPE_WEAR_HEART_RATE
}

private fun DeviceStatDataType.toGrpcHealthDataType() = when (this) {
    DeviceStatDataType.MOBILE_WEAR_CONNECTION -> HealthDataType.HEALTH_DATA_TYPE_DEVICE_STAT_MOBILE_WEAR_CONNECTION
    DeviceStatDataType.WEAR_POWER_ON_OFF -> HealthDataType.HEALTH_DATA_TYPE_DEVICE_STAT_WEAR_POWER_ON_OFF
    DeviceStatDataType.WEAR_OFF_BODY -> HealthDataType.HEALTH_DATA_TYPE_DEVICE_STAT_WEAR_OFF_BODY
    DeviceStatDataType.WEAR_BATTERY -> HealthDataType.HEALTH_DATA_TYPE_DEVICE_STAT_WEAR_BATTERY
}

private val gson = Gson()

private fun Any.toStringValueBuilder() =
    StringValue.newBuilder().setValue(toString())

private fun Number.toNumericBuilder() = when (this) {
    is Byte, is Short, is Int, is Long -> Int64Value.newBuilder().setValue((this as Number).toLong())
    else -> DoubleValue.newBuilder().setValue((this as Number).toDouble())
}

private fun Enum<*>.toEnumBuilder() = Int64Value.newBuilder().setValue((this as Enum<*>).ordinal.toLong())

private fun Boolean.toBooleanBuilder() = BoolValue.newBuilder().setValue(this)

private fun Timestamp.toProtoTimestamp(): Timestamp = this

private fun Any.toProtoValue(): ProtoAny = when (this) {
    is GeneratedMessage -> ProtoAny.pack(this)
    is ByteArray -> ProtoAny.pack(StringValue.newBuilder().setValue(this.toString()).build())
    is Collection<*> -> ProtoAny.pack(StringValue.newBuilder().setValue(gson.toJson(this)).build())
    is Map<*, *> -> ProtoAny.pack(StringValue.newBuilder().setValue(gson.toJson(this)).build())
    is Timestamp -> ProtoAny.pack(this.toProtoTimestamp())
    is Number -> ProtoAny.pack(this.toNumericBuilder().build())
    is Enum<*> -> ProtoAny.pack(this.toEnumBuilder().build())
    is ByteString -> ProtoAny.pack(StringValue.newBuilder().setValue(this.toString()).build())
    is Boolean -> ProtoAny.pack(this.toBooleanBuilder().build())
    else -> ProtoAny.pack(this.toStringValueBuilder().build())
}

private val timestampKeySet =
    setOf("time", "starttime", "endtime", "timestamp", "start_time", "end_time", "update_time", "create_time")

private fun isTimeEntry(key: String) =
    timestampKeySet.contains(key.lowercase())

private fun Map.Entry<String, Any>.toProtoType() =
    if (isTimeEntry(key)) {
        ProtoTypes.TIMESTAMP
    } else if (value is Number) {
        when (value) {
            is Byte, is Short, is Int, is Long -> ProtoTypes.LONG
            else -> ProtoTypes.DOUBLE
        }
    } else if (value is Boolean) ProtoTypes.BOOLEAN
    else if (value is Enum<*>) ProtoTypes.LONG
    else if (value is List<*>) ProtoTypes.STRING
    else ProtoTypes.STRING

private fun Any.fromKotlinAnyToProtoAny() = when (this) {
    is Map<*, *> -> (this as Map<String, Any>).mapValues { it.value.fromKotlinAnyToProtoAny() }
    is Collection<*> -> gson.toJson(this)
    is Timestamp -> this
    is Number -> this
    is Enum<*> -> this.ordinal
    else -> this.toString()
}

fun Map<String, Any>.fromKotlinAnyToProtoAny(): Map<String, ProtoAny> =
    map { (key, value) -> key to value.toProtoType() }.toMap()
        .mapValues { mapValue ->
            if (mapValue.value == ProtoTypes.TIMESTAMP) {
                val timeOffsetKey = setOf("timeoffset", "offset", "time_offset")
                val timeOffset = entries.firstOrNull { timeOffsetKey.contains(it.key.lowercase()) }?.value as Int?

                val timestampBuilder = Timestamp.newBuilder()
                val timestamp: Long = (getOrDefault(mapValue.key, 0L) as Number).toLong()
                timestampBuilder.seconds = TimeUnit.MILLISECONDS.toSeconds(timestamp)
                timestampBuilder.nanos = ((timestamp - TimeUnit.SECONDS.toMillis(timestampBuilder.seconds)) * 1e6).toInt()

                val protoTimestamp = timestampBuilder.build()

                if (timeOffset == null) mapValue.key to ProtoAny.pack(protoTimestamp)
                else mapValue.key to ProtoAny.pack(protoTimestamp.plus(timeOffset!!))
            } else {
                val mapEntry = entries.first { it.key == mapValue.key }
                mapValue.key to (mapEntry.value as Any).toProtoValue()
            }
        }.toMap()

fun HealthDataModel.toData(): GrpcHealthData {
    val grpcHealthDataType = when (unifiedDataType) {
        is DomainHealthDataType -> (unifiedDataType as SHealthDataType).toGrpcHealthDataType()
        is PrivDataType -> (unifiedDataType as PrivDataType).toGrpcHealthDataType()
        is DeviceStatDataType -> (unifiedDataType as DeviceStatDataType).toGrpcHealthDataType()
        else -> HealthDataType.HEALTH_DATA_TYPE_UNSPECIFIED
    }

    return GrpcHealthData.newBuilder()
        .setType(grpcHealthDataType)
        .addAllData(dataList.map { it.toProto() })
        .build()
}

fun Map<String, Any>.toProto(): Data =
    Data.newBuilder().putAllDataMap(fromKotlinAnyToProtoAny()).build()

object ProtoTypes {
    const val TIMESTAMP = "type.googleapis.com/google.protobuf.Timestamp"
    const val DOUBLE = "type.googleapis.com/google.protobuf.DoubleValue"
    const val LONG = "type.googleapis.com/google.protobuf.Int64Value"
    const val STRING = "type.googleapis.com/google.protobuf.StringValue"
    const val BOOLEAN = "type.googleapis.com/google.protobuf.BoolValue"
}
