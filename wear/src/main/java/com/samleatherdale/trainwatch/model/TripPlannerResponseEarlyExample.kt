package com.samleatherdale.trainwatch.model

import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

private val decoder = Json {
    ignoreUnknownKeys = true
}

fun getTripPlannerResponseEarlyExample(): TripPlannerResponse {
    return decoder.decodeFromString(earlyJson)
}

const val earlyJson = """
{
    "version": "10.4.18.18",
    "systemMessages": [
        {
            "type": "warning",
            "module": "BROKER",
            "code": -10015,
            "text": "itp",
            "subType": "itp-monomodal"
        }
    ],
    "journeys": [
        {
            "rating": 0,
            "isAdditional": false,
            "interchanges": 0,
            "legs": [
                {
                    "duration": 1860,
                    "isRealtimeControlled": true,
                    "realtimeStatus": [
                        "MONITORED"
                    ],
                    "origin": {
                        "isGlobalId": true,
                        "id": "2150413",
                        "name": "Parramatta, Parramatta Station, Platform 3",
                        "disassembledName": "Parramatta Station, Platform 3",
                        "type": "platform",
                        "coord": [
                            3749136.0,
                            4870777.0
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
                                3749140.0,
                                4870788.0
                            ],
                            "niveau": 0
                        },
                        "productClasses": [
                            1,
                            5,
                            11
                        ],
                        "departureTimePlanned": "2022-11-27T16:52:00Z",
                        "departureTimeEstimated": "2022-11-27T16:50:00Z",
                        "properties": {
                            "downloads": [
                                {
                                    "type": "RM",
                                    "url": "FILELOAD?Filename=7788_3524232dep_7788_8168_69135859_000074d7.pdf"
                                }
                            ],
                            "WheelchairAccess": "true",
                            "AREA_NIVEAU_DIVA": "0",
                            "NumberOfCars": "8",
                            "TravelInCarsFrom": "1",
                            "TravelInCarsTo": "8",
                            "TravelInCarsMessage": "any",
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
                            3757275.0,
                            4889146.0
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
                                3757275.0,
                                4889102.0
                            ],
                            "niveau": 0
                        },
                        "productClasses": [
                            1,
                            4,
                            5,
                            7,
                            11
                        ],
                        "arrivalTimePlanned": "2022-11-27T17:23:00Z",
                        "arrivalTimeEstimated": "2022-11-27T17:23:00Z",
                        "properties": {
                            "downloads": [
                                {
                                    "type": "RM",
                                    "url": "FILELOAD?Filename=7788_3524233arr_7788_8168_69135859_000074d7.pdf"
                                }
                            ],
                            "WheelchairAccess": "true",
                            "AREA_NIVEAU_DIVA": "1",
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
                            "name": "Berowra via Gordon",
                            "type": "stop"
                        },
                        "properties": {
                            "isTTB": true,
                            "tripCode": 1021,
                            "timetablePeriod": "NSW JP",
                            "lineDisplay": "LINE",
                            "AVMSTripID": "148B.956.152.12.A.8.73992927",
                            "RealtimeTripId": "148B.956.152.12.A.8.73992927"
                        }
                    },
                    "stopSequence": [
                        {
                            "isGlobalId": true,
                            "id": "2150413",
                            "name": "Parramatta, Parramatta Station, Platform 3",
                            "disassembledName": "Parramatta Station, Platform 3",
                            "type": "platform",
                            "coord": [
                                3749136.0,
                                4870777.0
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
                                    3749140.0,
                                    4870788.0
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
                                "AREA_NIVEAU_DIVA": "0",
                                "area": "2",
                                "platform": "PTA3"
                            },
                            "departureTimePlanned": "2022-11-27T16:52:00Z",
                            "departureTimeEstimated": "2022-11-27T16:52:00Z"
                        },
                        {
                            "isGlobalId": true,
                            "id": "2150403",
                            "name": "Harris Park, Harris Park Station, Platform 3",
                            "disassembledName": "Harris Park Station, Platform 3",
                            "type": "platform",
                            "coord": [
                                3749818.0,
                                4870966.0
                            ],
                            "niveau": 0,
                            "parent": {
                                "isGlobalId": true,
                                "id": "215010",
                                "name": "Harris Park, Harris Park Station, Platform 3",
                                "disassembledName": "Harris Park Station, Platform 3",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95346008:1",
                                    "name": "Harris Park",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101228"
                                },
                                "coord": [
                                    3749799.0,
                                    4870978.0
                                ],
                                "niveau": 0
                            },
                            "productClasses": [
                                1
                            ],
                            "properties": {
                                "WheelchairAccess": "true",
                                "AREA_NIVEAU_DIVA": "0",
                                "area": "2",
                                "platform": "HPK3"
                            },
                            "arrivalTimePlanned": "2022-11-27T16:53:06Z",
                            "departureTimePlanned": "2022-11-27T16:53:36Z",
                            "arrivalTimeEstimated": "2022-11-27T16:53:06Z",
                            "departureTimeEstimated": "2022-11-27T16:53:36Z"
                        },
                        {
                            "isGlobalId": true,
                            "id": "2142323",
                            "name": "Granville, Granville Station, Platform 3",
                            "disassembledName": "Granville Station, Platform 3",
                            "type": "platform",
                            "coord": [
                                3750883.0,
                                4871350.0
                            ],
                            "niveau": 0,
                            "parent": {
                                "isGlobalId": true,
                                "id": "214240",
                                "name": "Granville, Granville Station, Platform 3",
                                "disassembledName": "Granville Station, Platform 3",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95346007:1",
                                    "name": "Granville",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101227"
                                },
                                "coord": [
                                    3750858.0,
                                    4871328.0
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
                                "AREA_NIVEAU_DIVA": "0",
                                "area": "2",
                                "platform": "GVL3"
                            },
                            "arrivalTimePlanned": "2022-11-27T16:55:30Z",
                            "departureTimePlanned": "2022-11-27T16:56:00Z",
                            "arrivalTimeEstimated": "2022-11-27T16:55:30Z",
                            "departureTimeEstimated": "2022-11-27T16:56:00Z"
                        },
                        {
                            "isGlobalId": true,
                            "id": "2142314",
                            "name": "Granville, Clyde Station, Platform 4",
                            "disassembledName": "Clyde Station",
                            "type": "platform",
                            "coord": [
                                3751243.0,
                                4871791.0
                            ],
                            "niveau": 0,
                            "parent": {
                                "isGlobalId": true,
                                "id": "214230",
                                "name": "Granville, Clyde Station, Platform 4",
                                "disassembledName": "Clyde Station",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95346007:1",
                                    "name": "Granville",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101220"
                                },
                                "coord": [
                                    3751231.0,
                                    4871784.0
                                ],
                                "niveau": 0
                            },
                            "productClasses": [
                                1
                            ],
                            "properties": {
                                "AREA_NIVEAU_DIVA": "0",
                                "area": "2",
                                "platform": "CLJ4"
                            }
                        },
                        {
                            "isGlobalId": true,
                            "id": "2144243",
                            "name": "Auburn, Auburn Station, Platform 3",
                            "disassembledName": "Auburn Station, Platform 3",
                            "type": "platform",
                            "coord": [
                                3752773.0,
                                4873196.0
                            ],
                            "niveau": 0,
                            "parent": {
                                "isGlobalId": true,
                                "id": "214410",
                                "name": "Auburn, Auburn Station, Platform 3",
                                "disassembledName": "Auburn Station, Platform 3",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95304001:1",
                                    "name": "Auburn",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101219"
                                },
                                "coord": [
                                    3752785.0,
                                    4873214.0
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
                                "AREA_NIVEAU_DIVA": "0",
                                "area": "2",
                                "platform": "AUB3"
                            },
                            "arrivalTimePlanned": "2022-11-27T16:59:30Z",
                            "departureTimePlanned": "2022-11-27T17:00:00Z",
                            "arrivalTimeEstimated": "2022-11-27T16:59:30Z",
                            "departureTimeEstimated": "2022-11-27T17:00:00Z"
                        },
                        {
                            "isGlobalId": true,
                            "id": "2141313",
                            "name": "Lidcombe, Lidcombe Station, Platform 3",
                            "disassembledName": "Lidcombe Station, Platform 3",
                            "type": "platform",
                            "coord": [
                                3754417.0,
                                4874256.0
                            ],
                            "niveau": 0,
                            "parent": {
                                "isGlobalId": true,
                                "id": "214110",
                                "name": "Lidcombe, Lidcombe Station, Platform 3",
                                "disassembledName": "Lidcombe Station, Platform 3",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95304004:1",
                                    "name": "Lidcombe",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101218"
                                },
                                "coord": [
                                    3754419.0,
                                    4874273.0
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
                                "AREA_NIVEAU_DIVA": "0",
                                "area": "12",
                                "platform": "LCE3"
                            },
                            "arrivalTimePlanned": "2022-11-27T17:02:30Z",
                            "departureTimePlanned": "2022-11-27T17:03:00Z",
                            "arrivalTimeEstimated": "2022-11-27T17:02:30Z",
                            "departureTimeEstimated": "2022-11-27T17:03:00Z"
                        },
                        {
                            "isGlobalId": true,
                            "id": "214063",
                            "name": "Homebush West, Flemington Station, Platform 3",
                            "disassembledName": "Flemington Station",
                            "type": "platform",
                            "coord": [
                                3754636.0,
                                4876557.0
                            ],
                            "niveau": 0,
                            "parent": {
                                "isGlobalId": true,
                                "id": "214020",
                                "name": "Homebush West, Flemington Station, Platform 3",
                                "disassembledName": "Flemington Station",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95356002:1",
                                    "name": "Homebush West",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101217"
                                },
                                "coord": [
                                    3754639.0,
                                    4876587.0
                                ],
                                "niveau": 0
                            },
                            "productClasses": [
                                1,
                                5
                            ],
                            "properties": {
                                "AREA_NIVEAU_DIVA": "0",
                                "area": "2",
                                "platform": "FLM3"
                            }
                        },
                        {
                            "isGlobalId": true,
                            "id": "214074",
                            "name": "Homebush, Homebush Station, Platform 4",
                            "disassembledName": "Homebush Station",
                            "type": "platform",
                            "coord": [
                                3754907.0,
                                4878079.0
                            ],
                            "niveau": 0,
                            "parent": {
                                "isGlobalId": true,
                                "id": "214010",
                                "name": "Homebush, Homebush Station, Platform 4",
                                "disassembledName": "Homebush Station",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95356001:1",
                                    "name": "Homebush",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101216"
                                },
                                "coord": [
                                    3754895.0,
                                    4878062.0
                                ],
                                "niveau": 0
                            },
                            "productClasses": [
                                1,
                                5,
                                11
                            ],
                            "properties": {
                                "AREA_NIVEAU_DIVA": "0",
                                "area": "2",
                                "platform": "HOM4"
                            }
                        },
                        {
                            "isGlobalId": true,
                            "id": "2135234",
                            "name": "Strathfield, Strathfield Station, Platform 4",
                            "disassembledName": "Strathfield Station, Platform 4",
                            "type": "platform",
                            "coord": [
                                3755452.0,
                                4878764.0
                            ],
                            "niveau": 0,
                            "parent": {
                                "isGlobalId": true,
                                "id": "213510",
                                "name": "Strathfield, Strathfield Station, Platform 4",
                                "disassembledName": "Strathfield Station, Platform 4",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95356003:1",
                                    "name": "Strathfield",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101206"
                                },
                                "coord": [
                                    3755478.0,
                                    4878789.0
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
                                "AREA_NIVEAU_DIVA": "0",
                                "area": "2",
                                "platform": "STR4"
                            },
                            "arrivalTimePlanned": "2022-11-27T17:08:00Z",
                            "departureTimePlanned": "2022-11-27T17:09:00Z",
                            "arrivalTimeEstimated": "2022-11-27T17:08:00Z",
                            "departureTimeEstimated": "2022-11-27T17:09:00Z"
                        },
                        {
                            "isGlobalId": true,
                            "id": "213493",
                            "name": "Burwood, Burwood Station, Platform 3",
                            "disassembledName": "Burwood Station, Platform 3",
                            "type": "platform",
                            "coord": [
                                3756120.0,
                                4879685.0
                            ],
                            "niveau": 1,
                            "parent": {
                                "isGlobalId": true,
                                "id": "213410",
                                "name": "Burwood, Burwood Station, Platform 3",
                                "disassembledName": "Burwood Station, Platform 3",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95311001:1",
                                    "name": "Burwood",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101207"
                                },
                                "coord": [
                                    3756116.0,
                                    4879651.0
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
                                "AREA_NIVEAU_DIVA": "1",
                                "area": "2",
                                "platform": "BWD3"
                            },
                            "arrivalTimePlanned": "2022-11-27T17:11:06Z",
                            "departureTimePlanned": "2022-11-27T17:11:36Z",
                            "arrivalTimeEstimated": "2022-11-27T17:11:06Z",
                            "departureTimeEstimated": "2022-11-27T17:11:36Z"
                        },
                        {
                            "isGlobalId": true,
                            "id": "213282",
                            "name": "Croydon, Croydon Station, Platform 2",
                            "disassembledName": "Croydon Station",
                            "type": "platform",
                            "coord": [
                                3756826.0,
                                4880701.0
                            ],
                            "niveau": -1,
                            "parent": {
                                "isGlobalId": true,
                                "id": "213210",
                                "name": "Croydon, Croydon Station, Platform 2",
                                "disassembledName": "Croydon Station",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95311003:1",
                                    "name": "Croydon",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101208"
                                },
                                "coord": [
                                    3756821.0,
                                    4880675.0
                                ],
                                "niveau": 0
                            },
                            "productClasses": [
                                1,
                                5,
                                11
                            ],
                            "properties": {
                                "AREA_NIVEAU_DIVA": "-1",
                                "area": "1",
                                "platform": "CYD2"
                            }
                        },
                        {
                            "isGlobalId": true,
                            "id": "2131121",
                            "name": "Ashfield, Ashfield Station, Platform 1",
                            "disassembledName": "Ashfield Station",
                            "type": "platform",
                            "coord": [
                                3757344.0,
                                4881620.0
                            ],
                            "niveau": 0,
                            "parent": {
                                "isGlobalId": true,
                                "id": "213110",
                                "name": "Ashfield, Ashfield Station, Platform 1",
                                "disassembledName": "Ashfield Station",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95303001:1",
                                    "name": "Ashfield",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101209"
                                },
                                "coord": [
                                    3757367.0,
                                    4881640.0
                                ],
                                "niveau": 0
                            },
                            "productClasses": [
                                1,
                                5,
                                11
                            ],
                            "properties": {
                                "AREA_NIVEAU_DIVA": "0",
                                "area": "1",
                                "platform": "ASH1"
                            }
                        },
                        {
                            "isGlobalId": true,
                            "id": "2015133",
                            "name": "Eveleigh, Redfern Station, Platform 3",
                            "disassembledName": "Redfern Station, Platform 3",
                            "type": "platform",
                            "coord": [
                                3758106.0,
                                4888346.0
                            ],
                            "niveau": -1,
                            "parent": {
                                "isGlobalId": true,
                                "id": "201510",
                                "name": "Eveleigh, Redfern Station, Platform 3",
                                "disassembledName": "Redfern Station, Platform 3",
                                "type": "stop",
                                "parent": {
                                    "id": "placeID:95301014:1",
                                    "name": "Eveleigh",
                                    "type": "locality"
                                },
                                "properties": {
                                    "stopId": "10101421"
                                },
                                "coord": [
                                    3758091.0,
                                    4888380.0
                                ],
                                "niveau": 0
                            },
                            "productClasses": [
                                1,
                                5
                            ],
                            "properties": {
                                "WheelchairAccess": "false",
                                "AREA_NIVEAU_DIVA": "-1",
                                "area": "2",
                                "platform": "RD03"
                            },
                            "arrivalTimePlanned": "2022-11-27T17:20:36Z",
                            "departureTimePlanned": "2022-11-27T17:21:06Z",
                            "arrivalTimeEstimated": "2022-11-27T17:20:36Z",
                            "departureTimeEstimated": "2022-11-27T17:21:06Z"
                        },
                        {
                            "isGlobalId": true,
                            "id": "2000336",
                            "name": "Sydney, Central Station, Platform 16",
                            "disassembledName": "Central Station, Platform 16",
                            "type": "platform",
                            "coord": [
                                3757275.0,
                                4889146.0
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
                                    3757275.0,
                                    4889102.0
                                ],
                                "niveau": 0
                            },
                            "productClasses": [
                                1,
                                4,
                                5,
                                7,
                                11
                            ],
                            "properties": {
                                "WheelchairAccess": "true",
                                "AREA_NIVEAU_DIVA": "1",
                                "area": "58",
                                "platform": "CE16"
                            },
                            "arrivalTimePlanned": "2022-11-27T17:23:00Z",
                            "arrivalTimeEstimated": "2022-11-27T17:23:00Z"
                        }
                    ],
                    "infos": [
                        {
                            "priority": "normal",
                            "id": "ems-10772",
                            "version": "7",
                            "type": "stopInfo",
                            "urlText": "Escalator at Central Station not available between the Southern end of platforms 24/25 and the concourse",
                            "url": "https://transportnsw.info/alerts/details#/ems-10772",
                            "content": "The escalator between the Southern end of platforms 24/25 and the concourse is temporarily out of service.\n\nIf you need help, ask staff or phone 02 9379 1777.",
                            "subtitle": "Escalator at Central Station not available between the Southern end of platforms 24/25 and the concourse",
                            "properties": {
                                "publisher": "ems.comm.addinfo",
                                "infoType": "stopInfo",
                                "appliesTo": "departingArriving",
                                "stopIDglobalID": "200060:2000344,2000345",
                                "smsText": "Escalator at Central Station not available between the Southern end of platforms 24/25 and the concourse",
                                "speechText": "The escalator at Central Station between the Southern end of platforms 24/25 and the concourse is temporarily out of service.\n\nIf you need help, ask staff or phone 02 9379 1777."
                            }
                        },
                        {
                            "priority": "normal",
                            "id": "ems-3253",
                            "version": "21330283",
                            "type": "stopInfo",
                            "urlText": "Central Station: Access changes and upgrade works",
                            "url": "https://transportnsw.info/alerts/details#/ems-3253",
                            "content": "<div>\n<div>\n<div>\n<div><strong>From Sunday 13 November 2022</strong>, part of Central Walk, the new underground concourse at Central Station, will open to customers.</div>\n<div>&nbsp;</div>\n<div>At this time, Central Walk will not be an accessible path through the station. There are:</div>\n<ul>\n<li>No lifts from Central Walk to access platforms 16 to 23</li>\n<li>Stairs only to exit from Central Walk towards the Eddy Avenue Opal gates</li>\n<li>Escalators on the Redfern end of platforms 16 to 21 that provide access to and from Central Walk</li>\n<li>No escalators from Central Walk to platforms 22 and 23 (only one escalator provides access from platform 22 and 23 down to Central Walk).</li>\n</ul>\n<div><strong>From Sunday 13 November 2022</strong>, a section of the Southern Tunnel will be permanently closed to complete the construction of a new concourse.</div>\n<div>During this period:</div>\n<ul>\n<li>Access from platforms 4 to 11 (Redfern end) into the Southern Tunnel will be closed. Customers alighting from trains on platforms 4 to 12 must exit to the north of the platforms to the Grand Concourse. </li>\n<li>Access from the Southern Concourse (Devonshire Street entrance) to platforms 4 to 12 via the Southern Tunnel will be closed. Customers must use the Grand Concourse for access to platforms 4 to 12.</li>\n<li>Customers entering the station via the Railway Square/Henry Deane Plaza end of Devonshire Street Tunnel must use the Western Forecourt entrance into the Grand Concourse for access to platforms 4 to 12.</li>\n</ul>\n<div>Please follow the signs and staff directions.</div>\n<div>&nbsp;</div>\n<div>If you need assistance, see station staff.</div>\n</div>\n<div>&nbsp;</div>\n<div><strong>Platforms 16-23</strong></div>\n</div>\n</div>\n<div><br />Platform re-levelling and re-tiling works are being undertaken during trackwork weekends.</div>\n<div>&nbsp;</div>\n<div>There will be changes to the floor surface in different areas of each platform, and there will be temporary concrete ramps that connect differences in floor levels.</div>\n<div>&nbsp;</div>\n<div>Hoarding will also be adjusted on each platform to assist the Sydney Metro construction works.</div>\n<div>&nbsp;</div>\n<div>For your safety, please move carefully along the platform and follow directions from staff.</div>\n<div>&nbsp;</div>\n<div><strong>Change to boarding assistance location</strong></div>\n<div><br /><strong>Platform 16, 17</strong></div>\n<div><br />If you are travelling to Central Station and need help to get off the train, please get on via the&nbsp;front&nbsp;door of the&nbsp;fifth&nbsp;train carriage.</div>\n<div>&nbsp;</div>\n<div><strong>Platform 18, 19</strong></div>\n<div>&nbsp;</div>\n<div>If you are travelling to Central Station and need help to get off the train, please get on via the&nbsp;rear&nbsp;door of the&nbsp;fourth&nbsp;train carriage.</div>\n<div>&nbsp;</div>\n<div><strong>Platform 20, 21</strong></div>\n<div>&nbsp;</div>\n<div>If you are travelling to Central Station and need help to get off the train, please get on via the&nbsp;front&nbsp;door of the&nbsp;fifth&nbsp;train carriage.</div>\n<div>&nbsp;</div>\n<div><strong>Platform 22, 23</strong></div>\n<div>&nbsp;</div>\n<div>If you are travelling to Central Station and need help to get off the train, please get on via the&nbsp;rear&nbsp;door of the&nbsp;fourth&nbsp;train carriage.</div>\n<div><br />You can view a <a href=\"https://transportnsw.info/central-station\">map of the station here</a>.</div>",
                            "subtitle": "Central Station: Access changes and upgrade works",
                            "properties": {
                                "publisher": "ems.comm.addinfo",
                                "infoType": "stopInfo",
                                "appliesTo": "departingArriving",
                                "stopIDglobalID": "200060",
                                "smsText": "Central Station: Access changes and upgrade works",
                                "speechText": "Central station access changes and upgrade works are ongoing, please see transport n s w dot info for more information or follow staff directions or signs in place at the station."
                            }
                        }
                    ],
                    "coords": [
                        [
                            3749140.48409,
                            4870773.46259
                        ],
                        [
                            3749147.34688,
                            4870782.14766
                        ]
                    ],
                    "properties": {
                        "PlanLowFloorVehicle": "1",
                        "PlanWheelChairAccess": "1"
                    }
                }
            ],
            "fare": {
                "tickets": [
                    {
                        "id": "REG-SYDNEY_TRAINS_DEFAULT_PEAK-OFFPEAK",
                        "name": "Opal tariff",
                        "comment": "",
                        "URL": "",
                        "currency": "AUD",
                        "priceLevel": "2",
                        "priceBrutto": 3.79,
                        "priceNetto": 0.0,
                        "taxPercent": 0.0,
                        "fromLeg": 0,
                        "toLeg": 0,
                        "net": "nsw",
                        "person": "ADULT",
                        "travellerClass": "SECOND",
                        "timeValidity": "SINGLE",
                        "validMinutes": -1,
                        "isShortHaul": "NO",
                        "returnsAllowed": "NO",
                        "validForOneJourneyOnly": "UNKNOWN",
                        "validForOneOperatorOnly": "UNKNOWN",
                        "numberOfChanges": 0,
                        "nameValidityArea": "",
                        "validFrom": "2022-11-25T17:00:00Z",
                        "validTo": "2098-12-31T13:00:00Z",
                        "properties": {
                            "riderCategoryName": "Adult",
                            "priceTotalFare": "3.79"
                        }
                    },
                    {
                        "id": "CHD-SYDNEY_TRAINS_DEFAULT_PEAK-OFFPEAK",
                        "name": "Opal tariff",
                        "comment": "",
                        "URL": "",
                        "currency": "AUD",
                        "priceLevel": "2",
                        "priceBrutto": 1.89,
                        "priceNetto": 0.0,
                        "taxPercent": 0.0,
                        "fromLeg": 0,
                        "toLeg": 0,
                        "net": "nsw",
                        "person": "CHILD",
                        "travellerClass": "SECOND",
                        "timeValidity": "SINGLE",
                        "validMinutes": -1,
                        "isShortHaul": "NO",
                        "returnsAllowed": "NO",
                        "validForOneJourneyOnly": "UNKNOWN",
                        "validForOneOperatorOnly": "UNKNOWN",
                        "numberOfChanges": 0,
                        "nameValidityArea": "",
                        "validFrom": "2022-11-25T17:00:00Z",
                        "validTo": "2098-12-31T13:00:00Z",
                        "properties": {
                            "riderCategoryName": "Child/Youth",
                            "priceTotalFare": "1.89"
                        }
                    },
                    {
                        "id": "SEN-SYDNEY_TRAINS_DEFAULT_PEAK-OFFPEAK",
                        "name": "Opal tariff",
                        "comment": "",
                        "URL": "",
                        "currency": "AUD",
                        "priceLevel": "2",
                        "priceBrutto": 1.89,
                        "priceNetto": 0.0,
                        "taxPercent": 0.0,
                        "fromLeg": 0,
                        "toLeg": 0,
                        "net": "nsw",
                        "person": "SENIOR",
                        "travellerClass": "SECOND",
                        "timeValidity": "SINGLE",
                        "validMinutes": -1,
                        "isShortHaul": "NO",
                        "returnsAllowed": "NO",
                        "validForOneJourneyOnly": "UNKNOWN",
                        "validForOneOperatorOnly": "UNKNOWN",
                        "numberOfChanges": 0,
                        "nameValidityArea": "",
                        "validFrom": "2022-11-25T17:00:00Z",
                        "validTo": "2098-12-31T13:00:00Z",
                        "properties": {
                            "riderCategoryName": "Senior/Pensioner",
                            "priceTotalFare": "1.89"
                        }
                    },
                    {
                        "id": "YOU-SYDNEY_TRAINS_DEFAULT_PEAK-OFFPEAK",
                        "name": "Opal tariff",
                        "comment": "",
                        "URL": "",
                        "currency": "AUD",
                        "priceLevel": "2",
                        "priceBrutto": 1.89,
                        "priceNetto": 0.0,
                        "taxPercent": 0.0,
                        "fromLeg": 0,
                        "toLeg": 0,
                        "net": "nsw",
                        "person": "SCHOLAR",
                        "travellerClass": "SECOND",
                        "timeValidity": "SINGLE",
                        "validMinutes": -1,
                        "isShortHaul": "NO",
                        "returnsAllowed": "NO",
                        "validForOneJourneyOnly": "UNKNOWN",
                        "validForOneOperatorOnly": "UNKNOWN",
                        "numberOfChanges": 0,
                        "nameValidityArea": "",
                        "validFrom": "2022-11-25T17:00:00Z",
                        "validTo": "2098-12-31T13:00:00Z",
                        "properties": {
                            "riderCategoryName": "Concession",
                            "priceTotalFare": "1.89"
                        }
                    },
                    {
                        "id": "REG-SYDNEY_TRAINS_DEFAULT_PEAK-OFFPEAK",
                        "name": "Opal tariff",
                        "comment": "",
                        "URL": "",
                        "currency": "AUD",
                        "priceLevel": "2",
                        "priceBrutto": 3.79,
                        "priceNetto": 0.0,
                        "taxPercent": 0.0,
                        "fromLeg": 0,
                        "toLeg": 0,
                        "net": "nsw",
                        "person": "ADULT",
                        "travellerClass": "SECOND",
                        "timeValidity": "SINGLE",
                        "validMinutes": -1,
                        "isShortHaul": "NO",
                        "returnsAllowed": "NO",
                        "validForOneJourneyOnly": "UNKNOWN",
                        "validForOneOperatorOnly": "UNKNOWN",
                        "numberOfChanges": -1,
                        "nameValidityArea": "",
                        "validFrom": "2022-11-25T17:00:00Z",
                        "validTo": "2098-12-31T13:00:00Z",
                        "properties": {
                            "riderCategoryName": "Adult",
                            "priceTotalFare": "3.79",
                            "evaluationTicket": "nswFareEnabled"
                        }
                    },
                    {
                        "id": "CHD-SYDNEY_TRAINS_DEFAULT_PEAK-OFFPEAK",
                        "name": "Opal tariff",
                        "comment": "",
                        "URL": "",
                        "currency": "AUD",
                        "priceLevel": "2",
                        "priceBrutto": 1.89,
                        "priceNetto": 0.0,
                        "taxPercent": 0.0,
                        "fromLeg": 0,
                        "toLeg": 0,
                        "net": "nsw",
                        "person": "CHILD",
                        "travellerClass": "SECOND",
                        "timeValidity": "SINGLE",
                        "validMinutes": -1,
                        "isShortHaul": "NO",
                        "returnsAllowed": "NO",
                        "validForOneJourneyOnly": "UNKNOWN",
                        "validForOneOperatorOnly": "UNKNOWN",
                        "numberOfChanges": -1,
                        "nameValidityArea": "",
                        "validFrom": "2022-11-25T17:00:00Z",
                        "validTo": "2098-12-31T13:00:00Z",
                        "properties": {
                            "riderCategoryName": "Child/Youth",
                            "priceTotalFare": "1.89",
                            "evaluationTicket": "nswFareEnabled"
                        }
                    },
                    {
                        "id": "SEN-SYDNEY_TRAINS_DEFAULT_PEAK-OFFPEAK",
                        "name": "Opal tariff",
                        "comment": "",
                        "URL": "",
                        "currency": "AUD",
                        "priceLevel": "2",
                        "priceBrutto": 1.89,
                        "priceNetto": 0.0,
                        "taxPercent": 0.0,
                        "fromLeg": 0,
                        "toLeg": 0,
                        "net": "nsw",
                        "person": "SENIOR",
                        "travellerClass": "SECOND",
                        "timeValidity": "SINGLE",
                        "validMinutes": -1,
                        "isShortHaul": "NO",
                        "returnsAllowed": "NO",
                        "validForOneJourneyOnly": "UNKNOWN",
                        "validForOneOperatorOnly": "UNKNOWN",
                        "numberOfChanges": -1,
                        "nameValidityArea": "",
                        "validFrom": "2022-11-25T17:00:00Z",
                        "validTo": "2098-12-31T13:00:00Z",
                        "properties": {
                            "riderCategoryName": "Senior/Pensioner",
                            "priceTotalFare": "1.89",
                            "evaluationTicket": "nswFareEnabled"
                        }
                    },
                    {
                        "id": "YOU-SYDNEY_TRAINS_DEFAULT_PEAK-OFFPEAK",
                        "name": "Opal tariff",
                        "comment": "",
                        "URL": "",
                        "currency": "AUD",
                        "priceLevel": "2",
                        "priceBrutto": 1.89,
                        "priceNetto": 0.0,
                        "taxPercent": 0.0,
                        "fromLeg": 0,
                        "toLeg": 0,
                        "net": "nsw",
                        "person": "SCHOLAR",
                        "travellerClass": "SECOND",
                        "timeValidity": "SINGLE",
                        "validMinutes": -1,
                        "isShortHaul": "NO",
                        "returnsAllowed": "NO",
                        "validForOneJourneyOnly": "UNKNOWN",
                        "validForOneOperatorOnly": "UNKNOWN",
                        "numberOfChanges": -1,
                        "nameValidityArea": "",
                        "validFrom": "2022-11-25T17:00:00Z",
                        "validTo": "2098-12-31T13:00:00Z",
                        "properties": {
                            "riderCategoryName": "Concession",
                            "priceTotalFare": "1.89",
                            "evaluationTicket": "nswFareEnabled"
                        }
                    }
                ],
                "zones": [
                    {
                        "net": "nsw",
                        "toLeg": 0,
                        "fromLeg": 0,
                        "neutralZone": "",
                        "zones": []
                    },
                    {
                        "net": "nsw",
                        "toLeg": 0,
                        "fromLeg": 0,
                        "neutralZone": "",
                        "zones": []
                    }
                ]
            },
            "daysOfService": {
                "rvb": "0800000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000"
            }
        }
    ]
}
"""