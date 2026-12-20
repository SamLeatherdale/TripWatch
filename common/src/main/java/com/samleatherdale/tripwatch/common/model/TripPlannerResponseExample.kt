package com.samleatherdale.tripwatch.common.model

import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate
import com.google.transit.realtime.GtfsRealtimeTrains.CarriageDescriptor.OccupancyStatus
import kotlinx.serialization.json.Json
import org.openapitools.client.tfnsw.models.TripRequestResponseJourneyLegStopInfoLink
import java.time.ZonedDateTime

private val mockCarriages = listOf(
    OccupancyStatus.MANY_SEATS_AVAILABLE,
    OccupancyStatus.MANY_SEATS_AVAILABLE,
    OccupancyStatus.FEW_SEATS_AVAILABLE,
    OccupancyStatus.STANDING_ROOM_ONLY,
    OccupancyStatus.STANDING_ROOM_ONLY,
    OccupancyStatus.FEW_SEATS_AVAILABLE,
    OccupancyStatus.MANY_SEATS_AVAILABLE,
    OccupancyStatus.MANY_SEATS_AVAILABLE,
)

private val mockAlerts = listOf(
    TripPlannerAlert(
        priority = AlertPriority.Normal.value,
        id = "mock-warning",
        infoLinks = listOf(
            TripRequestResponseJourneyLegStopInfoLink(
                content = "https://www.transportnsw.info/alerts#/trip",
                subtitle = "Buses replace some late-night trains",
            )
        ),
    ),
    TripPlannerAlert(
        priority = AlertPriority.Low.value,
        id = "mock-info",
        infoLinks = listOf(
            TripRequestResponseJourneyLegStopInfoLink(
                content = "https://www.transportnsw.info/alerts#/trip",
                subtitle = "Quiet carriages in cars 1 and 8",
            )
        ),
    ),
)

private val decoder = Json {
    ignoreUnknownKeys = true
}

fun mockJourneys(
    journeys: List<TripPlannerJourney>,
    departPlanned: Long,
    departEst: Long = departPlanned,
    arrival: Long = 90
): List<TripPlannerJourney> {
    return journeys.mapIndexed { idx: Int, journey: TripPlannerJourney ->
        var legs = journey.legs.map {
            val now = ZonedDateTime.now()
            val extraTime = idx * 30
            val arrivalTime = now.plusMinutes(arrival + extraTime)
            it.copy(
                origin = it.origin.copy(
                    departureTimePlanned = now.plusMinutes(departPlanned + extraTime).toString(),
                    departureTimeEstimated = now.plusMinutes(departEst + extraTime + estModifier[idx])
                        .toString()
                ),
                destination = it.destination.copy(
                    arrivalTimeEstimated = arrivalTime.toString(),
                    arrivalTimePlanned = arrivalTime.toString()
                ),
                transportation = it.transportation.copy(
                    disassembledName = lines[idx]
                ),
                stopSequence = it.stopSequence.mapIndexed { index, stop ->
                    stop.copy(
                        arrivalTimePlanned = if (!stop.arrivalTimePlanned.isNullOrEmpty()) {
                            now.plusMinutes(departPlanned + index * 3).toString()
                        } else null,
                        arrivalTimeEstimated = if (!stop.arrivalTimeEstimated.isNullOrEmpty()) {
                            now.plusMinutes(departPlanned + index * 4).toString()
                        } else null,
                        departureTimePlanned = if (!stop.departureTimePlanned.isNullOrEmpty()) {
                            now.plusMinutes(departPlanned + index * 3).toString()
                        } else null,
                        departureTimeEstimated = if (!stop.departureTimeEstimated.isNullOrEmpty()) {
                            now.plusMinutes(departPlanned + index * 4).toString()
                        } else null,
                    )
                },
                carriages = mockCarriages,
                occupancy = StopTimeUpdate.OccupancyStatus.FEW_SEATS_AVAILABLE,
                infos = mockAlerts,
            )
        }
        if (idx == 1) {
            legs = legs + legs
        }
        journey.copy(legs = legs)
    }
}

var defaultResponse: List<TripPlannerJourney> = listOf()
fun getTripPlannerResponseExample(): List<TripPlannerJourney> {
    if (defaultResponse.isEmpty()) {
        defaultResponse = mockJourneys(decoder.decodeFromString(testJson), departPlanned = 5)
    }
    return defaultResponse
}

fun getTripPlannerResponseEarlyExample(): List<TripPlannerJourney> {
    return mockJourneys(decoder.decodeFromString(testJson), departPlanned = 5, departEst = 3)
}

fun getTripPlannerResponseLateExample(): List<TripPlannerJourney> {
    return mockJourneys(decoder.decodeFromString(testJson), departPlanned = 5, departEst = 7)
}

fun getTrip(trips: List<TripPlannerJourney>, id: String) = trips.first { it.getId() == id }

fun getParraTrip(trips: List<TripPlannerJourney> = getTripPlannerResponseExample()) =
    getTrip(trips, "122V.959.133.12.A.8.74118085")

fun getTripWithChangeover() = getTripPlannerResponseExample()[1]

fun getTripWithLateChangeover() = getTripWithChangeover().let {
    it.copy(legs = it.legs.mapIndexed { index, leg ->
        val date = ZonedDateTime.now().withSecond(0).plusMinutes(10)
        val depart = date.plusMinutes(9 * index.toLong()).toString()
        val arrival = date.plusMinutes(10 * (index + 1).toLong()).toString()
        // depart -> arrive, then depart -> arrive
        // 00:00 -> 00:10, then 00:09 -> 00:19
        leg.copy(
            origin = leg.origin.copy(
                departureTimeEstimated = depart,
                departureTimePlanned = depart
            ),
            destination = leg.destination.copy(
                arrivalTimeEstimated = arrival,
                arrivalTimePlanned = arrival
            )
        )
    })
}

fun getLeg(trips: List<TripPlannerJourney>, id: String): TripPlannerLeg {
    trips.forEach { trip ->
        trip.legs.forEach { leg ->
            if (leg.getId() == id) {
                return leg
            }
        }
    }
    throw Exception("Not found $id")
}

fun getT1Leg(trips: List<TripPlannerJourney> = getTripPlannerResponseExample()): TripPlannerLeg =
    getLeg(trips, "122V.959.133.12.A.8.74118085")

fun getCentral() = getT1Leg().stopSequence.last()

val walkTransportation = TripPlannerTransportation(
    name = "footpath"
)

private val lines = listOf("T1", "T2", "T3")
private val estModifier = listOf(0, -2, 2)

private const val testJson = """
[
  {
    "interchanges": 0,
    "legs": [
      {
        "origin": {
          "isGlobalId": true,
          "id": "2150413",
          "name": "Parramatta, Parramatta Station, Platform 3",
          "disassembledName": "Parramatta Station, Platform 3",
          "type": "platform",
          "coord": [
            3749136,
            4870777
          ],
          "niveau": 0,
          "parent": {
            "isGlobalId": true,
            "id": "215020",
            "name": "Parramatta, Parramatta Station, Platform 3",
            "disassembledName": "Parramatta Station, Platform 3",
            "type": "stop",
            "parent": {
              "id": "placeID:95346013:1",
              "name": "Parramatta",
              "type": "locality"
            },
            "properties": {
              "stopId": "10101229"
            },
            "coord": [
              3749140,
              4870788
            ],
            "niveau": 0
          },
          "productClasses": [
            1,
            5,
            11
          ],
          "departureTimePlanned": "2022-12-05T11:26:00Z",
          "departureTimeEstimated": "2022-12-05T11:35:00Z",
          "properties": {
            "downloads": [
              {
                "type": "RM",
                "url": "FILELOAD?Filename=8036_22352332dep_8036_10196_25360265_00002bf9.pdf"
              }
            ],
            "WheelchairAccess": "true",
            "AREA_NIVEAU_DIVA": "0",
            "NumberOfCars": "8",
            "TravelInCarsFrom": "1",
            "TravelInCarsTo": "8",
            "TravelInCarsMessage": "any",
            "occupancy": "MANY_SEATS",
            "area": "2",
            "platform": "PTA3"
          }
        },
        "destination": {
          "isGlobalId": true,
          "id": "2000336",
          "name": "Sydney, Central Station, Platform 16",
          "disassembledName": "Central Station, Platform 16",
          "type": "platform",
          "coord": [
            3757275,
            4889146
          ],
          "niveau": 1,
          "parent": {
            "isGlobalId": true,
            "id": "200060",
            "name": "Sydney, Central Station, Platform 16",
            "disassembledName": "Central Station, Platform 16",
            "type": "stop",
            "parent": {
              "id": "placeID:95301001:1",
              "name": "Sydney",
              "type": "locality"
            },
            "properties": {
              "stopId": "10101100"
            },
            "coord": [
              3757275,
              4889102
            ],
            "niveau": 0
          },
          "productClasses": [
            1,
            4,
            5,
            11
          ],
          "arrivalTimePlanned": "2022-12-05T11:54:00Z",
          "arrivalTimeEstimated": "2022-12-05T12:03:00Z",
          "properties": {
            "downloads": [
              {
                "type": "RM",
                "url": "FILELOAD?Filename=8036_22352333arr_8036_10196_25360265_00002bf9.pdf"
              }
            ],
            "WheelchairAccess": "true",
            "AREA_NIVEAU_DIVA": "1",
            "occupancy": "MANY_SEATS",
            "area": "58",
            "platform": "CE16"
          }
        },
        "transportation": {
          "id": "nsw:020T1:W:R:sj2",
          "name": "Sydney Trains Network T1 North Shore & Western Line",
          "disassembledName": "T1",
          "number": "T1 North Shore & Western Line",
          "description": "Emu Plains or Richmond to City",
          "product": {
            "id": 1,
            "class": 1,
            "name": "Sydney Trains Network",
            "iconId": 1
          },
          "operator": {
            "id": "x0001",
            "name": "Sydney Trains"
          },
          "destination": {
            "id": "10101100",
            "name": "Hornsby via Gordon",
            "type": "stop"
          },
          "properties": {
            "isTTB": true,
            "tripCode": 1492,
            "timetablePeriod": "NSW JP",
            "lineDisplay": "LINE",
            "AVMSTripID": "122V.959.133.12.A.8.74118085",
            "RealtimeTripId": "122V.959.133.12.A.8.74118085"
          }
        },
        "stopSequence": [
            {
                "isGlobalId": true,
                "id": "2000382",
                "name": "Sydney, St James Station, Platform 2",
                "disassembledName": "St James Station, Platform 2",
                "type": "platform",
                "coord": [
                    3755809.0,
                    4889685.0
                ],
                "niveau": -3,
                "parent": {
                    "isGlobalId": true,
                    "id": "200050",
                    "name": "Sydney, St James Station, Platform 2",
                    "disassembledName": "St James Station, Platform 2",
                    "type": "stop",
                    "parent": {
                        "id": "placeID:95301001:1",
                        "name": "Sydney",
                        "type": "locality"
                    },
                    "properties": {
                        "stopId": "10101105"
                    },
                    "coord": [
                        3755749.0,
                        4889674.0
                    ],
                    "niveau": 0
                },
                "productClasses": [
                    1,
                    5,
                    11
                ],
                "properties": {
                    "WheelchairAccess": "true",
                    "AREA_NIVEAU_DIVA": "-3",
                    "occupancy": "MANY_SEATS",
                    "area": "30",
                    "platform": "STJ2"
                },
                "departureTimePlanned": "2023-02-11T07:15:30Z",
                "departureTimeEstimated": "2023-02-11T07:16:30Z"
            },
            {
                "isGlobalId": true,
                "id": "2000372",
                "name": "Sydney, Museum Station, Platform 2",
                "disassembledName": "Museum Station, Platform 2",
                "type": "platform",
                "coord": [
                    3756409.0,
                    4889480.0
                ],
                "niveau": -3,
                "parent": {
                    "isGlobalId": true,
                    "id": "200040",
                    "name": "Sydney, Museum Station, Platform 2",
                    "disassembledName": "Museum Station, Platform 2",
                    "type": "stop",
                    "parent": {
                        "id": "placeID:95301001:1",
                        "name": "Sydney",
                        "type": "locality"
                    },
                    "properties": {
                        "stopId": "10101104"
                    },
                    "coord": [
                        3756344.0,
                        4889479.0
                    ],
                    "niveau": 0
                },
                "productClasses": [
                    1
                ],
                "properties": {
                    "WheelchairAccess": "true",
                    "AREA_NIVEAU_DIVA": "-3",
                    "occupancy": "MANY_SEATS",
                    "area": "31",
                    "platform": "MSM2"
                },
                "arrivalTimePlanned": "2023-02-11T07:17:00Z",
                "departureTimePlanned": "2023-02-11T07:17:30Z",
                "arrivalTimeEstimated": "2023-02-11T07:18:00Z",
                "departureTimeEstimated": "2023-02-11T07:18:30Z"
            },
            {
                "isGlobalId": true,
                "id": "2000343",
                "name": "Sydney, Central Station, Platform 23",
                "disassembledName": "Central Station, Platform 23",
                "type": "platform",
                "coord": [
                    3757316.0,
                    4889187.0
                ],
                "niveau": 1,
                "parent": {
                    "isGlobalId": true,
                    "id": "200060",
                    "name": "Sydney, Central Station, Platform 23",
                    "disassembledName": "Central Station, Platform 23",
                    "type": "stop",
                    "parent": {
                        "id": "placeID:95301001:1",
                        "name": "Sydney",
                        "type": "locality"
                    },
                    "properties": {
                        "stopId": "10101100"
                    },
                    "coord": [
                        3757275.0,
                        4889102.0
                    ],
                    "niveau": 0
                },
                "productClasses": [
                    1,
                    4,
                    5,
                    11
                ],
                "properties": {
                    "WheelchairAccess": "true",
                    "AREA_NIVEAU_DIVA": "1",
                    "occupancy": "MANY_SEATS",
                    "area": "61",
                    "platform": "CE23"
                },
                "arrivalTimePlanned": "2023-02-11T07:20:00Z",
                "arrivalTimeEstimated": "2023-02-11T07:21:00Z"
            }
        ],
        "infos": [
            {
                "priority": "normal",
                "id": "ems-7417",
                "version": 13982365,
                "type": "lineInfo",
                "infoLinks": [
                    {
                        "urlText": "Buses may be operating at reduced service levels",
                        "url": "https://transportnsw.info/alerts/details#/ems-7417",
                        "content": "<div>Buses may be operating at reduced service levels, please check the <a href=\"https://transportnsw.info/trip\">Trip Planner</a> before you travel</div>",
                        "subtitle": "Buses may be operating at reduced service levels",
                        "smsText": "Buses may be operating at reduced service levels",
                        "speechText": "Buses may operate a reduced service level, please check the Trip Planner before you travel"
                    }
                ],
                "properties": {
                    "publisher": "ems.comm.addinfo",
                    "infoType": "lineInfo"
                }
            }
        ]
      }
    ]
  },
  {
    "interchanges": 0,
    "legs": [
      {
        "origin": {
          "isGlobalId": true,
          "id": "2150413",
          "name": "Parramatta, Parramatta Station, Platform 3",
          "disassembledName": "Parramatta Station, Platform 3",
          "type": "platform",
          "coord": [
            3749136,
            4870777
          ],
          "niveau": 0,
          "parent": {
            "isGlobalId": true,
            "id": "215020",
            "name": "Parramatta, Parramatta Station, Platform 3",
            "disassembledName": "Parramatta Station, Platform 3",
            "type": "stop",
            "parent": {
              "id": "placeID:95346013:1",
              "name": "Parramatta",
              "type": "locality"
            },
            "properties": {
              "stopId": "10101229"
            },
            "coord": [
              3749140,
              4870788
            ],
            "niveau": 0
          },
          "productClasses": [
            1,
            5,
            11
          ],
          "departureTimePlanned": "2022-12-05T11:08:30Z",
          "departureTimeEstimated": "2022-12-05T11:40:30Z",
          "properties": {
            "downloads": [
              {
                "type": "RM",
                "url": "FILELOAD?Filename=8036_22352332dep_8036_10196_25360265_00002bf9.pdf"
              }
            ],
            "WheelchairAccess": "true",
            "AREA_NIVEAU_DIVA": "0",
            "NumberOfCars": "8",
            "TravelInCarsFrom": "1",
            "TravelInCarsTo": "8",
            "TravelInCarsMessage": "any",
            "occupancy": "MANY_SEATS",
            "area": "2",
            "platform": "PTA3"
          }
        },
        "destination": {
          "isGlobalId": true,
          "id": "2000336",
          "name": "Sydney, Central Station, Platform 16",
          "disassembledName": "Central Station, Platform 16",
          "type": "platform",
          "coord": [
            3757275,
            4889146
          ],
          "niveau": 1,
          "parent": {
            "isGlobalId": true,
            "id": "200060",
            "name": "Sydney, Central Station, Platform 16",
            "disassembledName": "Central Station, Platform 16",
            "type": "stop",
            "parent": {
              "id": "placeID:95301001:1",
              "name": "Sydney",
              "type": "locality"
            },
            "properties": {
              "stopId": "10101100"
            },
            "coord": [
              3757275,
              4889102
            ],
            "niveau": 0
          },
          "productClasses": [
            1,
            4,
            5,
            11
          ],
          "arrivalTimePlanned": "2022-12-05T11:39:00Z",
          "arrivalTimeEstimated": "2022-12-05T12:10:00Z",
          "properties": {
            "downloads": [
              {
                "type": "RM",
                "url": "FILELOAD?Filename=8036_22352333arr_8036_10196_25360265_00002bf9.pdf"
              }
            ],
            "WheelchairAccess": "true",
            "AREA_NIVEAU_DIVA": "1",
            "occupancy": "MANY_SEATS",
            "area": "58",
            "platform": "CE16"
          }
        },
        "transportation": {
          "id": "nsw:020T1:W:R:sj2",
          "name": "Sydney Trains Network T1 North Shore & Western Line",
          "disassembledName": "T1",
          "number": "T1 North Shore & Western Line",
          "description": "Emu Plains or Richmond to City",
          "product": {
            "id": 1,
            "class": 1,
            "name": "Sydney Trains Network",
            "iconId": 1
          },
          "operator": {
            "id": "x0001",
            "name": "Sydney Trains"
          },
          "destination": {
            "id": "10101100",
            "name": "Hornsby via Gordon",
            "type": "stop"
          },
          "properties": {
            "isTTB": true,
            "tripCode": 1278,
            "timetablePeriod": "NSW JP",
            "lineDisplay": "LINE",
            "AVMSTripID": "139U.959.133.12.A.8.75348368",
            "RealtimeTripId": "139U.959.133.12.A.8.75348368"
          }
        }
      }
    ]
  },
  {
    "interchanges": 0,
    "legs": [
      {
        "origin": {
          "isGlobalId": true,
          "id": "2150411",
          "name": "Parramatta, Parramatta Station, Platform 1",
          "disassembledName": "Parramatta Station, Platform 1",
          "type": "platform",
          "coord": [
            3749116,
            4870781
          ],
          "niveau": 0,
          "parent": {
            "isGlobalId": true,
            "id": "215020",
            "name": "Parramatta, Parramatta Station, Platform 1",
            "disassembledName": "Parramatta Station, Platform 1",
            "type": "stop",
            "parent": {
              "id": "placeID:95346013:1",
              "name": "Parramatta",
              "type": "locality"
            },
            "properties": {
              "stopId": "10101229"
            },
            "coord": [
              3749140,
              4870788
            ],
            "niveau": 0
          },
          "productClasses": [
            1,
            5,
            11
          ],
          "departureTimePlanned": "2022-12-05T11:56:00Z",
          "departureTimeEstimated": "2022-12-05T11:56:00Z",
          "properties": {
            "downloads": [
              {
                "type": "RM",
                "url": "FILELOAD?Filename=8036_225623212dep_8036_10196_25360265_00002bf9.pdf"
              }
            ],
            "WheelchairAccess": "true",
            "AREA_NIVEAU_DIVA": "0",
            "NumberOfCars": "4",
            "TravelInCarsFrom": "1",
            "TravelInCarsTo": "4",
            "TravelInCarsMessage": "any",
            "area": "1",
            "platform": "PTA1"
          }
        },
        "destination": {
          "isGlobalId": true,
          "id": "2000326",
          "name": "Sydney, Central Station, Platform 6",
          "disassembledName": "Central Station, Platform 6",
          "type": "platform",
          "coord": [
            3757200,
            4889079
          ],
          "niveau": 1,
          "parent": {
            "isGlobalId": true,
            "id": "200060",
            "name": "Sydney, Central Station, Platform 6",
            "disassembledName": "Central Station, Platform 6",
            "type": "stop",
            "parent": {
              "id": "placeID:95301001:1",
              "name": "Sydney",
              "type": "locality"
            },
            "properties": {
              "stopId": "10101100"
            },
            "coord": [
              3757275,
              4889102
            ],
            "niveau": 0
          },
          "productClasses": [
            1,
            4,
            5,
            11
          ],
          "arrivalTimePlanned": "2022-12-05T12:21:00Z",
          "arrivalTimeEstimated": "2022-12-05T12:21:00Z",
          "properties": {
            "downloads": [
              {
                "type": "RM",
                "url": "FILELOAD?Filename=8036_225623213arr_8036_10196_25360265_00002bf9.pdf"
              }
            ],
            "WheelchairAccess": "true",
            "AREA_NIVEAU_DIVA": "1",
            "area": "53",
            "platform": "SD06"
          }
        },
        "transportation": {
          "id": "nsw:02BMT: :R:sj2",
          "name": "Intercity Trains Network Blue Mountains Line",
          "disassembledName": "BMT",
          "number": "Blue Mountains Line",
          "description": "Bathurst to Central",
          "product": {
            "id": 2,
            "class": 1,
            "name": "Intercity Trains Network",
            "iconId": 1
          },
          "operator": {
            "id": "X0000",
            "name": "NSW Trains"
          },
          "destination": {
            "id": "10101100",
            "name": "Central",
            "type": "stop"
          },
          "properties": {
            "isTTB": true,
            "tripCode": 194,
            "timetablePeriod": "NSW JP",
            "lineDisplay": "LINE",
            "AVMSTripID": "W584.959.133.4.V.4.74557389",
            "RealtimeTripId": "W584.959.133.4.V.4.74557389"
          }
        }
      }
    ]
  }
]
"""
