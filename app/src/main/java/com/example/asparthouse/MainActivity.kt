package com.example.asparthouse

import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.ui.graphics.RectangleShape

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val Purple = Color(0xFF8244B3)
private val Dark = Color(0xFF10091F)
private val CardColor = Color(0xFF281B40)
private val Muted = Color(0xFFBBAACF)

private val Background = Brush.verticalGradient(
    listOf(
        Color(0xFF482795),
        Color(0xFF321A70),
        Dark
    )
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        setContent {
            AspartHouseApp()
        }
    }
}

enum class AccountRole(val title: String) {
    CLIENT("Пользователь"),
    TRAINER("Тренер"),
    VENUE("Площадка")
}

data class Trainer(
    val name: String,
    val specialty: String,
    val experience: String,
    val price: String,
    val description: String
)

data class Venue(
    val name: String,
    val address: String,
    val sports: String,
    val price: String,
    val description: String
)

data class Training(
    val title: String,
    val trainer: String,
    val venue: String,
    val date: String,
    val time: String,
    val status: String
)


@Composable
fun AspartHouseApp() {
    var message by rememberSaveable { mutableStateOf("") }
    var registered by rememberSaveable { mutableStateOf(false) }
    var isRegister by rememberSaveable { mutableStateOf(true) }
    var role by rememberSaveable {
        mutableStateOf(AccountRole.CLIENT.name)
    }

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    var specialty by rememberSaveable { mutableStateOf("") }
    var experience by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }

    var venueName by rememberSaveable { mutableStateOf("") }
    var venueAddress by rememberSaveable { mutableStateOf("") }
    var venueSports by rememberSaveable { mutableStateOf("") }

    var selectedTab by rememberSaveable {
        mutableStateOf("Тренировки")
    }

    var selectedTrainer by remember {
        mutableStateOf<Trainer?>(null)
    }

    var selectedVenue by remember {
        mutableStateOf<Venue?>(null)
    }

    // Адрес пользователя и экран карты
    var address by rememberSaveable { mutableStateOf("") }
    var showLocation by rememberSaveable { mutableStateOf(false) }

    var trainings by remember {
        mutableStateOf(
            listOf(
                Training(
                    "Персональная тренировка",
                    "Александр Иванов",
                    "Aspart Fitness",
                    "20 декабря",
                    "15:00",
                    "Подтверждена"
                ),
                Training(
                    "Функциональная тренировка",
                    "Мария Смирнова",
                    "Sport Arena",
                    "22 декабря",
                    "17:00",
                    "Ожидает подтверждения"
                )
            )
        )
    }

    val trainers = remember {
        listOf(
            Trainer(
                "Александр Иванов",
                "Силовые тренировки",
                "5 лет",
                "1500 ₽",
                "Персональные занятия и работа над техникой упражнений."
            ),
            Trainer(
                "Мария Смирнова",
                "Фитнес и функциональный тренинг",
                "4 года",
                "1200 ₽",
                "Индивидуальные программы тренировок."
            ),
            Trainer(
                "Дмитрий Петров",
                "Бокс",
                "7 лет",
                "1800 ₽",
                "Тренировки для начинающих и продолжающих."
            )
        )
    }

    val venues = remember {
        listOf(
            Venue(
                "Aspart Fitness",
                "Москва, улица Спортивная, 10",
                "Фитнес, тренажёрный зал",
                "1000 ₽ / час",
                "Современный зал с тренажёрами и зоной функционального тренинга."
            ),
            Venue(
                "Sport Arena",
                "Москва, проспект Мира, 25",
                "Единоборства, бокс",
                "800 ₽ / час",
                "Зал для занятий единоборствами и индивидуальных тренировок."
            ),
            Venue(
                "Active Space",
                "Москва, улица Центральная, 8",
                "Фитнес, растяжка",
                "900 ₽ / час",
                "Пространство для персональных и групповых занятий."
            )
        )
    }

    NeonBackground {

        if (showLocation) {

            LocationScreen(
                onContinue = { selectedAddress ->
                    address = selectedAddress
                    showLocation = false
                }
            )

        } else if (!registered) {

            AuthScreen(
                isRegister = isRegister,
                role = role,
                onRoleChange = { role = it },
                name = name,
                onNameChange = { name = it },
                email = email,
                onEmailChange = { email = it },
                password = password,
                onPasswordChange = { password = it },
                specialty = specialty,
                onSpecialtyChange = { specialty = it },
                experience = experience,
                onExperienceChange = { experience = it },
                price = price,
                onPriceChange = { price = it },
                venueName = venueName,
                onVenueNameChange = { venueName = it },
                venueAddress = venueAddress,
                onVenueAddressChange = { venueAddress = it },
                venueSports = venueSports,
                onVenueSportsChange = { venueSports = it },
                message = message,
                onMessageChange = { message = it },

                onSwitch = {
                    isRegister = !isRegister
                    message = ""
                },

                onFinish = {
                    registered = true
                    selectedTab = "Тренировки"
                    message = ""
                }
            )

        } else {

            MainApplication(
                role = role,
                name = name,
                email = email,

                address = address,
                onChangeAddress = {
                    showLocation = true
                },

                selectedTab = selectedTab,
                onTabChange = {
                    selectedTab = it
                    selectedTrainer = null
                    selectedVenue = null
                },

                trainers = trainers,
                venues = venues,
                trainings = trainings,

                onAddTraining = { training ->
                    trainings = trainings + training
                },

                selectedTrainer = selectedTrainer,
                onTrainerClick = {
                    selectedTrainer = it
                },

                selectedVenue = selectedVenue,
                onVenueClick = {
                    selectedVenue = it
                },

                onLogout = {
                    registered = false
                    isRegister = false
                    selectedTrainer = null
                    selectedVenue = null
                    showLocation = false
                }
            )
        }
    }
}

// ---------------- AUTH ----------------


@Composable
fun AuthScreen(
    isRegister: Boolean,
    role: String,
    onRoleChange: (String) -> Unit,
    name: String,
    onNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    specialty: String,
    onSpecialtyChange: (String) -> Unit,
    experience: String,
    onExperienceChange: (String) -> Unit,
    price: String,
    onPriceChange: (String) -> Unit,
    venueName: String,
    onVenueNameChange: (String) -> Unit,
    venueAddress: String,
    onVenueAddressChange: (String) -> Unit,
    venueSports: String,
    onVenueSportsChange: (String) -> Unit,
    message: String,
    onMessageChange: (String) -> Unit,
    onSwitch: () -> Unit,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))

        // ЛОГОТИП ASPART HOUSE
        Image(
            painter = painterResource(id = R.drawable.aspart_logo),
            contentDescription = "Логотип Aspart House",
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(Modifier.height(25.dp))

        Text(
            if (isRegister) "Создать аккаунт" else "Добро пожаловать",
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(22.dp))

        if (isRegister) {
            Text(
                "Выберите тип аккаунта",
                color = Color.White,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(12.dp))

            AccountRole.values().forEach { item ->
                RoleCard(
                    title = item.title,
                    selected = role == item.name,
                    onClick = { onRoleChange(item.name) }
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(12.dp))

            AppInput(name, onNameChange, "Имя / название компании")
        }

        Spacer(Modifier.height(12.dp))

        AppInput(email, onEmailChange, "Электронная почта")

        Spacer(Modifier.height(12.dp))

        AppInput(
            password,
            onPasswordChange,
            "Пароль",
            password = true
        )

        if (isRegister && role == AccountRole.TRAINER.name) {
            Spacer(Modifier.height(18.dp))
            Text(
                "Информация о тренере",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(Modifier.height(12.dp))
            AppInput(specialty, onSpecialtyChange, "Специализация")
            Spacer(Modifier.height(12.dp))
            AppInput(experience, onExperienceChange, "Опыт работы")
            Spacer(Modifier.height(12.dp))
            AppInput(price, onPriceChange, "Стоимость занятия")
        }

        if (isRegister && role == AccountRole.VENUE.name) {
            Spacer(Modifier.height(18.dp))
            Text(
                "Информация о площадке",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(Modifier.height(12.dp))
            AppInput(venueName, onVenueNameChange, "Название площадки")
            Spacer(Modifier.height(12.dp))
            AppInput(venueAddress, onVenueAddressChange, "Адрес площадки")
            Spacer(Modifier.height(12.dp))
            AppInput(venueSports, onVenueSportsChange, "Виды спорта и оборудование")

            Spacer(Modifier.height(10.dp))

            Text(
                "Регистрируясь, представитель подтверждает право управлять площадкой.",
                color = Muted,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(25.dp))

        if (message.isNotEmpty()) {
            Text(
                message,
                color = Color(0xFFFFB4B4),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
        }

        AppButton(
            if (isRegister) "Зарегистрироваться" else "Войти"
        ) {
            val validEmail = email.contains("@") && email.contains(".")
            when {
                !validEmail ->
                    onMessageChange("Введите корректную почту")

                password.length < 6 ->
                    onMessageChange("Пароль должен содержать минимум 6 символов")

                isRegister && name.isBlank() ->
                    onMessageChange("Заполните имя или название компании")

                isRegister &&
                        role == AccountRole.TRAINER.name &&
                        (specialty.isBlank() || experience.isBlank() || price.isBlank()) ->
                    onMessageChange("Заполните информацию о тренере")

                isRegister &&
                        role == AccountRole.VENUE.name &&
                        (venueName.isBlank() || venueAddress.isBlank() || venueSports.isBlank()) ->
                    onMessageChange("Заполните информацию о площадке")

                else -> {
                    onMessageChange("")
                    onFinish()
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            if (isRegister) "Уже есть аккаунт? Войти"
            else "Нет аккаунта? Зарегистрироваться",
            color = Color.White,
            modifier = Modifier.clickable { onSwitch() }
        )

        Spacer(Modifier.height(30.dp))
    }
}


@Composable
fun RoleCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) Purple else CardColor,
                RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = Color.White,
            fontSize = 17.sp,
            modifier = Modifier.weight(1f)
        )

        Text(
            if (selected) "✓" else "○",
            color = Color.White,
            fontSize = 22.sp
        )
    }
}

@Composable
fun AppInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    password: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardColor, RoundedCornerShape(18.dp))
            .padding(horizontal = 18.dp, vertical = 17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(placeholder, color = Muted, fontSize = 15.sp)
            }

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 16.sp
                ),
                visualTransformation = if (password)
                    PasswordVisualTransformation()
                else
                    VisualTransformation.None
            )
        }
    }
}

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(Purple, Color(0xFFB044C9))
                ),
                RoundedCornerShape(25.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ---------------- MAIN APP ----------------

@Composable
fun MainApplication(
    role: String,
    name: String,
    email: String,
    address: String,
    onChangeAddress: () -> Unit,
    selectedTab: String,
    onTabChange: (String) -> Unit,
    trainers: List<Trainer>,
    venues: List<Venue>,
    trainings: List<Training>,
    onAddTraining: (Training) -> Unit,
    selectedTrainer: Trainer?,
    onTrainerClick: (Trainer?) -> Unit,
    selectedVenue: Venue?,
    onVenueClick: (Venue?) -> Unit,
    onLogout: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                text = "Aspart House",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Здравствуйте, $name!",
                color = Muted,
                fontSize = 15.sp
            )

            Spacer(Modifier.height(24.dp))

            when {
                selectedTrainer != null -> {
                    TrainerDetails(
                        trainer = selectedTrainer,
                        onBack = {
                            onTrainerClick(null)
                        }
                    )
                }

                selectedVenue != null -> {
                    VenueDetails(
                        venue = selectedVenue,
                        onBack = {
                            onVenueClick(null)
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val origin =
                                java.net.URLEncoder.encode(
                                    address,
                                    "UTF-8"
                                )

                            val destination =
                                java.net.URLEncoder.encode(
                                    selectedVenue.address,
                                    "UTF-8"
                                )

                            val url =
                                "https://www.google.com/maps/dir/" +
                                        "?api=1&origin=$origin" +
                                        "&destination=$destination"

                            val intent = android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(url)
                            )

                            context.startActivity(intent)
                        },
                        enabled = address.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple
                        )
                    ) {
                        Text("🗺 Построить маршрут")
                    }

                    if (address.isBlank()) {
                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Сначала выберите адрес в профиле",
                            color = Muted,
                            fontSize = 14.sp
                        )
                    }
                }

                selectedTab == "Тренировки" -> {
                    TrainingsScreen(
                        role = role,
                        trainers = trainers,
                        venues = venues,
                        onAddTraining = onAddTraining
                    )
                }

                selectedTab == "Тренеры" -> {
                    TrainersScreen(
                        trainers = trainers,
                        onClick = onTrainerClick
                    )
                }

                selectedTab == "Моё расписание" -> {
                    ScheduleScreen(trainings)
                }

                selectedTab == "Площадки" -> {
                    VenuesScreen(
                        venues = venues,
                        onClick = onVenueClick
                    )
                }

                selectedTab == "Профиль" -> {
                    ProfileScreen(
                        name = name,
                        role = role,
                        email = email,
                        onLogout = onLogout
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "Мой адрес",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = address.ifBlank {
                            "Адрес не выбран"
                        },
                        color = Muted,
                        fontSize = 16.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = onChangeAddress,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple
                        )
                    ) {
                        Text("📍 Выбрать адрес на карте")
                    }
                }
            }

            Spacer(Modifier.height(25.dp))
        }

        NavigationBar(
            containerColor = Color(0xFF1D1230)
        ) {
            val tabs = listOf(
                "Тренировки",
                "Тренеры",
                "Моё расписание",
                "Площадки",
                "Профиль"
            )

            tabs.forEach { tab ->
                NavigationBarItem(
                    selected = selectedTab == tab,
                    onClick = {
                        onTabChange(tab)
                    },
                    icon = {
                        Text(
                            text = when (tab) {
                                "Тренировки" -> "🏋"
                                "Тренеры" -> "👤"
                                "Моё расписание" -> "📅"
                                "Площадки" -> "🏢"
                                else -> "⚙"
                            },
                            fontSize = 17.sp
                        )
                    },
                    label = {
                        Text(
                            text = when (tab) {
                                "Моё расписание" -> "Расписание"
                                else -> tab
                            },
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = Purple,
                        unselectedIconColor = Muted,
                        unselectedTextColor = Muted
                    )
                )
            }
        }
    }
}

// ---------------- TRAININGS ----------------

@Composable
fun TrainingTimeField(
    time: String,
    onTimeChange: (String) -> Unit
) {
    OutlinedTextField(
        value = time,
        onValueChange = { input ->
            // Разрешаем только цифры и двоеточие
            val filtered = input.filter { it.isDigit() || it == ':' }

            // Проверяем формат ЧЧ:ММ
            if (filtered.length <= 5) {
                val parts = filtered.split(":")

                val valid = when {
                    filtered.isEmpty() -> true
                    parts.size == 1 -> parts[0].length <= 2 &&
                            (parts[0].toIntOrNull() ?: 0) <= 24
                    parts.size == 2 -> {
                        val hours = parts[0].toIntOrNull()
                        val minutes = parts[1].toIntOrNull()

                        parts[0].length in 1..2 &&
                                parts[1].length <= 2 &&
                                hours != null && minutes != null &&
                                hours <= 24 &&
                                minutes <= 59 &&
                                (hours < 24 || minutes == 0)
                    }
                    else -> false
                }

                if (valid) onTimeChange(filtered)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Время тренировки") },
        placeholder = { Text("Например, 18:30") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = NeonPurple,
            unfocusedBorderColor = Muted,
            focusedLabelColor = NeonPurple,
            unfocusedLabelColor = Muted
        )
    )
}

@Composable
fun TrainingsScreen(
    role: String,
    trainers: List<Trainer>,
    venues: List<Venue>,
    onAddTraining: (Training) -> Unit
) {
    var selectedTrainer by remember {
        mutableStateOf<Trainer?>(null)
    }

    var selectedVenue by remember {
        mutableStateOf<Venue?>(null)
    }

    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Text(
        text = "Тренировки",
        color = Color.White,
        fontSize = 25.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(12.dp))

    Text(
        text = "Создайте тренировку и выберите участников.",
        color = Muted,
        fontSize = 15.sp,
        lineHeight = 22.sp
    )

    Spacer(Modifier.height(28.dp))

    if (role == AccountRole.CLIENT.name) {

        Text(
            text = "Выберите тренера",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(16.dp))

        trainers.forEachIndexed { index, trainer ->

            val photo = when (index) {
                0 -> R.drawable.trainer_1
                1 -> R.drawable.trainer_2
                2 -> R.drawable.trainer_3
                else -> R.drawable.trainer_1
            }

            SelectableCard(
                title = trainer.name,
                subtitle = trainer.specialty,
                price = trainer.price,
                imageRes = photo,
                selected = selectedTrainer == trainer,
                onClick = {
                    selectedTrainer = trainer
                }
            )

            Spacer(Modifier.height(20.dp))
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Выберите площадку",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(16.dp))

        venues.forEachIndexed { index, venue ->

            val photo = when (index) {
                0 -> R.drawable.venue_1
                1 -> R.drawable.venue_2
                2 -> R.drawable.venue_3
                else -> R.drawable.venue_1
            }

            SelectableCard(
                title = venue.name,
                subtitle = venue.address,
                price = venue.price,
                imageRes = photo,
                selected = selectedVenue == venue,
                onClick = {
                    selectedVenue = venue
                }
            )

            Spacer(Modifier.height(20.dp))
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Дата и время",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(16.dp))

        CalendarDateField(
            selectedDate = date,
            onDateSelected = {
                date = it
            }
        )

        Spacer(Modifier.height(16.dp))

        TrainingTimeField(
            time = time,
            onTimeChange = {
                time = it
            }
        )

        Spacer(Modifier.height(24.dp))

        if (message.isNotEmpty()) {

            Text(
                text = message,
                color = Color.White,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(16.dp))
        }

        AppButton("Создать заявку на тренировку") {

            val trainer = selectedTrainer
            val venue = selectedVenue

            if (
                trainer == null ||
                venue == null ||
                date.isBlank() ||
                time.isBlank()
            ) {

                message =
                    "Выберите тренера, площадку, дату и время"

            } else {

                onAddTraining(
                    Training(
                        "Персональная тренировка",
                        trainer.name,
                        venue.name,
                        date,
                        time,
                        "Ожидает подтверждения"
                    )
                )

                selectedTrainer = null
                selectedVenue = null
                date = ""
                time = ""

                message = "Заявка добавлена в расписание!"
            }
        }

        Spacer(Modifier.height(24.dp))

    } else {

        InfoCard(
            "Создание тренировки",
            "В этом разделе вы можете просматривать заявки " +
                    "и информацию о тренировках. Управление " +
                    "расписанием доступно в соответствующих разделах."
        )
    }
}


// ---------------- TRAINERS ----------------


@Composable
fun TrainersScreen(
    trainers: List<Trainer>,
    onClick: (Trainer?) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Наши тренеры",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Выберите специалиста для просмотра анкеты.",
            color = Muted,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        trainers.forEachIndexed { index, trainer ->

            NeonCard(
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                val photo = when (index) {
                    0 -> R.drawable.trainer_1
                    1 -> R.drawable.trainer_2
                    2 -> R.drawable.trainer_3
                    else -> R.drawable.trainer_1
                }

                Image(
                    painter = painterResource(id = photo),
                    contentDescription = "Фото тренера ${trainer.name}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = trainer.name,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = trainer.specialty,
                    color = NeonPurple,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Опыт: ${trainer.experience}",
                    color = Muted,
                    fontSize = 14.sp
                )

                PriceTag(price = trainer.price)

                Spacer(modifier = Modifier.height(12.dp))

                AppButton(
                    text = "Посмотреть анкету",
                    onClick = { onClick(trainer) }
                )
            }
        }
    }
}


@Composable
fun TrainerDetails(
    trainer: Trainer,
    onBack: () -> Unit
) {
    Text(
        "← Назад",
        color = Color.Cyan,
        modifier = Modifier.clickable { onBack() }
    )

    Spacer(Modifier.height(20.dp))

    Text(
        trainer.name,
        color = Color.White,
        fontSize = 25.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(15.dp))

    InfoCard("Специализация", trainer.specialty)
    InfoCard("Опыт работы", trainer.experience)
    InfoCard("Стоимость занятия", trainer.price)
    InfoCard("О тренере", trainer.description)
}

// ---------------- VENUES ----------------


@Composable
fun VenuesScreen(
    venues: List<Venue>,
    onClick: (Venue?) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Спортивные площадки",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Выберите место для занятий и тренировок.",
            color = Muted,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        venues.forEachIndexed { index, venue ->

            NeonCard(
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                val photo = when (index) {
                    0 -> R.drawable.venue_1
                    1 -> R.drawable.venue_2
                    2 -> R.drawable.venue_3
                    else -> R.drawable.venue_1
                }

                Image(
                    painter = painterResource(id = photo),
                    contentDescription = "Фото площадки ${venue.name}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = venue.name,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = venue.sports,
                    color = NeonPurple,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                PriceTag(price = venue.price)

                Spacer(modifier = Modifier.height(12.dp))

                AppButton(
                    text = "Посмотреть площадку",
                    onClick = { onClick(venue) }
                )
            }
        }
    }
}


@Composable
fun VenueDetails(
    venue: Venue,
    onBack: () -> Unit
) {
    Text(
        "← Назад",
        color = Color.Cyan,
        modifier = Modifier.clickable { onBack() }
    )

    Spacer(Modifier.height(20.dp))

    Text(
        venue.name,
        color = Color.White,
        fontSize = 25.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(15.dp))

    InfoCard("Адрес", venue.address)
    InfoCard("Виды спорта", venue.sports)
    InfoCard("Стоимость аренды", venue.price)
    InfoCard("Описание", venue.description)
}

// ---------------- SCHEDULE ----------------


@Composable
fun ScheduleScreen(trainings: List<Training>) {
    var selectedTraining by remember { mutableStateOf<Training?>(null) }

    if (selectedTraining != null) {
        TrainingDetailsScreen(
            training = selectedTraining!!,
            onBack = { selectedTraining = null }
        )
    } else {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Моё расписание",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Ваши тренировки и заявки.",
                color = Muted
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (trainings.isEmpty()) {
                InfoCard(
                    title = "Пока нет тренировок",
                    description = "Создайте заявку в разделе «Тренировки»."
                )
            } else {
                trainings.forEach { training ->

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(CardColor)
                            .border(
                                width = 1.dp,
                                color = NeonPurple.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                selectedTraining = training
                            }
                            .padding(16.dp)
                    ) {
                        Text(
                            text = training.title,
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Тренер — фиолетово-розовый градиент
                        GradientInfoBlock(
                            title = "ТРЕНЕР",
                            value = training.trainer,
                            colors = listOf(
                                NeonPurple,
                                NeonPink
                            )
                        )

                        Spacer(modifier = Modifier.height(9.dp))

                        // Площадка — сине-голубой градиент
                        GradientInfoBlock(
                            title = "ПЛОЩАДКА",
                            value = training.venue,
                            colors = listOf(
                                Color(0xFF2457A6),
                                NeonBlue
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GradientInfoBlock(
                                title = "ДАТА",
                                value = training.date,
                                colors = listOf(
                                    Color(0xFF493078),
                                    Color(0xFF7651B5)
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            GradientInfoBlock(
                                title = "ВРЕМЯ",
                                value = training.time,
                                colors = listOf(
                                    Color(0xFF174B70),
                                    Color(0xFF287FA5)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = training.status,
                            color = if (training.status == "Подтверждена") {
                                Color(0xFF79E6A1)
                            } else {
                                Color(0xFFFFC46B)
                            },
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Нажмите, чтобы открыть подробности →",
                            color = NeonBlue,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GradientInfoBlock(
    title: String,
    value: String,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(
                Brush.horizontalGradient(colors)
            )
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = title,
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun TrainingDetailsScreen(
    training: Training,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        // Кнопка назад
        Text(
            text = "← Назад к расписанию",
            color = NeonBlue,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clickable { onBack() }
                .padding(vertical = 10.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Подробности тренировки",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Большая карточка тренировки
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            NeonPurple,
                            NeonPink,
                            NeonBlue
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "ТРЕНИРОВКА",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = training.title,
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Информация",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        GradientInfoBlock(
            title = "ТРЕНЕР",
            value = training.trainer,
            colors = listOf(NeonPurple, NeonPink)
        )

        Spacer(modifier = Modifier.height(10.dp))

        GradientInfoBlock(
            title = "ПЛОЩАДКА",
            value = training.venue,
            colors = listOf(Color(0xFF2457A6), NeonBlue)
        )

        Spacer(modifier = Modifier.height(10.dp))

        GradientInfoBlock(
            title = "ДАТА",
            value = training.date,
            colors = listOf(
                Color(0xFF493078),
                Color(0xFF7651B5)
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        GradientInfoBlock(
            title = "ВРЕМЯ",
            value = training.time,
            colors = listOf(
                Color(0xFF174B70),
                Color(0xFF287FA5)
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Статус заявки",
            color = Muted,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = training.status,
            color = if (training.status == "Подтверждена") {
                Color(0xFF79E6A1)
            } else {
                Color(0xFFFFC46B)
            },
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        AppButton(
            text = "Вернуться к расписанию",
            onClick = onBack
        )
    }
}


// ---------------- PROFILE ----------------


// ---------------- SHARED UI ----------------


@Composable
fun SelectableCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    price: String = "",
    imageRes: Int = R.drawable.trainer_1
) {
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(shape)
            .background(
                if (selected) Color(0xFF39205C)
                else CardColor
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) NeonPink
                else NeonPurple.copy(alpha = 0.4f),
                shape = shape
            )
            .clickable { onClick() }
            .padding(12.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(13.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = subtitle,
                color = Muted,
                fontSize = 11.sp,
                maxLines = 2
            )

            if (price.isNotBlank()) {

                Spacer(Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    NeonPurple,
                                    NeonPink,
                                    NeonBlue
                                )
                            )
                        )
                        .padding(
                            horizontal = 11.dp,
                            vertical = 6.dp
                        )
                ) {
                    Text(
                        text = price,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        if (selected) {
            Text(
                text = "✓",
                color = NeonBlue,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


@Composable
fun PriceTag(
    price: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .clip(shape)
            .background(Color(0xFF302047))
            .border(1.dp, NeonPurple, shape)
            .padding(16.dp)
    ) {
        Text(
            text = "СТОИМОСТЬ УСЛУГИ",
            color = Color(0xFFCCC1DF),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = price,
            color = NeonBlue,
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    description: String
) {
    NeonCard {
        Text(
            text = title,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = description,
            color = Muted,
            fontSize = 14.sp
        )
    }
}

@Composable
fun CalendarDateField(
    selectedDate: String,
    onDateSelected: (String) -> Unit
) {
    var showCalendar by remember {
        mutableStateOf(false)
    }
    val datePickerState = rememberDatePickerState()

    OutlinedTextField(
        value = selectedDate,
        onValueChange = {},
        readOnly = true,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text("Дата тренировки")
        },
        placeholder = {
            Text("Выберите дату")
        },
        trailingIcon = {
            IconButton(
                onClick = {
                    showCalendar = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Открыть календарь",
                    tint = NeonPurple
                )
            }
        },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = NeonPurple,
            unfocusedBorderColor = Muted,
            focusedLabelColor = NeonPurple,
            unfocusedLabelColor = Muted
        )
    )

    if (showCalendar) {
        DatePickerDialog(
            onDismissRequest = {
                showCalendar = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat(
                                "dd.MM.yyyy",
                                Locale.getDefault()
                            ).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }

                            onDateSelected(
                                formatter.format(Date(millis))
                            )
                        }

                        showCalendar = false
                    }
                ) {
                    Text("Выбрать", color = NeonPurple)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCalendar = false
                    }
                ) {
                    Text("Отмена", color = Muted)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }
}
