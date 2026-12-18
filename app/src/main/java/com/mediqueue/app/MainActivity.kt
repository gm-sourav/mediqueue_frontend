package com.mediqueue.app

import android.content.Context

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mediqueue.app.data.ApiClient
import com.mediqueue.app.data.CreateDoctorRequest
import com.mediqueue.app.data.UpdateDoctorRequest
import com.mediqueue.app.ui.components.AdminTab
import com.mediqueue.app.ui.components.DoctorTab
import com.mediqueue.app.ui.components.FullScreenError
import com.mediqueue.app.ui.components.FullScreenMessage
import com.mediqueue.app.ui.components.LoadOrError
import com.mediqueue.app.ui.components.PatientTab
import com.mediqueue.app.ui.screens.admin.AddDoctorScreen
import com.mediqueue.app.ui.screens.admin.AdminDashboardScreen
import com.mediqueue.app.ui.screens.admin.AdminDepartment
import com.mediqueue.app.ui.screens.admin.AdminDepartmentDetailScreen
import com.mediqueue.app.ui.screens.admin.AdminDepartmentsScreen
import com.mediqueue.app.ui.screens.admin.AdminDoctor
import com.mediqueue.app.ui.screens.admin.AdminDoctorsScreen
import com.mediqueue.app.ui.screens.admin.AdminViewModel
import com.mediqueue.app.ui.screens.auth.ForgotPasswordScreen
import com.mediqueue.app.ui.screens.auth.HelpSupportScreen
import com.mediqueue.app.ui.screens.auth.LanguageScreen
import com.mediqueue.app.ui.screens.auth.PersonalDetailsScreen
import com.mediqueue.app.ui.screens.auth.ProfileViewModel
import com.mediqueue.app.ui.screens.auth.LoginScreen
import com.mediqueue.app.ui.screens.auth.LoginSuccessDialog
import com.mediqueue.app.ui.screens.auth.ProfileScreen
import com.mediqueue.app.ui.screens.auth.ProfileWithBottomBar
import com.mediqueue.app.ui.screens.auth.RegisterScreen
import com.mediqueue.app.ui.screens.auth.SplashScreen
import com.mediqueue.app.ui.screens.auth.ThemeScreen
import com.mediqueue.app.ui.screens.auth.WelcomeScreen
import com.mediqueue.app.ui.screens.doctor.CreateSlotsScreen
import com.mediqueue.app.ui.screens.doctor.DoctorAppointment
import com.mediqueue.app.ui.screens.doctor.DoctorAction
import com.mediqueue.app.ui.screens.doctor.DoctorDashboardScreen
import com.mediqueue.app.ui.screens.doctor.DoctorHistoryScreen
import com.mediqueue.app.ui.screens.doctor.DoctorViewModel
import com.mediqueue.app.ui.screens.doctor.QueueControlScreen
import com.mediqueue.app.ui.screens.doctor.DoctorRequestsScreen
import com.mediqueue.app.ui.screens.doctor.toRequestItems
import com.mediqueue.app.ui.screens.doctor.WritePrescriptionScreen
import com.mediqueue.app.ui.screens.doctor.queueInfoOf
import com.mediqueue.app.ui.screens.doctor.toDoctorAppointments
import com.mediqueue.app.ui.screens.patient.DepartmentsScreen
import com.mediqueue.app.ui.screens.patient.DoctorDetailScreen
import com.mediqueue.app.ui.screens.patient.DoctorsListScreen
import com.mediqueue.app.ui.screens.patient.LiveQueueScreen
import com.mediqueue.app.ui.screens.patient.MyAppointmentsScreen
import com.mediqueue.app.ui.screens.patient.PatientHomeScreen
import com.mediqueue.app.ui.screens.patient.PatientViewModel
import com.mediqueue.app.ui.screens.patient.PickSlotScreen
import com.mediqueue.app.ui.screens.patient.PrescriptionDetailScreen
import com.mediqueue.app.ui.screens.patient.PrescriptionsScreen
import com.mediqueue.app.ui.screens.patient.nextAppointmentOf
import com.mediqueue.app.ui.screens.patient.slotLabel
import com.mediqueue.app.ui.screens.patient.toDetail
import com.mediqueue.app.ui.screens.patient.toItem
import com.mediqueue.app.ui.screens.patient.toItems
import com.mediqueue.app.ui.screens.patient.toLiveQueueInfo
import com.mediqueue.app.ui.screens.patient.toNext
import com.mediqueue.app.ui.screens.patient.toQueueInfo
import com.mediqueue.app.ui.screens.patient.toPrescriptionItems
import com.mediqueue.app.ui.screens.patient.toSlotItems
import com.mediqueue.app.ui.screens.patient.toUi
import com.mediqueue.app.ui.theme.MediColors
import java.text.NumberFormat
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

private fun routeFor(tab: PatientTab): String = when (tab) {
    PatientTab.Home -> "patient_home"
    PatientTab.Doctors -> "doctors"
    PatientTab.Bookings -> "my_appointments"
    PatientTab.Profile -> "profile"
}

private fun homeFor(role: String?): String = when (role) {
    "DOCTOR" -> "doctor_dashboard"
    "ADMIN" -> "admin_home"
    else -> "patient_home"
}

private fun adminRouteFor(tab: AdminTab): String = when (tab) {
    AdminTab.Home -> "admin_home"
    AdminTab.Doctors -> "admin_doctors"
    AdminTab.Departments -> "admin_departments"
    AdminTab.Profile -> "profile"
}

private fun doctorRouteFor(tab: DoctorTab): String = when (tab) {
    DoctorTab.Today -> "doctor_dashboard"
    DoctorTab.Slots -> "create_slots"
    DoctorTab.Queue -> "queue_control"
    DoctorTab.Profile -> "profile"
}

private val TAB_SCREENS = setOf(
    "patient_home", "doctors", "my_appointments", "profile",
    "doctor_dashboard", "create_slots", "queue_control",
    "admin_home", "admin_doctors", "admin_departments"
)
private val AUTH_SCREENS = setOf("splash", "welcome", "login", "register", "forgot_password")

private fun navTransition(from: String, to: String): ContentTransform {

    if (from in AUTH_SCREENS || to in AUTH_SCREENS) {
        return (EnterTransition.None togetherWith ExitTransition.None).apply { targetContentZIndex = 1f }
    }
    val fromTab = from in TAB_SCREENS
    val toTab = to in TAB_SCREENS
    return when {
        fromTab && !toTab ->
            (slideInHorizontally(tween(280)) { it / 5 } + fadeIn(tween(280)))
                .togetherWith(ExitTransition.None)
                .apply { targetContentZIndex = 1f }
        !fromTab && toTab ->
            fadeIn(tween(220))
                .togetherWith(slideOutHorizontally(tween(260)) { it / 5 } + fadeOut(tween(260)))
                .apply { targetContentZIndex = -1f }
        else ->
            fadeIn(tween(220)).togetherWith(ExitTransition.None)
                .apply { targetContentZIndex = 1f }
    }
}

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    private fun applyBars(dark: Boolean) {
        val style = if (dark) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    private fun requestHighRefreshRate() {
        try {
            val d = display ?: return
            val cur = d.mode
            val best = d.supportedModes
                .filter { it.physicalWidth == cur.physicalWidth && it.physicalHeight == cur.physicalHeight }
                .maxByOrNull { it.refreshRate } ?: return
            if (best.refreshRate > cur.refreshRate) {
                window.attributes = window.attributes.apply { preferredDisplayModeId = best.modeId }
            }
        } catch (_: Exception) {

        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ThemeHelper.load(this)
        requestHighRefreshRate()
        val systemDark = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        MediColors.isDark = when (ThemeHelper.mode) {
            "dark" -> true
            "light" -> false
            else -> systemDark
        }
        applyBars(MediColors.isDark)

        setContent {
            val dark = when (ThemeHelper.mode) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }
            androidx.compose.runtime.SideEffect {
                if (MediColors.isDark != dark) MediColors.isDark = dark
                applyBars(dark)
            }
            MaterialTheme(
                colorScheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
                    primary = MediColors.Teal,
                    onPrimary = MediColors.OnTeal,
                    secondary = MediColors.Teal,
                    background = MediColors.Bg,
                    surface = MediColors.Card,
                    surfaceVariant = MediColors.Field,
                    surfaceContainer = MediColors.Card,
                    surfaceContainerHigh = MediColors.Card,
                    outline = MediColors.Border,
                    onBackground = MediColors.Text,
                    onSurface = MediColors.Text,
                    onSurfaceVariant = MediColors.Muted
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MediColors.Bg
                ) {
                    val vm: PatientViewModel = viewModel()
                    val dvm: DoctorViewModel = viewModel()
                    val avm: AdminViewModel = viewModel()
                    val pvm: ProfileViewModel = viewModel()

                    var screen by rememberSaveable { mutableStateOf("splash") }
                    var reload by remember { mutableIntStateOf(0) }

                    var welcomeBackRole by remember { mutableStateOf<String?>(null) }
                    fun finishLogin() {
                        val role = welcomeBackRole ?: return
                        welcomeBackRole = null
                        vm.reset()
                        dvm.reset()
                        avm.reset()
                        pvm.reset()
                        screen = homeFor(role)
                    }
                    LaunchedEffect(welcomeBackRole) {
                        if (welcomeBackRole != null) {
                            kotlinx.coroutines.delay(3000)
                            finishLogin()
                        }
                    }

                    var selectedDocAppt by remember { mutableStateOf<DoctorAppointment?>(null) }
                    var rxBackTo by remember { mutableStateOf("doctor_dashboard") }
                    var historyEpoch by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }

                    var deptAdded by remember { mutableIntStateOf(0) }
                    var selectedPrescriptionId by rememberSaveable { mutableLongStateOf(0L) }
                    var detailBackTo by rememberSaveable { mutableStateOf("prescriptions") }

                    var selectedDepartment by rememberSaveable { mutableStateOf("") }
                    var selectedDepartmentId by rememberSaveable { mutableLongStateOf(0L) }
                    var editingDoctorId by rememberSaveable { mutableLongStateOf(-1L) }
                    var editingDepartmentId by rememberSaveable { mutableLongStateOf(-1L) }

                    val onPatientTab: (PatientTab) -> Unit = { tab ->
                        if (tab == PatientTab.Doctors && screen != "doctors") {
                            selectedDepartmentId = 0L
                            selectedDepartment = ""
                            vm.clearDoctors()
                        }
                        screen = routeFor(tab)
                    }
                    var selectedDoctorName by rememberSaveable { mutableStateOf("") }
                    var selectedDoctorId by rememberSaveable { mutableLongStateOf(0L) }

                    val locale = LocalConfiguration.current.locales[0]
                    val today = LocalDate.now()
                    val todayWord = stringResource(R.string.today)
                    val tomorrowWord = stringResource(R.string.tomorrow)
                    val noReason = stringResource(R.string.no_reason)

                    fun toast(resId: Int?) {
                        Toast.makeText(
                            this@MainActivity,
                            getString(resId ?: R.string.error_generic),
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    LaunchedEffect(screen, reload) {
                        when (screen) {
                            "departments" -> vm.loadDepartments()
                            "doctors" -> {
                                vm.loadDoctors(selectedDepartmentId)
                                vm.loadRatings()
                                if (vm.departments == null) vm.loadDepartments()
                            }
                            "doctor_detail" -> {
                                if (vm.deptDoctors == null) vm.loadDoctors(selectedDepartmentId)
                                vm.loadRatings()
                                vm.loadDoctorReviews(selectedDoctorId)
                            }
                            "pick_slot" -> vm.loadWeek(selectedDoctorId)
                            "patient_home" -> {
                                pvm.load()
                                vm.loadHome()
                                vm.loadDepartments()
                            }
                            "live_queue" -> vm.loadHome()
                            "personal_details" -> pvm.load()
                            "my_appointments" -> {
                                vm.loadHome()
                                vm.loadMyReviews()
                                vm.loadPrescriptions()
                            }
                            "prescriptions", "prescription_detail" -> {
                                vm.loadAppointments()
                                vm.loadPrescriptions()
                            }
                            "doctor_dashboard" -> {
                                pvm.load()
                                dvm.loadAppointments(LocalDate.now(), clear = true)
                                dvm.loadRequests(clear = false)
                            }
                            "doctor_requests" -> dvm.loadRequests(clear = false)
                            "doctor_history" -> dvm.loadAppointments(LocalDate.ofEpochDay(historyEpoch), clear = true)
                            "queue_control" -> dvm.loadQueue()
                            "admin_home" -> {
                                pvm.load()
                                avm.load()
                            }
                            "admin_doctors", "admin_departments", "department_detail", "add_doctor", "edit_doctor" -> avm.load()
                        }
                    }

                    val notifLauncher = rememberLauncherForActivityResult(
                        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
                    ) { }
                    var askedNotif by rememberSaveable { mutableStateOf(false) }
                    LaunchedEffect(screen) {
                        if (screen == "patient_home" && !askedNotif) {
                            askedNotif = true
                            if (androidx.core.content.ContextCompat.checkSelfPermission(
                                    this@MainActivity, android.Manifest.permission.POST_NOTIFICATIONS
                                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                            ) {
                                notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    }
                    LaunchedEffect(vm.appointments) {
                        vm.appointments?.let {
                            com.mediqueue.app.notifications.ReminderScheduler.sync(applicationContext, it)
                        }
                    }

                    LaunchedEffect(vm.unauthorized, dvm.unauthorized, avm.unauthorized, pvm.unauthorized) {
                        if (vm.unauthorized || dvm.unauthorized || avm.unauthorized || pvm.unauthorized) {
                            ApiClient.session.clear()
                            vm.reset()
                            dvm.reset()
                            avm.reset()
                            pvm.reset()
                            screen = "login"
                        }
                    }

                    BackHandler(
                        enabled = screen !in listOf("splash", "welcome", "patient_home", "doctor_dashboard", "admin_home")
                    ) {
                        screen = when (screen) {
                            "language", "theme", "personal_details", "help_support" -> "profile"
                            "profile" -> homeFor(ApiClient.session.role)
                            "departments", "my_appointments" -> "patient_home"
                            "doctors" -> "patient_home"
                            "doctor_detail" -> "doctors"
                            "pick_slot" -> "doctor_detail"
                            "live_queue" -> "my_appointments"
                            "prescriptions" -> "patient_home"
                            "prescription_detail" -> detailBackTo
                            "create_slots", "queue_control", "doctor_requests", "doctor_history" -> "doctor_dashboard"
                            "write_prescription" -> rxBackTo
                            "add_doctor", "edit_doctor" -> "admin_doctors"
                            "admin_doctors", "admin_departments" -> "admin_home"
                            "department_detail" -> "admin_departments"
                            "register" -> "login"
                            "login" -> "welcome"
                            else -> "login"
                        }
                    }

                    AnimatedContent(
                        targetState = screen,
                        modifier = Modifier.fillMaxSize(),
                        transitionSpec = { navTransition(initialState, targetState) },
                        label = "nav"
                    ) { targetScreen ->
                    when (targetScreen) {
                        "splash" -> SplashScreen(
                            onFinished = {
                                screen = if (ApiClient.session.isLoggedIn) homeFor(ApiClient.session.role) else "welcome"
                            }
                        )

                        "welcome" -> WelcomeScreen(
                            onSignIn = { screen = "login" },
                            onCreateAccount = { screen = "register" }
                        )

                        "login" -> {
                            LoginScreen(
                                onLoginSuccess = { auth -> welcomeBackRole = auth.role },
                                onCreateAccount = { screen = "register" },
                                onForgotPassword = { screen = "forgot_password" }
                            )
                            if (welcomeBackRole != null) {
                                LoginSuccessDialog(onContinue = { finishLogin() })
                            }
                        }

                        "forgot_password" -> ForgotPasswordScreen(
                            onBackToLogin = { screen = "login" },
                            onResetDone = {
                                toast(R.string.fp_success)
                                screen = "login"
                            }
                        )

                        "register" -> RegisterScreen(
                            onRegistered = { auth ->
                                vm.reset()
                                dvm.reset()
                                avm.reset()
                                pvm.reset()
                                screen = homeFor(auth.role)
                            },
                            onSignInClick = { screen = "login" }
                        )

                        "language" -> LanguageScreen(onSaved = { screen = "profile" })

                        "theme" -> ThemeScreen()

                        "profile" -> ProfileWithBottomBar(
                            role = ApiClient.session.role,
                            onPatientTab = onPatientTab,
                            onDoctorTab = { screen = doctorRouteFor(it) },
                            onAdminTab = { screen = adminRouteFor(it) }
                        ) {
                            ProfileScreen(
                                name = ApiClient.session.name,
                                email = ApiClient.session.email,
                                role = ApiClient.session.role ?: "",
                                onLanguageClick = { screen = "language" },
                                onThemeClick = { screen = "theme" },
                                onPersonalDetailsClick = { screen = "personal_details" },
                                onHelpClick = { screen = "help_support" },
                                onLogout = {
                                    ApiClient.session.clear()
                                    vm.reset()
                                    dvm.reset()
                                    avm.reset()
                                    pvm.reset()
                                    screen = "login"
                                }
                            )
                        }

                        "personal_details" -> {
                            val p = pvm.profile
                            if (p == null) {
                                LoadOrError(pvm.errorRes) { reload++ }
                            } else {
                                PersonalDetailsScreen(
                                    profile = p,
                                    isSaving = pvm.isSaving,
                                    errorRes = pvm.errorRes,
                                    onClearError = { pvm.clearError() },
                                    onBack = { screen = "profile" },
                                    isUploading = pvm.isUploading,
                                    onPickPhoto = { uri -> pvm.uploadPhoto(applicationContext, uri) },
                                    onRemovePhoto = { pvm.removePhoto() },
                                    onSave = { n, ph, g, bg, dob ->
                                        pvm.save(n, ph, g, bg, dob) {
                                            toast(R.string.pd_saved)
                                            screen = "profile"
                                        }
                                    }
                                )
                            }
                        }

                        "help_support" -> HelpSupportScreen(onBack = { screen = "profile" })

                        "admin_home" -> {
                            val deps = avm.departments
                            val docs = avm.doctors
                            if (deps == null || docs == null) {
                                LoadOrError(avm.errorRes) { reload++ }
                            } else {
                                AdminDashboardScreen(
                                    adminName = ApiClient.session.name,
                                    stats = avm.stats,
                                    onAddDoctor = { screen = "add_doctor" },
                                    onAddDepartment = { screen = "admin_departments" },
                                    onAvatarClick = { screen = "profile" },
                                    onTabSelected = { screen = adminRouteFor(it) },
                                    onRefresh = { avm.load() }
                                )
                            }
                        }

                        "admin_doctors" -> {
                            val docs = avm.doctors
                            if (docs == null) {
                                LoadOrError(avm.errorRes) { reload++ }
                            } else {
                                AdminDoctorsScreen(
                                    doctors = docs.sortedBy { it.name }.map {
                                        AdminDoctor(
                                            it.id, it.name, it.email.orEmpty(),
                                            it.departmentName, it.experienceYears, it.fee.toInt(),
                                            phone = it.phone.orEmpty(),
                                            departmentId = it.departmentId,
                                            bio = it.bio.orEmpty(),
                                            gender = it.gender.orEmpty(),
                                            active = it.active
                                        )
                                    },
                                    onAddDoctor = { screen = "add_doctor" },
                                    onRefresh = { avm.load() },
                                    onDoctorClick = { d ->
                                        editingDoctorId = d.id
                                        screen = "edit_doctor"
                                    },
                                    onTabSelected = { screen = adminRouteFor(it) }
                                )
                            }
                        }

                        "edit_doctor" -> {
                            val deps = avm.departments
                            val d = avm.doctors?.firstOrNull { it.id == editingDoctorId }
                            if (deps == null || d == null) {
                                LoadOrError(avm.errorRes) { reload++ }
                            } else {
                                AddDoctorScreen(
                                    departments = deps.map { AdminDepartment(it.id, it.name, it.icon.orEmpty(), 0) },
                                    isSubmitting = avm.isSubmitting,
                                    onBack = { screen = "admin_doctors" },
                                    editing = AdminDoctor(
                                        d.id, d.name, d.email.orEmpty(), d.departmentName,
                                        d.experienceYears, d.fee.toInt(),
                                        phone = d.phone.orEmpty(),
                                        departmentId = d.departmentId,
                                        bio = d.bio.orEmpty(),
                                        gender = d.gender.orEmpty(),
                                        active = d.active
                                    ),
                                    onToggleActive = {
                                        val makeActive = !d.active
                                        avm.setDoctorActive(d.id, makeActive) { ok, err ->
                                            if (ok) {
                                                toast(
                                                    if (makeActive) R.string.admin_doctor_activated
                                                    else R.string.admin_doctor_deactivated
                                                )
                                                screen = "admin_doctors"
                                            } else {
                                                toast(err)
                                            }
                                        }
                                    },
                                    onDelete = {
                                        avm.deleteDoctor(d.id) { ok, err ->
                                            if (ok) {
                                                toast(R.string.admin_doctor_deleted)
                                                screen = "admin_doctors"
                                            } else {
                                                toast(err)
                                            }
                                        }
                                    },
                                    onCreate = { name, _, _, phone, deptId, experience, fee, bio, gender, photo ->
                                        avm.updateDoctor(
                                            d.id,
                                            UpdateDoctorRequest(
                                                name = name,
                                                phone = phone.filter { c -> c.isDigit() || c == '+' }.ifBlank { null },
                                                departmentId = deptId,
                                                bio = bio.ifBlank { null },
                                                experienceYears = experience,
                                                fee = fee,
                                                gender = gender
                                            ),
                                            photoUri = photo,
                                            context = applicationContext
                                        ) { ok, err ->
                                            if (ok) {
                                                toast(R.string.admin_doctor_updated)
                                                screen = "admin_doctors"
                                            } else {
                                                toast(err)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        "add_doctor" -> {
                            val deps = avm.departments
                            if (deps == null) {
                                LoadOrError(avm.errorRes) { reload++ }
                            } else {
                                AddDoctorScreen(
                                    departments = deps.map { AdminDepartment(it.id, it.name, it.icon.orEmpty(), 0) },
                                    isSubmitting = avm.isSubmitting,
                                    onBack = { screen = "admin_doctors" },
                                    onCreate = { name, email, password, phone, deptId, experience, fee, bio, gender, photo ->
                                        avm.createDoctor(
                                            CreateDoctorRequest(
                                                name = name,
                                                email = email,
                                                password = password,
                                                phone = phone.filter { c -> c.isDigit() || c == '+' }.ifBlank { null },
                                                departmentId = deptId,
                                                bio = bio.ifBlank { null },
                                                experienceYears = experience,
                                                fee = fee,
                                                gender = gender.ifBlank { null }
                                            ),
                                            photoUri = photo,
                                            context = applicationContext
                                        ) { ok, err ->
                                            if (ok) {
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    getString(R.string.admin_doctor_created),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                screen = "admin_doctors"
                                            } else {
                                                toast(err)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        "admin_departments" -> {
                            val deps = avm.departments
                            if (deps == null) {
                                LoadOrError(avm.errorRes) { reload++ }
                            } else {
                                val docs = avm.doctors.orEmpty()
                                AdminDepartmentsScreen(
                                    departments = deps.map { dep ->
                                        AdminDepartment(
                                            dep.id, dep.name, dep.icon.orEmpty(),
                                            docs.count { it.departmentId == dep.id }
                                        )
                                    },
                                    isSubmitting = avm.isSubmitting,
                                    onRefresh = { avm.load() },
                                    clearSignal = deptAdded,
                                    onAdd = { name, icon ->
                                        avm.createDepartment(name, icon) { ok, err ->
                                            if (ok) {
                                                deptAdded++
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    getString(R.string.admin_department_added),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                toast(err)
                                            }
                                        }
                                    },
                                    onDepartmentClick = { dep ->
                                        editingDepartmentId = dep.id
                                        screen = "department_detail"
                                    },
                                    onTabSelected = { screen = adminRouteFor(it) }
                                )
                            }
                        }

                        "department_detail" -> {
                            val deps = avm.departments
                            val dep = deps?.firstOrNull { it.id == editingDepartmentId }
                            if (deps == null || dep == null) {
                                LoadOrError(avm.errorRes) { reload++ }
                            } else {
                                AdminDepartmentDetailScreen(
                                    department = AdminDepartment(
                                        dep.id, dep.name, dep.icon.orEmpty(),
                                        avm.doctors.orEmpty().count { it.departmentId == dep.id }
                                    ),
                                    isSubmitting = avm.isSubmitting,
                                    onBack = { screen = "admin_departments" },
                                    onSave = { newName, newIcon ->
                                        avm.updateDepartment(dep.id, newName, newIcon) { ok, err ->
                                            if (ok) toast(R.string.admin_department_updated) else toast(err)
                                        }
                                    },
                                    onDelete = {
                                        avm.deleteDepartment(dep.id) { ok, err ->
                                            if (ok) {
                                                toast(R.string.admin_department_deleted)
                                                screen = "admin_departments"
                                            } else {
                                                toast(err)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        "patient_home" -> {
                            val next = nextAppointmentOf(vm.appointments, today)
                            PatientHomeScreen(
                                patientName = ApiClient.session.name,
                                queue = vm.queue?.let { q -> vm.activeAppointment?.toQueueInfo(q) },
                                nextAppointment = next?.toNext(today, todayWord, tomorrowWord, locale),
                                onBookClick = {
                                    selectedDepartmentId = 0L
                                    selectedDepartment = ""
                                    vm.clearDoctors()
                                    screen = "doctors"
                                },
                                onAppointmentClick = { screen = "my_appointments" },
                                isRefreshing = vm.refreshing,
                                onRefresh = { vm.refreshAll(); vm.loadDepartments() },
                                onAvatarClick = { screen = "profile" },
                                onTabSelected = onPatientTab,
                                onPrescriptionsClick = { screen = "prescriptions" },
                                departments = vm.departments?.let { deps ->
                                    val docs = vm.allDoctors.orEmpty()
                                    deps.map { dep -> dep.toUi(docs.count { it.departmentId == dep.id }) }
                                }.orEmpty(),
                                onDepartmentClick = { dept ->
                                    selectedDepartment = dept.name
                                    selectedDepartmentId = dept.id.toLong()
                                    vm.clearDoctors()
                                    screen = "doctors"
                                }
                            )
                        }

                        "departments" -> {
                            val deps = vm.departments
                            if (deps == null) {
                                LoadOrError(vm.errorRes) { reload++ }
                            } else {
                                val docs = vm.allDoctors.orEmpty()
                                DepartmentsScreen(
                                    departments = deps.map { dep ->
                                        dep.toUi(docs.count { it.departmentId == dep.id })
                                    },
                                    onDepartmentClick = { dept ->
                                        selectedDepartment = dept.name
                                        selectedDepartmentId = dept.id.toLong()
                                        vm.clearDoctors()
                                        screen = "doctors"
                                    },
                                    onTabSelected = onPatientTab
                                )
                            }
                        }

                        "doctors" -> {
                            val docs = vm.deptDoctors
                            if (docs == null) {
                                LoadOrError(vm.errorRes, skeleton = true) { reload++ }
                            } else {
                                DoctorsListScreen(
                                    isRefreshing = vm.refreshing,
                                    onRefresh = { vm.refreshDoctors(selectedDepartmentId) },
                                    departments = vm.departments.orEmpty().map { it.id to it.name },
                                    selectedDepartmentId = selectedDepartmentId,
                                    onDepartmentSelected = { id ->
                                        selectedDepartmentId = id
                                        vm.loadDoctors(id)
                                    },
                                    searchHint = stringResource(R.string.search_doctors),
                                    doctors = docs.map { d ->
                                        val ups = vm.upcoming[d.id].orEmpty()
                                        d.toItem(
                                            nextSlot = ups.firstOrNull()
                                                ?.let { slotLabel(it, today, todayWord, tomorrowWord, locale) },
                                            availableToday = ups.any { it.first == today },
                                            rating = vm.ratings[d.id]
                                        )
                                    },
                                    onDoctorClick = { doctor ->
                                        selectedDoctorId = doctor.id.toLong()
                                        selectedDoctorName = doctor.name
                                        screen = "doctor_detail"
                                    },
                                    onTabSelected = onPatientTab
                                )
                            }
                        }

                        "doctor_detail" -> {
                            val d = vm.deptDoctors?.firstOrNull { it.id == selectedDoctorId }
                            if (d == null) {
                                LoadOrError(vm.errorRes) { reload++ }
                            } else {
                                val ups = vm.upcoming[d.id].orEmpty()
                                DoctorDetailScreen(
                                    doctor = d.toDetail(
                                        nextSlots = ups.map { slotLabel(it, today, todayWord, tomorrowWord, locale) },
                                        availableToday = ups.any { it.first == today },
                                        rating = vm.ratings[d.id],
                                        reviews = vm.doctorReviews
                                    ),
                                    onBack = { screen = "doctors" },
                                    onBookClick = {
                                        vm.clearWeek()
                                        screen = "pick_slot"
                                    },
                                    onSeeAllClick = {
                                        vm.clearWeek()
                                        screen = "pick_slot"
                                    }
                                )
                            }
                        }

                        "pick_slot" -> {
                            val week = vm.week
                            if (week == null) {
                                LoadOrError(vm.errorRes) { reload++ }
                            } else {
                                PickSlotScreen(
                                    doctorName = selectedDoctorName,
                                    slotsForDate = { date ->
                                        week[date].orEmpty().toSlotItems(date, today, LocalTime.now(), locale)
                                    },
                                    isSubmitting = vm.isBooking,
                                    onConfirm = { _, slot, reason ->
                                        vm.book(slot.id, reason) { ok, err ->
                                            if (ok) {
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    getString(R.string.booking_requested),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                vm.loadAppointments()
                                                screen = "my_appointments"
                                            } else {
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    getString(err ?: R.string.error_generic),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                vm.loadWeek(selectedDoctorId)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        "my_appointments" -> {

                            LaunchedEffect(Unit) {
                                while (true) {
                                    kotlinx.coroutines.delay(15_000L)
                                    vm.loadHome()
                                }
                            }
                            val list = vm.appointments
                            if (list == null) {
                                LoadOrError(vm.errorRes, skeleton = true) { reload++ }
                            } else {
                                val fees = vm.allDoctors.orEmpty().associate { it.id to it.fee.toInt() }
                                MyAppointmentsScreen(
                                    isRefreshing = vm.refreshing,
                                    onRefresh = { vm.refreshAll() },
                                    onBookClick = {
                                        selectedDepartmentId = 0L
                                        selectedDepartment = ""
                                        vm.clearDoctors()
                                        screen = "doctors"
                                    },
                                    appointments = list.toItems(
                                        fees, today, todayWord, tomorrowWord, locale,
                                        servedUpTo = vm.queue?.let { q -> vm.activeAppointment?.let { it.id to q.currentToken } },
                                        myReviews = vm.myReviews
                                    ),
                                    onRate = { item, stars, comment ->
                                        vm.submitReview(item.id, stars, comment) { ok, err ->
                                            Toast.makeText(
                                                this@MainActivity,
                                                getString(if (ok) R.string.review_thanks else (err ?: R.string.error_generic)),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    onCancel = { item ->
                                        vm.cancel(item.id) { ok, err ->
                                            Toast.makeText(
                                                this@MainActivity,
                                                getString(if (ok) R.string.booking_cancelled else (err ?: R.string.error_generic)),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    onDetailsClick = { item ->
                                        val rx = vm.prescriptions?.firstOrNull { it.appointmentId == item.id }
                                        if (rx != null) {
                                            selectedPrescriptionId = rx.id
                                            detailBackTo = "my_appointments"
                                            screen = "prescription_detail"
                                        } else {
                                            screen = if (item.status == "COMPLETED") "prescriptions" else "live_queue"
                                        }
                                    },
                                    onTabSelected = onPatientTab
                                )
                            }
                        }

                        "live_queue" -> {
                            val appt = vm.activeAppointment
                            val q = vm.queue

                            val turnOver = appt != null && q != null &&
                                (appt.tokenNo ?: Int.MAX_VALUE) <= q.currentToken &&
                                runCatching { !LocalTime.parse(appt.endTime).isAfter(LocalTime.now()) }
                                    .getOrDefault(false)
                            when {
                                vm.appointments == null -> LoadOrError(vm.errorRes) { reload++ }
                                appt == null || turnOver -> FullScreenMessage(R.string.queue_not_available, R.string.back) {
                                    screen = "my_appointments"
                                }
                                q == null -> LoadOrError(vm.errorRes) { reload++ }
                                else -> LiveQueueScreen(
                                    info = appt.toLiveQueueInfo(q, locale),
                                    onBack = { screen = "my_appointments" },
                                    onRefresh = { vm.refreshQueue() }
                                )
                            }
                        }

                        "prescriptions" -> {
                            val list = vm.prescriptions
                            if (list == null) {
                                LoadOrError(vm.errorRes) { reload++ }
                            } else {
                                PrescriptionsScreen(
                                    prescriptions = list.toPrescriptionItems(vm.appointments.orEmpty(), today, locale),
                                    onPrescriptionClick = { p ->
                                        selectedPrescriptionId = p.id
                                        detailBackTo = "prescriptions"
                                        screen = "prescription_detail"
                                    },
                                    onTabSelected = onPatientTab,
                                    isRefreshing = vm.refreshing,
                                    onRefresh = { vm.refreshAll() }
                                )
                            }
                        }

                        "prescription_detail" -> {
                            val list = vm.prescriptions
                            if (list == null) {
                                LoadOrError(vm.errorRes) { reload++ }
                            } else {
                                val item = list
                                    .toPrescriptionItems(vm.appointments.orEmpty(), today, locale)
                                    .firstOrNull { it.id == selectedPrescriptionId }
                                if (item == null) {
                                    FullScreenError(R.string.error_generic) { screen = "prescriptions" }
                                } else {
                                    PrescriptionDetailScreen(
                                        prescription = item,
                                        onBack = { screen = detailBackTo }
                                    )
                                }
                            }
                        }

                        "doctor_dashboard" -> {
                            val list = dvm.appointments
                            if (list == null) {
                                LoadOrError(dvm.errorRes) { reload++ }
                            } else {
                                DoctorDashboardScreen(
                                    doctorName = ApiClient.session.name,
                                    appointments = list.toDoctorAppointments(locale, noReason),
                                    onRefresh = { dvm.refreshAppointments() },
                                    pendingRequests = dvm.requests?.size ?: 0,
                                    onOpenRequests = { screen = "doctor_requests" },
                                    onOpenHistory = {
                                        historyEpoch = LocalDate.now().toEpochDay()
                                        screen = "doctor_history"
                                    },
                                    onAvatarClick = { screen = "profile" },
                                    onTabSelected = { screen = doctorRouteFor(it) }
                                )
                            }
                        }

                        "doctor_history" -> {
                            val list = dvm.appointments
                            if (list == null) {
                                LoadOrError(dvm.errorRes) { reload++ }
                            } else {
                                DoctorHistoryScreen(
                                    appointments = list.toDoctorAppointments(locale, noReason),
                                    selectedDate = LocalDate.ofEpochDay(historyEpoch),
                                    onDateChange = { d ->
                                        historyEpoch = d.toEpochDay()
                                        dvm.loadAppointments(d, clear = false)
                                    },
                                    onBack = { screen = "doctor_dashboard" },
                                    onComplete = { a ->
                                        dvm.act(a.id, DoctorAction.COMPLETE) { ok, err -> if (!ok) toast(err) }
                                    },
                                    onAppointmentClick = { a ->
                                        if (a.status == "CONFIRMED" || a.status == "COMPLETED") {
                                            selectedDocAppt = a
                                            rxBackTo = "doctor_history"
                                            screen = "write_prescription"
                                        } else {
                                            toast(R.string.rx_needs_confirmed)
                                        }
                                    },
                                    onRefresh = { dvm.refreshAppointments() }
                                )
                            }
                        }

                        "create_slots" -> CreateSlotsScreen(
                            onCreate = { date, start, end, length, _ ->
                                dvm.createSlots(date, start, end, length) { ok, count, err ->
                                    if (ok) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            getString(
                                                R.string.slots_created,
                                                NumberFormat.getInstance(locale).format(count)
                                            ),
                                            Toast.LENGTH_LONG
                                        ).show()
                                        screen = "doctor_dashboard"
                                    } else {
                                        toast(err)
                                    }
                                }
                            },
                            isSubmitting = dvm.isSubmitting,
                            onTabSelected = { screen = doctorRouteFor(it) }
                        )

                        "doctor_requests" -> {
                            val list = dvm.requests
                            if (list == null) {
                                LoadOrError(dvm.errorRes) { reload++ }
                            } else {
                                DoctorRequestsScreen(
                                    items = list.toRequestItems(locale, noReason),
                                    onBack = { screen = "doctor_dashboard" },
                                    onRefresh = { dvm.loadRequests(clear = false) },
                                    onConfirm = { r, done ->
                                        dvm.act(r.id, DoctorAction.CONFIRM) { ok, err ->
                                            done()
                                            if (!ok) toast(err)
                                        }
                                    },
                                    onReject = { r, done ->
                                        dvm.act(r.id, DoctorAction.REJECT) { ok, err ->
                                            done()
                                            if (!ok) toast(err)
                                        }
                                    }
                                )
                            }
                        }

                        "queue_control" -> {
                            val q = dvm.queue
                            val qa = dvm.queueAppointments
                            if (q == null || qa == null) {
                                LoadOrError(dvm.errorRes) { reload++ }
                            } else {

                                val nowTick by produceState(LocalTime.now()) {
                                    while (true) {
                                        delay(30_000)
                                        value = LocalTime.now()
                                    }
                                }
                                val queueInfo = queueInfoOf(q, qa, dvm.myDepartment, locale, nowTick)
                                QueueControlScreen(
                                    info = queueInfo,
                                    onCallNext = {
                                        dvm.callNext { ok, err -> if (!ok) toast(err) }
                                    },
                                    onWritePrescription = {
                                        queueInfo.nowServingId?.let { id ->
                                            qa.toDoctorAppointments(locale, noReason).firstOrNull { it.id == id }?.let { a ->
                                                selectedDocAppt = a
                                                rxBackTo = "queue_control"
                                                screen = "write_prescription"
                                            }
                                        }
                                    },
                                    onComplete = { done ->
                                        val id = queueInfo.nowServingId
                                        if (id == null) {
                                            done()
                                        } else {
                                            dvm.act(id, DoctorAction.COMPLETE) { ok, err ->
                                                done()
                                                if (ok) dvm.loadQueue(clear = false) else toast(err)
                                            }
                                        }
                                    },
                                    isCalling = dvm.isCalling,
                                    onRefresh = { dvm.loadQueue(clear = false) },
                                    onTabSelected = { screen = doctorRouteFor(it) }
                                )
                            }
                        }

                        "write_prescription" -> {
                            val a = selectedDocAppt
                            if (a != null) {
                                WritePrescriptionScreen(
                                    patientName = a.patientName,
                                    patientGender = a.patientGender,
                                    patientPhotoUrl = a.patientPhotoUrl,
                                    department = a.department,
                                    time = a.time,
                                    status = a.status,
                                    onBack = { screen = rxBackTo },
                                    onSave = { diagnosis, medicines, notes ->
                                        dvm.savePrescription(a.id, diagnosis, medicines, notes) { ok, err ->
                                            if (ok) {
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    getString(R.string.rx_saved),
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                screen = rxBackTo
                                            } else {
                                                toast(err)
                                            }
                                        }
                                    },
                                    isSubmitting = dvm.isSubmitting
                                )
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}
