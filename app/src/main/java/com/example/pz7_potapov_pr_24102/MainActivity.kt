
package com.example.pz7_potapov_pr_24102

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

// Главный класс приложения
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                PZ7ScheduleApp()
            }
        }
    }
}

// Названия экранов
enum class PZ7Screen {
    SPLASH,
    ONBOARDING,
    REGISTRATION,
    LOGIN,
    LANDING,
    SCHEDULE,
    SUCCESS
}

// Главная функция приложения
@Composable
fun PZ7ScheduleApp() {

    val context = LocalContext.current

    val preferences = remember {
        context.getSharedPreferences("app_settings", 0)
    }

    var screen by remember {
        mutableStateOf(
            PZ7Screen.valueOf(
                preferences.getString(
                    "last_screen",
                    if (preferences.getBoolean("onboarding_done", false))
                        "LOGIN" else "SPLASH"
                ) ?: "SPLASH"
            )
        )
    }

    // Переход между экранами
    fun navigate(newScreen: PZ7Screen) {

        screen = newScreen

        if (newScreen != PZ7Screen.SPLASH &&
            newScreen != PZ7Screen.ONBOARDING) {

            preferences.edit()
                .putString("last_screen", newScreen.name)
                .apply()
        }
    }

    when (screen) {

        PZ7Screen.SPLASH -> PZ7SplashScreen {

            if (preferences.getBoolean("onboarding_done", false)) {
                navigate(PZ7Screen.LOGIN)
            } else {
                navigate(PZ7Screen.ONBOARDING)
            }
        }

        PZ7Screen.ONBOARDING -> PZ7OnboardingScreen {

            preferences.edit()
                .putBoolean("onboarding_done", true)
                .apply()

            navigate(PZ7Screen.REGISTRATION)
        }

        PZ7Screen.REGISTRATION -> PZ7RegistrationScreen(
            onRegister = {
                navigate(PZ7Screen.LOGIN)
            },
            onLogin = {
                navigate(PZ7Screen.LOGIN)
            }
        )

        PZ7Screen.LOGIN -> PZ7LoginScreen(
            onLogin = {
                navigate(PZ7Screen.LANDING)
            },
            onRegister = {
                navigate(PZ7Screen.REGISTRATION)
            }
        )

        PZ7Screen.LANDING -> PZ7LandingScreen(
            onSchedule = {
                navigate(PZ7Screen.SCHEDULE)
            }
        )

        PZ7Screen.SCHEDULE -> PZ7ScheduleGameScreen(
            onPublish = {
                navigate(PZ7Screen.SUCCESS)
            }
        )

        PZ7Screen.SUCCESS -> PZ7SuccessScreen {
            navigate(PZ7Screen.LANDING)
        }
    }
}

// Экран заставки
@Composable
fun PZ7SplashScreen(onContinue: () -> Unit) {

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1500)
        onContinue()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF173D32)),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text("⚽", fontSize = 80.sp)

            Text(
                "SCHEDULE GAME",
                color = Color.White,
                fontSize = 28.sp
            )
        }
    }
}

// Три приветственных экрана
@Composable
fun PZ7OnboardingScreen(onFinish: () -> Unit) {

    var page by remember {
        mutableIntStateOf(0)
    }

    val titles = listOf(
        "Добро пожаловать!",
        "Находи игроков",
        "Создавай игры"
    )

    val descriptions = listOf(
        "Организуй спортивные мероприятия.",
        "Приглашай друзей и новых участников.",
        "Выбирай дату и время своей игры."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF173D32))
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text("⚽", fontSize = 80.sp)

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            titles[page],
            color = Color.White,
            fontSize = 27.sp
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            descriptions[page],
            color = Color.White,
            fontSize = 17.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                if (page < 2) {
                    page++
                } else {
                    onFinish()
                }
            }
        ) {
            Text(
                if (page == 2) "Начать"
                else "Далее"
            )
        }

        TextButton(onClick = onFinish) {
            Text(
                "Пропустить",
                color = Color.White
            )
        }
    }
}

// Экран регистрации
@Composable
fun PZ7RegistrationScreen(
    onRegister: () -> Unit,
    onLogin: () -> Unit
) {

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var showPassword by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf("")
    }

    val emailPattern = Regex("^[a-z0-9]+@[a-z0-9]+\\.ru$")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF173D32))
            .verticalScroll(rememberScrollState())
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(50.dp))

        Text(
            "Create Account",
            color = Color.White,
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.height(35.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
            },
            label = {
                Text("Email")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
            },
            label = {
                Text("Password")
            },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation =
                if (showPassword)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
            trailingIcon = {

                TextButton(
                    onClick = {
                        showPassword = !showPassword
                    }
                ) {
                    Text(
                        if (showPassword) "Скрыть"
                        else "Показать"
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            error,
            color = Color.Red
        )

        Button(
            onClick = {

                if (!emailPattern.matches(email)) {
                    error = "Некорректный email"

                } else if (password.isEmpty()) {
                    error = "Введите пароль"

                } else {
                    error = ""
                    onRegister()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Account")
        }

        TextButton(onClick = onLogin) {
            Text(
                "Уже есть аккаунт? Войти",
                color = Color.White
            )
        }
    }
}

// Экран авторизации
@Composable
fun PZ7LoginScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit
) {

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var error by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF173D32))
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "Login",
            color = Color.White,
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
            },
            label = {
                Text("Email")
            }
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
            },
            label = {
                Text("Password")
            },
            visualTransformation = PasswordVisualTransformation()
        )

        Text(
            error,
            color = Color.Red
        )

        Button(
            onClick = {

                if (email.isNotEmpty() && password.isNotEmpty()) {
                    onLogin()
                } else {
                    error = "Заполните все поля"
                }
            }
        ) {
            Text("Войти")
        }

        TextButton(onClick = onRegister) {
            Text(
                "Регистрация",
                color = Color.White
            )
        }
    }
}

// Главный экран и боковое меню
@Composable
fun PZ7LandingScreen(onSchedule: () -> Unit) {

    var menuOpen by remember {
        mutableStateOf(false)
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF173D32))
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(20.dp)
        ) {

            TextButton(
                onClick = {
                    menuOpen = !menuOpen
                }
            ) {
                Text(
                    "☰ Меню",
                    color = Color.White,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.height(100.dp))

            Text(
                "Добро пожаловать!",
                color = Color.White,
                fontSize = 26.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onSchedule,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Создать игру")
            }
        }

        AnimatedVisibility(
            visible = menuOpen
        ) {

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(190.dp)
                    .background(Color(0xFF245747))
                    .padding(15.dp)
            ) {

                TextButton(
                    onClick = {
                        menuOpen = false
                    }
                ) {
                    Text(
                        "✕ Закрыть",
                        color = Color.White
                    )
                }

                Text(
                    "Главная",
                    color = Color.White
                )

                TextButton(onClick = onSchedule) {
                    Text(
                        "Schedule Game",
                        color = Color.White
                    )
                }
            }
        }
    }
}

// Экран создания игры
@Composable
fun PZ7ScheduleGameScreen(onPublish: () -> Unit) {

    val context = LocalContext.current

    var date by remember {
        mutableStateOf("")
    }

    var time by remember {
        mutableStateOf("")
    }

    var error by remember {
        mutableStateOf("")
    }

    val calendar = Calendar.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF173D32))
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "Schedule Game",
            color = Color.White,
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {

                DatePickerDialog(
                    context,
                    { _, year, month, day ->

                        date = "$day.${month + 1}.$year"
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            }
        ) {
            Text(
                if (date.isEmpty())
                    "Выбрать дату"
                else
                    date
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {

                TimePickerDialog(
                    context,
                    { _, hour, minute ->

                        time = String.format(
                            "%02d:%02d",
                            hour,
                            minute
                        )
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            }
        ) {
            Text(
                if (time.isEmpty())
                    "Выбрать время"
                else
                    time
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            error,
            color = Color.Red
        )

        Button(
            onClick = {

                if (date.isNotEmpty() && time.isNotEmpty()) {
                    error = ""
                    onPublish()
                } else {
                    error = "Выберите дату и время"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Publish")
        }
    }
}

// Экран успешного создания игры
@Composable
fun PZ7SuccessScreen(onContinue: () -> Unit) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF173D32))
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "✓",
            color = Color.Green,
            fontSize = 90.sp
        )

        Text(
            "Success!",
            color = Color.White,
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(onClick = onContinue) {
            Text("На главную")
        }
    }
}
