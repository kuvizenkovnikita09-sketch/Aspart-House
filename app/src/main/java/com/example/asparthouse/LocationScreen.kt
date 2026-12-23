package com.example.asparthouse

import androidx.compose.foundation.layout.Box
import android.location.Address
import android.location.Geocoder
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.clip

@Suppress("DEPRECATION")
@Composable
fun LocationScreen(
    onContinue: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val background = Color(0xFF100B1A)
    val panel = Color(0xFF211831)
    val purple = Color(0xFF9C4DFF)
    val muted = Color(0xFFC5B9D5)

    val shape = RoundedCornerShape(16.dp)

    var query by rememberSaveable {
        mutableStateOf("")
    }

    var country by rememberSaveable {
        mutableStateOf("")
    }

    var city by rememberSaveable {
        mutableStateOf("")
    }

    var street by rememberSaveable {
        mutableStateOf("")
    }

    var house by rememberSaveable {
        mutableStateOf("")
    }

    var selectedPoint by remember {
        mutableStateOf<GeoPoint?>(null)
    }

    var suggestions by remember {
        mutableStateOf<List<Address>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var searching by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf("")
    }

    var requestId by remember {
        mutableStateOf(0)
    }

    val mapView = remember(context) {

        Configuration.getInstance().load(
            context,
            context.getSharedPreferences("osmdroid", 0)
        )

        Configuration.getInstance().userAgentValue =
            context.packageName

        MapView(context).apply {

            setTileSource(TileSourceFactory.MAPNIK)

            setMultiTouchControls(true)

            controller.setZoom(4.0)

            controller.setCenter(
                GeoPoint(55.75, 37.61)
            )
        }
    }

    fun fillAddress(result: Address) {

        country = result.countryName.orEmpty()

        city = result.locality
            ?: result.subAdminArea
                    ?: result.adminArea
                    ?: ""

        street = result.thoroughfare.orEmpty()

        house = result.subThoroughfare.orEmpty()
    }

    fun addressLabel(result: Address): String {

        return (0..result.maxAddressLineIndex)
            .mapNotNull {
                result.getAddressLine(it)
            }
            .joinToString(", ")
    }

    fun selectPoint(point: GeoPoint) {

        requestId++

        val currentRequest = requestId

        selectedPoint = point

        suggestions = emptyList()

        query = ""

        searching = false

        country = ""
        city = ""
        street = ""
        house = ""

        loading = true

        message = "Определяем адрес…"

        scope.launch {

            val result = withContext(Dispatchers.IO) {

                try {

                    Geocoder(
                        context,
                        Locale.getDefault()
                    ).getFromLocation(
                        point.latitude,
                        point.longitude,
                        1
                    )?.firstOrNull()

                } catch (e: Exception) {

                    null
                }
            }

            if (currentRequest != requestId) {
                return@launch
            }

            if (result != null) {

                fillAddress(result)

                message = "Проверь найденный адрес."

            } else {

                message =
                    "Адрес не найден. Заполни недостающие поля."
            }

            loading = false
        }
    }

    val onMapPoint by rememberUpdatedState<(GeoPoint) -> Unit>(
        { point -> selectPoint(point) }
    )

    DisposableEffect(mapView) {

        val eventsOverlay = MapEventsOverlay(

            object : MapEventsReceiver {

                override fun singleTapConfirmedHelper(
                    point: GeoPoint
                ): Boolean {

                    onMapPoint(point)

                    return true
                }

                override fun longPressHelper(
                    point: GeoPoint
                ): Boolean {

                    onMapPoint(point)

                    return true
                }
            }
        )

        mapView.overlays.add(0, eventsOverlay)

        mapView.onResume()

        onDispose {

            mapView.onPause()

            mapView.onDetach()
        }
    }

    LaunchedEffect(query) {

        val text = query.trim()

        suggestions = emptyList()

        searching = false

        if (text.length < 3) {
            return@LaunchedEffect
        }

        delay(500)

        searching = true

        val results = withContext(Dispatchers.IO) {

            try {

                Geocoder(
                    context,
                    Locale.getDefault()
                ).getFromLocationName(
                    text,
                    5
                ).orEmpty()

            } catch (e: Exception) {

                emptyList<Address>()
            }
        }

        suggestions = results

        searching = false

        if (results.isEmpty()) {

            message =
                "Ничего не найдено. Уточни адрес."
        }
    }

    val address = listOf(
        country,
        city,
        street,
        house
    ).joinToString(", ") {
        it.trim()
    }

    val valid =
        country.isNotBlank() &&
                city.isNotBlank() &&
                street.isNotBlank() &&
                house.isNotBlank() &&
                !loading &&
                !searching

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .systemBarsPadding()
            .imePadding()
            .padding(
                horizontal = 16.dp,
                vertical = 12.dp
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Выбор адреса",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Найди адрес или выбери точку на карте.",
                color = muted,
                fontSize = 15.sp
            )

            OutlinedTextField(
                value = query,

                onValueChange = {

                    query = it

                    requestId++

                    loading = false

                    message = ""
                },

                modifier = Modifier.fillMaxWidth(),

                label = {
                    Text("Поиск адреса")
                },

                placeholder = {
                    Text("Город, улица, дом")
                },

                singleLine = true,

                shape = shape,

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = purple,
                    unfocusedBorderColor = muted,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLabelColor = purple,
                    unfocusedLabelColor = muted
                )
            )

            if (searching) {

                Text(
                    text = "Ищем адрес…",
                    color = muted
                )
            }

            suggestions.forEach { result ->

                Text(
                    text = addressLabel(result),
                    color = Color.White,

                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(panel)
                        .clickable {

                            requestId++

                            loading = false

                            searching = false

                            fillAddress(result)

                            if (
                                result.hasLatitude() &&
                                result.hasLongitude()
                            ) {

                                val point = GeoPoint(
                                    result.latitude,
                                    result.longitude
                                )

                                selectedPoint = point

                                mapView.controller.setZoom(17.0)

                                mapView.controller.setCenter(point)

                            } else {

                                selectedPoint = null
                            }

                            query = ""

                            suggestions = emptyList()

                            message =
                                "Проверь адрес перед подтверждением."

                        }
                        .padding(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(shape)
                    .background(purple)
                    .padding(2.dp)
            ) {

                AndroidView(
                    factory = { mapView },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                    update = { map ->

                        map.overlays.removeAll { it is Marker }

                        selectedPoint?.let { point ->

                            val marker = Marker(map).apply {
                                position = point
                                title = "Выбранный адрес"

                                setAnchor(
                                    Marker.ANCHOR_CENTER,
                                    Marker.ANCHOR_BOTTOM
                                )
                            }

                            map.overlays.add(marker)
                        }

                        map.invalidate()
                    }
                )
            }

            Text(
                text = "Нажми на карту, чтобы выбрать точку.",
                color = muted,
                fontSize = 13.sp
            )

            if (message.isNotBlank()) {

                Text(
                    text = message,
                    color = muted,
                    fontSize = 14.sp
                )
            }

            Text(
                text = "Данные адреса",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            listOf(
                Triple("Страна", country) {
                        value: String -> country = value
                },

                Triple("Город", city) {
                        value: String -> city = value
                },

                Triple("Улица", street) {
                        value: String -> street = value
                },

                Triple("Номер дома", house) {
                        value: String -> house = value
                }

            ).forEach { (label, value, onChange) ->

                OutlinedTextField(
                    value = value,

                    onValueChange = {

                        requestId++

                        loading = false

                        onChange(it)
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text(label)
                    },

                    singleLine = true,

                    shape = shape,

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = purple,
                        unfocusedBorderColor = muted,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = purple,
                        unfocusedLabelColor = muted
                    )
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Button(
            onClick = {


                onContinue(address)
            },

            enabled = valid,

            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),

            shape = shape,

            colors = ButtonDefaults.buttonColors(
                containerColor = purple
            )
        ) {

            Text(
                text = "Подтвердить адрес",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AddressField(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFF9C4DFF),
            unfocusedBorderColor = Color.Gray,
            focusedLabelColor = Color(0xFF9C4DFF),
            unfocusedLabelColor = Color.LightGray
        )
    )

    Spacer(Modifier.height(8.dp))
}