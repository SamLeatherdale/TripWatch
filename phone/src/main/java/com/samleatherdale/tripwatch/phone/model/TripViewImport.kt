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
    val items: List<TripViewItem>
) {
    fun flatten(): List<TripViewItem.Trip> {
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
    ) : TripViewItem {
        companion object {
            const val TYPE = "trip"
        }

        override val type: String
            get() = TYPE

        fun toSavedTrip(): SavedTrip {
            val lastItem = segments.last()
            return SavedTrip(
                stops = segments.map { segment ->
                    GenericStopFinderLocation(
                        name = segment.src,
                        id = segment.srcId,
                        transportModes = segment.getTransportMode()?.let { listOf(it.value) }
                            ?: listOf()
                    )
                } + listOf(
                    GenericStopFinderLocation(
                        name = lastItem.dst,
                        id = lastItem.dstId,
                        transportModes = lastItem.getTransportMode()?.let { listOf(it.value) }
                            ?: listOf()
                    )
                )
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
    val src: String,
    val srcId: String,
    val timetable: String
) {
    companion object {
        fun mock(
            dst: String = "Destination",
            dstId: String = "1234",
            src: String = "Source",
            srcId: String = "4321",
            timetable: String = "syd-trains"
        ) = TripViewSegment(
            dst, dstId, src, srcId, timetable
        )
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
