package com.example.data

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin

data class MapCity(
    val id: String,
    val name: String,
    val x: Float,
    val z: Float,
    val radius: Float,
    val accentHex: Long
)

data class MapRegion(
    val id: String,
    val name: String,
    val x: Float,
    val z: Float,
    val radius: Float
)

data class MapBridge(
    val x1: Float,
    val z1: Float,
    val x2: Float,
    val z2: Float,
    val width: Float
)

data class MapRoad(
    val kind: String, // "highway" | "street" | "dirt"
    val width: Float,
    val pts: List<Pair<Float, Float>>
)

data class MapPier(
    val x: Float,
    val z: Float,
    val len: Float,
    val width: Float,
    val rotY: Float,
    val kind: String
)

/**
 * Exact Kotlin mirror of app/src/main/assets/solaris_map.js so the 3D world,
 * minimap, and full-screen open tactical map stay 100% synchronized.
 */
object SolarisMapData {
    const val MAP_HALF_SIZE = 260f

    val cities: List<MapCity> = listOf(
        MapCity("solaris_city", "SOLARIS CITY", -106f, -42f, 44f, 0xFF38BDF8),
        MapCity("forte_militar", "FORTE MILITAR", 8f, -126f, 44f, 0xFFF59E0B),
        MapCity("vila_nova", "VILA NOVA", 112f, -46f, 42f, 0xFFFB923C),
        MapCity("porto_solaris", "PORTO SOLARIS", -128f, 70f, 42f, 0xFF0EA5E9),
        MapCity("vale_sombrio", "VALE SOMBRIO", 4f, 128f, 46f, 0xFFA8A29E),
        MapCity("costa_dourada", "COSTA DOURADA", 126f, 76f, 42f, 0xFF22D3EE)
    )

    val regions: List<MapRegion> = listOf(
        MapRegion("pico_radio", "PICO DO RÁDIO", -16f, 14f, 26f),
        MapRegion("pico_radar", "MORRO DO RADAR", -46f, -158f, 24f),
        MapRegion("vila_rio", "VILA DO RIO", -58f, -4f, 20f),
        MapRegion("bosque_sul", "BOSQUE SUL", 66f, 96f, 26f),
        MapRegion("enseada_oeste", "ENSEADA OESTE", -178f, 16f, 26f),
        MapRegion("planalto_leste", "PLANALTO LESTE", 74f, -102f, 26f)
    )

    val riverPoints: List<Pair<Float, Float>> = listOf(
        -245f to -138f,
        -184f to -118f,
        -136f to -104f,
        -86f to -86f,
        -36f to -60f,
        14f to -28f,
        54f to 6f,
        98f to 22f,
        148f to 8f,
        196f to -14f,
        255f to -34f
    )

    val bridges: List<MapBridge> = listOf(
        MapBridge(-116f, -76f, -102f, -118f, 8.0f),
        MapBridge(-44f, -44f, -28f, -82f, 8.4f),
        MapBridge(28f, 8f, 56f, -26f, 8.6f),
        MapBridge(112f, 42f, 124f, -4f, 8.0f)
    )

    val piers: List<MapPier> = listOf(
        MapPier(-168f, 54f, 38f, 8.5f, (Math.PI / 2).toFloat(), "concrete"),
        MapPier(-168f, 86f, 42f, 9.0f, (Math.PI / 2).toFloat(), "concrete"),
        MapPier(164f, 99f, 34f, 6.4f, (Math.PI * 0.34).toFloat(), "wood")
    )

    val seaStacks: List<Triple<Float, Float, Float>> = listOf(
        Triple(-210f, -68f, 11f),
        Triple(-216f, 46f, 13f),
        Triple(-188f, 156f, 12f),
        Triple(-92f, 198f, 11f),
        Triple(78f, 206f, 10f),
        Triple(212f, 134f, 10f),
        Triple(222f, 46f, 11f),
        Triple(196f, -138f, 13f),
        Triple(-128f, -198f, 12f),
        Triple(54f, -214f, 10f)
    )

    val roads: List<MapRoad> = listOf(
        // Main ring highway (exact match with solaris_map.js)
        MapRoad("highway", 7.4f, listOf(-136f to -42f, -134f to -66f, -116f to -76f)),
        MapRoad("highway", 7.4f, listOf(-102f to -118f, -78f to -126f, -48f to -128f, -26f to -126f)),
        MapRoad("highway", 7.4f, listOf(-26f to -126f, -20f to -148f, 8f to -152f, 38f to -148f, 46f to -126f)),
        MapRoad("highway", 7.4f, listOf(46f to -126f, 76f to -118f, 98f to -96f, 112f to -72f)),
        MapRoad("highway", 7.4f, listOf(112f to -22f, 120f to -12f, 124f to -4f)),
        MapRoad("highway", 7.4f, listOf(112f to 42f, 106f to 54f, 102f to 66f)),
        MapRoad("highway", 7.4f, listOf(102f to 66f, 90f to 96f, 68f to 120f, 34f to 134f)),
        MapRoad("highway", 7.4f, listOf(-26f to 134f, -58f to 126f, -88f to 108f, -102f to 92f, -102f to 70f)),
        MapRoad("highway", 7.4f, listOf(-128f to 40f, -136f to 14f, -138f to -14f, -136f to -42f)),
        // Cross-island connectors
        MapRoad("highway", 7.0f, listOf(-72f to -42f, -58f to -44f, -44f to -44f)),
        MapRoad("highway", 7.0f, listOf(-28f to -82f, -26f to -106f, -26f to -126f)),
        MapRoad("highway", 7.0f, listOf(-72f to -42f, -66f to -12f, -56f to 20f, -22f to 54f, 10f to 32f, 28f to 8f)),
        MapRoad("highway", 7.0f, listOf(56f to -26f, 70f to -40f, 86f to -50f)),
        MapRoad("highway", 6.8f, listOf(28f to 8f, 36f to 36f, 34f to 62f, 18f to 82f, 4f to 96f)),
        MapRoad("highway", 6.8f, listOf(-102f to 70f, -66f to 62f, -22f to 54f, 34f to 62f, 72f to 64f, 102f to 66f)),
        // 1. Solaris City
        MapRoad("street", 5.4f, listOf(-136f to -42f, -122f to -42f, -122f to -62f, -72f to -62f, -72f to -42f)),
        MapRoad("street", 5.4f, listOf(-136f to -42f, -122f to -42f, -122f to -14f, -106f to -10f, -72f to -12f, -72f to -42f)),
        MapRoad("street", 5.0f, listOf(-116f to -76f, -106f to -62f)),
        MapRoad("street", 5.0f, listOf(-106f to -10f, -106f to 2f, -66f to -12f)),
        // 2. Forte Militar
        MapRoad("street", 5.6f, listOf(-26f to -126f, -22f to -104f, 40f to -104f, 46f to -126f)),
        MapRoad("street", 5.0f, listOf(38f to -148f, 38f to -104f)),
        MapRoad("street", 4.8f, listOf(-20f to -148f, -22f to -104f)),
        // 3. Vila Nova
        MapRoad("street", 5.0f, listOf(112f to -72f, 134f to -64f, 140f to -46f, 132f to -26f, 112f to -22f)),
        MapRoad("street", 5.0f, listOf(112f to -22f, 92f to -30f, 86f to -50f, 94f to -66f, 112f to -72f)),
        MapRoad("street", 4.4f, listOf(86f to -50f, 102f to -47f)),
        MapRoad("street", 4.4f, listOf(140f to -46f, 122f to -46f)),
        MapRoad("street", 4.4f, listOf(112f to -72f, 112f to -56f)),
        MapRoad("street", 4.4f, listOf(112f to -22f, 112f to -36f)),
        // 4. Porto Solaris
        MapRoad("street", 5.4f, listOf(-150f to 48f, -150f to 94f, -128f to 94f, -102f to 92f)),
        MapRoad("street", 5.2f, listOf(-150f to 54f, -102f to 54f)),
        MapRoad("street", 5.2f, listOf(-150f to 70f, -102f to 70f)),
        MapRoad("street", 5.2f, listOf(-150f to 86f, -102f to 86f)),
        MapRoad("street", 5.0f, listOf(-128f to 40f, -128f to 94f)),
        MapRoad("street", 5.0f, listOf(-102f to 54f, -102f to 92f)),
        // 5. Vale Sombrio
        MapRoad("street", 5.4f, listOf(4f to 96f, 28f to 108f, 34f to 134f, 18f to 154f, -10f to 154f, -26f to 134f, -20f to 108f, 4f to 96f)),
        MapRoad("street", 5.2f, listOf(4f to 96f, 4f to 122f)),
        // 6. Costa Dourada
        MapRoad("street", 5.0f, listOf(102f to 66f, 114f to 52f, 136f to 56f, 150f to 72f, 152f to 92f, 138f to 106f, 110f to 104f, 90f to 96f)),
        // Dirt trails
        MapRoad("dirt", 4.2f, listOf(-22f to 54f, -38f to 38f, -38f to 16f, -26f to 2f, -16f to 14f)),
        MapRoad("dirt", 4.2f, listOf(-20f to -148f, -34f to -152f, -46f to -158f)),
        MapRoad("dirt", 3.8f, listOf(-138f to -14f, -160f to 4f, -166f to 26f, -150f to 48f)),
        MapRoad("dirt", 3.8f, listOf(34f to 134f, 62f to 108f, 90f to 96f)),
        MapRoad("dirt", 3.8f, listOf(46f to -126f, 70f to -102f, 98f to -96f))
    )

    fun shoreRadius(angleRad: Double): Float {
        var r = 212.0 +
            sin(angleRad * 3.0 + 0.5) * 14.0 +
            cos(angleRad * 5.0 - 1.1) * 9.0 +
            sin(angleRad * 7.0 + 2.2) * 5.0
        val bayDiff = atan2(sin(angleRad - 0.58), cos(angleRad - 0.58))
        r -= exp(-(bayDiff * bayDiff) / 0.14) * 26.0
        val portDiff = atan2(sin(angleRad - 2.66), cos(angleRad - 2.66))
        r += exp(-(portDiff * portDiff) / 0.18) * 14.0
        val northDiff = atan2(sin(angleRad + 1.54), cos(angleRad + 1.54))
        r += exp(-(northDiff * northDiff) / 0.22) * 10.0
        return r.toFloat()
    }

    val coastlineWorld: List<Pair<Float, Float>> by lazy {
        val segs = 96
        List(segs) { i ->
            val a = (i.toDouble() / segs.toDouble()) * Math.PI * 2.0
            val r = shoreRadius(a)
            (cos(a) * r).toFloat() to (sin(a) * r).toFloat()
        }
    }

    fun regionNameAt(x: Float, z: Float): String {
        cities.forEach { c ->
            if (hypot(x - c.x, z - c.z) <= c.radius + 4f) return c.name
        }
        regions.forEach { r ->
            if (hypot(x - r.x, z - r.z) <= r.radius) return r.name
        }
        val dist = hypot(x, z)
        val sr = shoreRadius(atan2(z.toDouble(), x.toDouble()))
        if (dist > sr - 14f) return "PRAIA SOLARIS"
        return "ILHA SOLARIS"
    }
}
