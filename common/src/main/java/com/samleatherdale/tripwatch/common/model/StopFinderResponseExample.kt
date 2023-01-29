package com.samleatherdale.tripwatch.common.model

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private val decoder = Json {
    ignoreUnknownKeys = true
}

fun getStopFinderResponseExample(): List<GenericStopFinderLocation> {
    return decoder.decodeFromString<List<StopFinderLocation>>(stopFinderExampleJson)
        .map { GenericStopFinderLocation(it.id, it.name, it.productClasses) }
}

const val stopFinderExampleJson = """
[
    {
        "id": "10101229",
        "name": "Parramatta Interchange, Parramatta",
        "disassembledName": "Parramatta Interchange",
        "type": "stop",
        "matchQuality": 983005,
        "isBest": false,
        "productClasses": [
            1,
            5,
            11
        ],
        "parent": {
            "id": "placeID:95346013:1",
            "name": "Parramatta",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10101229",
                "type": "stop",
                "productClasses": [
                    1,
                    5,
                    11
                ],
                "connectingMode": 100
            }
        ]
    },
    {
        "id": "10118981",
        "name": "Alfred St at Hassall St, Parramatta, Parramatta",
        "disassembledName": "Alfred St at Hassall St, Parramatta",
        "type": "stop",
        "matchQuality": 971005,
        "isBest": false,
        "productClasses": [
            5,
            11
        ],
        "parent": {
            "id": "placeID:95346013:1",
            "name": "Parramatta",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10118981",
                "type": "stop",
                "productClasses": [
                    5,
                    11
                ],
                "connectingMode": 100
            }
        ]
    },
    {
        "id": "10118913",
        "name": "Alfred St before Oak St, Parramatta, Parramatta",
        "disassembledName": "Alfred St before Oak St, Parramatta",
        "type": "stop",
        "matchQuality": 971005,
        "isBest": false,
        "productClasses": [
            5,
            11
        ],
        "parent": {
            "id": "placeID:95346013:1",
            "name": "Parramatta",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10118913",
                "type": "stop",
                "productClasses": [
                    5,
                    11
                ],
                "connectingMode": 100
            }
        ]
    },
    {
        "id": "10118983",
        "name": "All Saints' Anglican Church, Victoria Rd, Parramatta, Parramatta",
        "disassembledName": "All Saints' Anglican Church, Victoria Rd, Parramatta",
        "type": "stop",
        "matchQuality": 960005,
        "isBest": false,
        "productClasses": [
            5,
            11
        ],
        "parent": {
            "id": "placeID:95346013:1",
            "name": "Parramatta",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10118983",
                "type": "stop",
                "productClasses": [
                    5,
                    11
                ],
                "connectingMode": 100
            }
        ]
    },
    {
        "id": "10112602",
        "name": "Annandale Hotel, Parramatta Rd, Annandale, Annandale",
        "disassembledName": "Annandale Hotel, Parramatta Rd, Annandale",
        "type": "stop",
        "matchQuality": 966005,
        "isBest": false,
        "productClasses": [
            5,
            11
        ],
        "parent": {
            "id": "placeID:95333001:1",
            "name": "Annandale",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10112602",
                "type": "stop",
                "productClasses": [
                    5,
                    11
                ],
                "connectingMode": 100
            }
        ]
    },
    {
        "id": "10117633",
        "name": "Ashfield Park, Parramatta Rd, Ashfield, Ashfield",
        "disassembledName": "Ashfield Park, Parramatta Rd, Ashfield",
        "type": "stop",
        "matchQuality": 969005,
        "isBest": false,
        "productClasses": [
            5,
            11
        ],
        "parent": {
            "id": "placeID:95303001:1",
            "name": "Ashfield",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10117633",
                "type": "stop",
                "productClasses": [
                    5,
                    11
                ],
                "connectingMode": 100
            }
        ]
    },
    {
        "id": "10118354",
        "name": "Auburn North Public School, Parramatta Rd, Auburn, Auburn",
        "disassembledName": "Auburn North Public School, Parramatta Rd, Auburn",
        "type": "stop",
        "matchQuality": 958005,
        "isBest": false,
        "productClasses": [
            5
        ],
        "parent": {
            "id": "placeID:95304001:1",
            "name": "Auburn",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10118354",
                "type": "stop",
                "productClasses": [
                    5
                ],
                "connectingMode": 100
            }
        ]
    },
    {
        "id": "10118968",
        "name": "Bayanami Public School, Marist Pl, Parramatta, Parramatta",
        "disassembledName": "Bayanami Public School, Marist Pl, Parramatta",
        "type": "stop",
        "matchQuality": 962005,
        "isBest": false,
        "productClasses": [
            11
        ],
        "parent": {
            "id": "placeID:95346013:1",
            "name": "Parramatta",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10118968",
                "type": "stop",
                "productClasses": [
                    11
                ],
                "connectingMode": 100
            }
        ]
    },
    {
        "id": "10119043",
        "name": "Bellevue St after Romani St, North Parramatta, North Parramatta",
        "disassembledName": "Bellevue St after Romani St, North Parramatta",
        "type": "stop",
        "matchQuality": 961005,
        "isBest": false,
        "productClasses": [
            11
        ],
        "parent": {
            "id": "placeID:95346010:1",
            "name": "North Parramatta",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10119043",
                "type": "stop",
                "productClasses": [
                    11
                ],
                "connectingMode": 100
            }
        ]
    },
    {
        "id": "10118885",
        "name": "Bellevue St at Buller St, North Parramatta, North Parramatta",
        "disassembledName": "Bellevue St at Buller St, North Parramatta",
        "type": "stop",
        "matchQuality": 964005,
        "isBest": false,
        "productClasses": [
            11
        ],
        "parent": {
            "id": "placeID:95346010:1",
            "name": "North Parramatta",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10118885",
                "type": "stop",
                "productClasses": [
                    11
                ],
                "connectingMode": 100
            }
        ]
    },
    {
        "id": "10119003",
        "name": "Bellevue St opp Buller St, North Parramatta, North Parramatta",
        "disassembledName": "Bellevue St opp Buller St, North Parramatta",
        "type": "stop",
        "matchQuality": 963005,
        "isBest": false,
        "productClasses": [
            11
        ],
        "parent": {
            "id": "placeID:95346010:1",
            "name": "North Parramatta",
            "type": "locality"
        },
        "assignedStops": [
            {
                "id": "10119003",
                "type": "stop",
                "productClasses": [
                    11
                ],
                "connectingMode": 100
            }
        ]
    }
]
"""