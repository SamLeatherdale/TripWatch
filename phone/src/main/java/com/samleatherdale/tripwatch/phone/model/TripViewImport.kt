@file:OptIn(ExperimentalSerializationApi::class)

package com.samleatherdale.tripwatch.phone.model

import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.TransportMode
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.*

@Serializable
data class TripViewImport(
    private val items: List<TripViewItem>
) {
    fun getTripList(): List<TripViewItem.Trip> {
        return items.flatMap { item ->
            when (item) {
                is TripViewItem.Trip -> listOf(item)
                is TripViewItem.Group -> item.items
            }
        }
    }
}

@Serializable(with = TripViewItemSerializer::class)
@JsonClassDiscriminator("type")
sealed interface TripViewItem {
    val type: String

    @Serializable
    data class Trip(
        val segments: List<TripViewSegment>,
        val uuid: String? = null,
        val userSrcName: String? = null,
        val userDstName: String? = null,
    ) : TripViewItem {
        companion object {
            const val TYPE = "trip"
        }

        override val type: String
            get() = TYPE

        fun isSupported(): Boolean {
            return segments.all { it.isSupported() }
        }

        fun toSavedTrip(): SavedTrip {
            val lastItem = segments.last()
            return SavedTrip(
                stops = segments.map { segment ->
                    GenericStopFinderLocation(
                        id = segment.srcId,
                        name = segment.src,
                        idReverse = segment.reverseDstId,
                        nameReverse = segment.reverseDst,
                        transportModes = segment.getTransportMode()?.let { listOf(it.value) }
                            ?: listOf()
                    )
                } + listOf(
                    GenericStopFinderLocation(
                        id = lastItem.dstId,
                        name = lastItem.dst,
                        idReverse = lastItem.reverseSrcId,
                        nameReverse = lastItem.reverseSrc,
                        transportModes = lastItem.getTransportMode()?.let { listOf(it.value) }
                            ?: listOf()
                    )
                ),
                srcName = userSrcName,
                dstName = userDstName,
                uuid = uuid
            )
        }
    }

    @Serializable
    data class Group(
        // Folders cannot be nested
        val items: List<Trip>,
    ) : TripViewItem {
        companion object {
            const val TYPE = "group"
        }

        override val type: String
            get() = TYPE
    }

}

object TripViewItemSerializer :
    JsonContentPolymorphicSerializer<TripViewItem>(TripViewItem::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<TripViewItem> {
        return when (element.jsonObject["type"]?.jsonPrimitive?.content) {
            TripViewItem.Trip.TYPE -> TripViewItem.Trip.serializer()
            TripViewItem.Group.TYPE -> TripViewItem.Group.serializer()
            else -> throw SerializationException("Unknown type")
        }
    }
}

@Serializable
data class TripViewSegment(
    val dst: String,
    val dstId: String,
    val reverseDst: String? = null,
    val reverseDstId: String? = null,
    val src: String,
    val srcId: String,
    val reverseSrc: String? = null,
    val reverseSrcId: String? = null,
    val timetable: String
) {
    companion object {
        const val MIN_VALID_ID_LENGTH = 6
        fun mock(
            dst: String = "Destination",
            dstId: String = "1234",
            src: String = "Source",
            srcId: String = "4321",
            timetable: String = "syd-trains"
        ) = TripViewSegment(
            dst, dstId, src, srcId, src, srcId, dst, dstId, timetable
        )
    }

    fun isSrcSupported(): Boolean {
        return srcId.length >= MIN_VALID_ID_LENGTH && (reverseSrcId == null || reverseSrcId.length >= MIN_VALID_ID_LENGTH)
    }

    fun isDstSupported(): Boolean {
        return dstId.length >= MIN_VALID_ID_LENGTH && (reverseDstId == null || reverseDstId.length >= MIN_VALID_ID_LENGTH)
    }

    fun isSupported(): Boolean {
        return isSrcSupported() && isDstSupported()
    }

    fun getTransportMode(): TransportMode? {
        return when (timetable) {
            "syd-trains" -> TransportMode.TRAIN
            "syd-buses" -> TransportMode.BUS
            "syd-ferries" -> TransportMode.FERRY
            "syd-lightrail" -> TransportMode.LIGHT_RAIL
            "syd-rtrains" -> TransportMode.TRAIN
            "syd-rcoaches" -> TransportMode.COACH
            "syd-school" -> TransportMode.SCHOOL_BUS
            else -> null
        }
    }
}
