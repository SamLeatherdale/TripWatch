@file:OptIn(ExperimentalSerializationApi::class)

package com.samleatherdale.tripwatch.phone.model

import com.samleatherdale.tripwatch.common.model.GenericStopFinderLocation
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.getSelectableModes
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Transient
import kotlinx.serialization.json.*

@Serializable
data class TripViewImport(
    private val items: List<TripViewItem>
) {
    fun getTripList(): List<TripViewItem.Trip> {
        return items.flatMap { item ->
            when (item) {
                is TripViewItem.Trip -> listOf(item)
                is TripViewItem.Group -> item.items.map { it.copy(groupName = item.name) }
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
        @Transient
        val groupName: String? = null,
    ) : TripViewItem {
        companion object {
            const val TYPE = "trip"
        }

        override val type: String
            get() = TYPE

        fun isSupported(): Boolean {
            return segments.all { it.isSupported() }
        }

        fun hasReverseStops(): Boolean {
            return segments.any { !it.reverseSrcId.isNullOrBlank() || !it.reverseDstId.isNullOrBlank() }
        }

        fun getTransportModes(): Set<TransportMode> {
            return segments.mapNotNull { it.getTransportMode() }.toSet()
        }

        fun isDuplicateOf(existingTrips: List<SavedTrip>): Boolean {
            if (existingTrips.isEmpty() || segments.isEmpty()) return false
            val savedId = toSavedTrip().getId()
            return existingTrips.any { existing ->
                existing.getId() == savedId || (uuid != null && uuid == existing.uuid)
            }
        }

        fun matchesQuery(query: String): Boolean {
            val q = query.trim()
            if (q.isEmpty()) return true
            return listOfNotNull(userSrcName, userDstName).any { it.contains(q, ignoreCase = true) } ||
                segments.any { segment ->
                    listOfNotNull(
                        segment.src,
                        segment.dst,
                        segment.srcResolvedName,
                        segment.dstResolvedName,
                    ).any { it.contains(q, ignoreCase = true) }
                }
        }

        fun toSavedTrip(): SavedTrip {
            val lastItem = segments.last()
            return SavedTrip(
                stops = segments.map { segment ->
                    val mode = segment.getTransportMode()
                    val excludedModes = mode?.let { m ->
                        getSelectableModes()
                            .filter { it != m && it != TransportMode.WALK }
                            .map { it.value.toString() }
                            .toSet()
                    }
                    GenericStopFinderLocation(
                        id = segment.srcId,
                        name = segment.src,
                        idReverse = segment.reverseDstId,
                        nameReverse = segment.reverseDst,
                        transportModes = mode?.let { listOf(it.value) } ?: listOf(),
                        excludedModes = excludedModes,
                    )
                } + listOf(
                    GenericStopFinderLocation(
                        id = lastItem.dstId,
                        name = lastItem.dst,
                        idReverse = lastItem.reverseSrcId,
                        nameReverse = lastItem.reverseSrc,
                        transportModes = lastItem.getTransportMode()?.let { listOf(it.value) }
                            ?: listOf(),
                        excludedModes = null,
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
        val name: String? = null,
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
    val timetable: String,
    @Transient
    val srcResolvedSupported: Boolean? = null,
    @Transient
    val dstResolvedSupported: Boolean? = null,
    @Transient
    val srcResolvedName: String? = null,
    @Transient
    val dstResolvedName: String? = null,
) {
    companion object {
        private const val SUPPORTED_TIMETABLE_PREFIX = "syd-"

        fun mock(
            dst: String = "Destination",
            dstId: String = "123456",
            src: String = "Source",
            srcId: String = "654321",
            timetable: String = "syd-trains"
        ) = TripViewSegment(
            dst = dst,
            dstId = dstId,
            reverseDst = src,
            reverseDstId = srcId,
            src = src,
            srcId = srcId,
            reverseSrc = dst,
            reverseSrcId = dstId,
            timetable = timetable,
        )
    }

    fun isSupportedTimetable(): Boolean = timetable.startsWith(SUPPORTED_TIMETABLE_PREFIX)

    fun isSrcSupported(): Boolean {
        return srcResolvedSupported
            ?: (isSupportedTimetable() && GenericStopFinderLocation.isSupportedId(srcId))
    }

    fun isDstSupported(): Boolean {
        return dstResolvedSupported
            ?: (isSupportedTimetable() && GenericStopFinderLocation.isSupportedId(dstId))
    }

    fun isSupported() = isSrcSupported() && isDstSupported()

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

fun List<TripViewItem.Trip>.collectCandidateStops(): List<TripViewStopRef> {
    val candidates = linkedMapOf<String, TripViewStopRef>()
    fun addIfCandidate(timetable: String, id: String?) {
        if (id == null || !timetable.startsWith("syd-")) return
        if (GenericStopFinderLocation.isTripViewAggregateId(id)) {
            candidates.putIfAbsent(tripViewStopKey(timetable, id), TripViewStopRef(timetable, id))
        }
    }
    for (trip in this) {
        for (segment in trip.segments) {
            addIfCandidate(segment.timetable, segment.srcId)
            addIfCandidate(segment.timetable, segment.dstId)
            addIfCandidate(segment.timetable, segment.reverseSrcId)
            addIfCandidate(segment.timetable, segment.reverseDstId)
        }
    }
    return candidates.values.toList()
}

fun List<TripViewItem.Trip>.applyStopResolutions(
    resolutions: Map<String, ResolvedTripViewStop>,
): List<TripViewItem.Trip> {
    fun resolveId(timetable: String, id: String): Triple<String, Boolean?, String?> {
        val resolution = resolutions[tripViewStopKey(timetable, id)] ?: return Triple(id, null, null)
        return when (resolution.status) {
            ResolvedTripViewStop.STATUS_RESOLVED -> {
                val resolvedId = resolution.resolvedId
                if (!resolvedId.isNullOrBlank()) {
                    Triple(resolvedId, true, resolution.name)
                } else {
                    Triple(id, false, null)
                }
            }

            ResolvedTripViewStop.STATUS_DIRECT -> Triple(id, true, resolution.name)
            ResolvedTripViewStop.STATUS_UNRESOLVED,
            ResolvedTripViewStop.STATUS_UNSUPPORTED_TIMETABLE -> Triple(id, false, null)

            else -> Triple(id, null, null)
        }
    }

    return map { trip ->
        trip.copy(
            segments = trip.segments.map { segment ->
                val (srcId, srcSupported, srcName) = resolveId(segment.timetable, segment.srcId)
                val (dstId, dstSupported, dstName) = resolveId(segment.timetable, segment.dstId)
                val reverseSrcId = segment.reverseSrcId?.let { resolveId(segment.timetable, it).first }
                val reverseDstId = segment.reverseDstId?.let { resolveId(segment.timetable, it).first }
                segment.copy(
                    srcId = srcId,
                    dstId = dstId,
                    reverseSrcId = reverseSrcId,
                    reverseDstId = reverseDstId,
                    srcResolvedSupported = srcSupported ?: segment.srcResolvedSupported,
                    dstResolvedSupported = dstSupported ?: segment.dstResolvedSupported,
                    srcResolvedName = srcName ?: segment.srcResolvedName,
                    dstResolvedName = dstName ?: segment.dstResolvedName,
                )
            }
        )
    }
}
