package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

data class ZenWeatherData(
    val temperatureCelsius: Double,
    val apparentCelsius: Double? = null,
    val conditionLabel: String,
    val weatherCode: Int,
    val isDay: Boolean = true,
    val windSpeedKmh: Double? = null,
    val locationLabel: String,
    val fetchedAtMs: Long = System.currentTimeMillis()
)

data class ZenNewsItem(
    val title: String,
    val source: String,
    val url: String,
    val publishedLabel: String = ""
)

data class ZenHomeLocationInfo(
    val latitude: Double,
    val longitude: Double,
    val city: String,
    val adminArea: String,
    val countryName: String,
    val countryCode: String,
    val displayLabel: String
)

data class ZenHomeFeedState(
    val isLoading: Boolean = false,
    val weather: ZenWeatherData? = null,
    val news: List<ZenNewsItem> = emptyList(),
    val locationLabel: String? = null,
    val locationPermissionGranted: Boolean = false,
    val locationPromptDismissedInSession: Boolean = false,
    val lastFetchedAtMs: Long = 0L,
    val errorMessage: String? = null
)

data class ZenHomeFeedResult(
    val weather: ZenWeatherData?,
    val news: List<ZenNewsItem>,
    val locationLabel: String?,
    val errorMessage: String?
)

object ZenHomeFeedRepository {

    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val READ_TIMEOUT_MS = 8_000

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun fetchHomeFeed(
        context: Context,
        wantWeather: Boolean,
        wantNews: Boolean
    ): ZenHomeFeedResult = withContext(Dispatchers.IO) {
        if (!hasCoarseLocationPermission(context)) {
            return@withContext ZenHomeFeedResult(
                weather = null,
                news = emptyList(),
                locationLabel = null,
                errorMessage = "Location permission is required to show local weather and news."
            )
        }

        val locationInfo = resolveCoarseLocation(context)
        if (locationInfo == null) {
            return@withContext ZenHomeFeedResult(
                weather = null,
                news = emptyList(),
                locationLabel = null,
                errorMessage = "Unable to determine your device location yet. Ensure device location is turned on."
            )
        }

        var weather: ZenWeatherData? = null
        var news: List<ZenNewsItem> = emptyList()
        var error: String? = null

        if (wantWeather) {
            weather = runCatching {
                val url = String.format(
                    Locale.US,
                    "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m,is_day&timezone=auto",
                    locationInfo.latitude,
                    locationInfo.longitude
                )
                val body = httpGetText(url)
                parseOpenMeteoJson(body, locationInfo.displayLabel)
            }.onFailure {
                error = "Could not load weather right now."
            }.getOrNull()
        }

        if (wantNews) {
            news = runCatching {
                val rssUrl = buildLocalNewsRssUrl(locationInfo, Locale.getDefault())
                val fetched = httpGetStream(rssUrl) { stream -> parseGoogleNewsRss(stream) }
                if (fetched.isNotEmpty()) {
                    fetched
                } else {
                    val fallbackUrl = buildLocalNewsRssUrl(null, Locale.getDefault())
                    httpGetStream(fallbackUrl) { stream -> parseGoogleNewsRss(stream) }
                }
            }.onFailure {
                if (error == null) error = "Could not load local news right now."
            }.getOrDefault(emptyList())
        }

        ZenHomeFeedResult(
            weather = weather,
            news = news,
            locationLabel = locationInfo.displayLabel,
            errorMessage = if (weather == null && news.isEmpty()) error else null
        )
    }

    @SuppressLint("MissingPermission")
    suspend fun resolveCoarseLocation(context: Context): ZenHomeLocationInfo? {
        if (!hasCoarseLocationPermission(context)) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null

        val lastKnown: Location? = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        ).mapNotNull { provider ->
            runCatching {
                if (lm.isProviderEnabled(provider) || provider == LocationManager.PASSIVE_PROVIDER) {
                    lm.getLastKnownLocation(provider)
                } else {
                    null
                }
            }.getOrNull()
        }.maxByOrNull { it.time }

        val resolvedLocation = lastKnown ?: requestSingleCoarseFix(context, lm) ?: return null
        return reverseGeocode(context, resolvedLocation.latitude, resolvedLocation.longitude)
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleCoarseFix(
        context: Context,
        lm: LocationManager
    ): Location? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val provider = when {
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            else -> return null
        }
        return withTimeoutOrNull(4_500L) {
            suspendCancellableCoroutine { cont ->
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    lm.getCurrentLocation(
                        provider,
                        signal,
                        context.mainExecutor
                    ) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }

    private suspend fun reverseGeocode(
        context: Context,
        latitude: Double,
        longitude: Double
    ): ZenHomeLocationInfo {
        val locale = Locale.getDefault()
        val address: Address? = if (!Geocoder.isPresent()) {
            null
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            withTimeoutOrNull(3_000L) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        Geocoder(context, locale).getFromLocation(latitude, longitude, 1) { list ->
                            if (cont.isActive) cont.resume(list.firstOrNull())
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } else {
            @Suppress("DEPRECATION")
            runCatching {
                Geocoder(context, locale).getFromLocation(latitude, longitude, 1)?.firstOrNull()
            }.getOrNull()
        }

        val city = address?.locality?.takeIf { it.isNotBlank() }
            ?: address?.subAdminArea?.takeIf { it.isNotBlank() }
            ?: ""
        val adminArea = address?.adminArea?.takeIf { it.isNotBlank() } ?: ""
        val countryName = address?.countryName?.takeIf { it.isNotBlank() } ?: locale.displayCountry
        val countryCode = address?.countryCode?.takeIf { it.length == 2 }?.uppercase(Locale.US)
            ?: locale.country.takeIf { it.length == 2 }?.uppercase(Locale.US)
            ?: "US"

        val displayLabel = listOf(city, adminArea.ifBlank { countryName })
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
            .ifBlank {
                String.format(Locale.US, "%.2f°, %.2f°", latitude, longitude)
            }

        return ZenHomeLocationInfo(
            latitude = latitude,
            longitude = longitude,
            city = city,
            adminArea = adminArea,
            countryName = countryName,
            countryCode = countryCode,
            displayLabel = displayLabel
        )
    }

    fun buildLocalNewsRssUrl(
        location: ZenHomeLocationInfo?,
        locale: Locale = Locale.getDefault()
    ): String {
        val lang = locale.language.takeIf { it.length == 2 }?.lowercase(Locale.US) ?: "en"
        val country = location?.countryCode?.takeIf { it.length == 2 }?.uppercase(Locale.US)
            ?: locale.country.takeIf { it.length == 2 }?.uppercase(Locale.US)
            ?: "US"
        val ceid = "$country:$lang"
        val hl = "$lang-$country"
        val query = location?.let { loc ->
            listOf(loc.city, loc.adminArea)
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(" ")
                .ifBlank { loc.countryName }
        }.orEmpty().trim()

        return if (query.isNotBlank()) {
            "https://news.google.com/rss/search?q=${Uri.encode(query)}&hl=$hl&gl=$country&ceid=$ceid"
        } else {
            "https://news.google.com/rss?hl=$hl&gl=$country&ceid=$ceid"
        }
    }

    fun parseOpenMeteoJson(
        jsonText: String,
        locationLabel: String,
        nowMs: Long = System.currentTimeMillis()
    ): ZenWeatherData? {
        if (jsonText.isBlank()) return null
        return runCatching {
            val root = JSONObject(jsonText)
            val current = root.optJSONObject("current") ?: root.optJSONObject("current_weather")
                ?: return@runCatching null
            val temp = when {
                current.has("temperature_2m") -> current.getDouble("temperature_2m")
                current.has("temperature") -> current.getDouble("temperature")
                else -> return@runCatching null
            }
            val apparent = if (current.has("apparent_temperature")) {
                current.optDouble("apparent_temperature").takeIf { !it.isNaN() }
            } else null
            val code = when {
                current.has("weather_code") -> current.optInt("weather_code", 0)
                current.has("weathercode") -> current.optInt("weathercode", 0)
                else -> 0
            }
            val wind = when {
                current.has("wind_speed_10m") -> current.optDouble("wind_speed_10m").takeIf { !it.isNaN() }
                current.has("windspeed") -> current.optDouble("windspeed").takeIf { !it.isNaN() }
                else -> null
            }
            val isDay = when {
                current.has("is_day") -> current.optInt("is_day", 1) == 1
                else -> true
            }
            ZenWeatherData(
                temperatureCelsius = temp,
                apparentCelsius = apparent,
                conditionLabel = weatherCodeToDescription(code),
                weatherCode = code,
                isDay = isDay,
                windSpeedKmh = wind,
                locationLabel = locationLabel,
                fetchedAtMs = nowMs
            )
        }.getOrNull()
    }

    fun parseGoogleNewsRss(xmlStream: InputStream, maxItems: Int = 8): List<ZenNewsItem> {
        val items = mutableListOf<ZenNewsItem>()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
        val parser = factory.newPullParser()
        parser.setInput(xmlStream, "UTF-8")

        var inItem = false
        var title = ""
        var link = ""
        var source = ""
        var pubDate = ""
        var currentTag: String? = null

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && items.size < maxItems) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val name = parser.name?.lowercase(Locale.US)
                    if (name == "item") {
                        inItem = true
                        title = ""
                        link = ""
                        source = ""
                        pubDate = ""
                    } else if (inItem) {
                        currentTag = name
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inItem && currentTag != null) {
                        val text = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> title += text
                            "link" -> link += text
                            "source" -> source += text
                            "pubdate" -> pubDate += text
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val name = parser.name?.lowercase(Locale.US)
                    if (name == "item" && inItem) {
                        val trimmedTitle = title.trim()
                        val trimmedLink = link.trim()
                        val trimmedSource = source.trim()
                        if (trimmedTitle.isNotBlank() && trimmedLink.startsWith("http")) {
                            val cleanedTitle = if (trimmedSource.isNotBlank() && trimmedTitle.endsWith(" - $trimmedSource")) {
                                trimmedTitle.removeSuffix(" - $trimmedSource").trim()
                            } else {
                                trimmedTitle
                            }
                            val resolvedSource = trimmedSource.ifBlank {
                                trimmedTitle.substringAfterLast(" - ", "").takeIf { it.length in 2..40 } ?: "News"
                            }
                            items.add(
                                ZenNewsItem(
                                    title = cleanedTitle,
                                    source = resolvedSource,
                                    url = trimmedLink,
                                    publishedLabel = formatPubDateShort(pubDate.trim())
                                )
                            )
                        }
                        inItem = false
                        currentTag = null
                    } else if (name == currentTag) {
                        currentTag = null
                    }
                }
            }
            eventType = parser.next()
        }
        return items
    }

    fun weatherCodeToDescription(code: Int): String = when (code) {
        0 -> "Clear sky"
        1 -> "Mainly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67 -> "Rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Rain showers"
        85, 86 -> "Snow showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Fair"
    }

    private fun formatPubDateShort(raw: String): String {
        if (raw.isBlank()) return ""
        // Example RSS pubDate: "Sun, 06 Dec 2026 15:30:00 GMT" -> "06 Dec · 15:30"
        val parts = raw.split(" ").filter { it.isNotBlank() }
        return if (parts.size >= 5 && parts[4].length >= 5) {
            "${parts[1]} ${parts[2]} · ${parts[4].take(5)}"
        } else {
            raw.take(16)
        }
    }

    private fun httpGetText(urlString: String): String {
        return httpGetStream(urlString) { stream ->
            stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
    }

    private fun <T> httpGetStream(urlString: String, reader: (InputStream) -> T): T {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            requestMethod = "GET"
            setRequestProperty("User-Agent", "ZenBrowser/1.0 (Android)")
        }
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            if (code !in 200..299 || stream == null) {
                throw IllegalStateException("HTTP $code from $urlString")
            }
            return stream.use(reader)
        } finally {
            conn.disconnect()
        }
    }
}
