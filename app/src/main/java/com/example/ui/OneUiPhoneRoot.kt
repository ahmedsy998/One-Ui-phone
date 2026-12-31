package com.example.ui

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.CallPreviewState
import com.example.data.model.CallerBackgroundCatalog
import com.example.ui.screens.AddEditContactScreen
import com.example.ui.screens.BackgroundGalleryMode
import com.example.ui.screens.BackgroundGalleryScreen
import com.example.ui.screens.BackgroundPreviewScreen
import com.example.ui.screens.CallPreviewScreen
import com.example.ui.screens.ContactDetailScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.DialpadScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.RecentsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashOverlay
import com.example.ui.theme.LocalOneUiColors
import kotlinx.coroutines.delay

object Routes {
    const val RECENTS = "recents"
    const val CONTACTS = "contacts"
    const val DIALPAD = "dialpad"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val CONTACT_DETAIL = "contact_detail/{contactId}"
    const val CONTACT_EDIT = "contact_edit?contactId={contactId}&phone={phone}"
    const val BG_GALLERY = "bg_gallery?mode={mode}&contactId={contactId}"
    const val BG_PREVIEW = "bg_preview/{bgId}?mode={mode}&contactId={contactId}"
    const val CALL_PREVIEW = "call_preview"

    fun contactDetail(contactId: String) = "contact_detail/${Uri.encode(contactId)}"
    fun contactEdit(contactId: String? = null, phone: String = "") =
        "contact_edit?contactId=${Uri.encode(contactId.orEmpty())}&phone=${Uri.encode(phone)}"
    fun bgGallery(mode: BackgroundGalleryMode, contactId: String = "") =
        "bg_gallery?mode=${mode.name}&contactId=${Uri.encode(contactId)}"
    fun bgPreview(bgId: String, mode: BackgroundGalleryMode, contactId: String = "") =
        "bg_preview/${Uri.encode(bgId)}?mode=${mode.name}&contactId=${Uri.encode(contactId)}"
}

private data class BottomTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val PrimaryTabs = listOf(
    BottomTab(Routes.RECENTS, R.string.nav_recents, Icons.Rounded.History, Icons.Outlined.History, "nav_recents"),
    BottomTab(Routes.CONTACTS, R.string.nav_contacts, Icons.Rounded.Contacts, Icons.Outlined.Contacts, "nav_contacts"),
    BottomTab(Routes.DIALPAD, R.string.nav_dialpad, Icons.Rounded.Dialpad, Icons.Outlined.Dialpad, "nav_dialpad"),
    BottomTab(Routes.FAVORITES, R.string.nav_favorites, Icons.Rounded.Star, Icons.Outlined.StarOutline, "nav_favorites"),
    BottomTab(Routes.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
)

@Composable
fun OneUiPhoneRoot(
    viewModel: MainViewModel,
    initialTelNumber: String? = null,
    onLanguageSelected: (String) -> Unit = viewModel::setLanguage,
) {
    val context = LocalContext.current
    val ext = LocalOneUiColors.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val isReady by viewModel.isAppReady.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val contactsLoading by viewModel.contactsLoading.collectAsStateWithLifecycle()
    val hasContactsPerm by viewModel.hasContactsPermission.collectAsStateWithLifecycle()
    val hasCallLogPerm by viewModel.hasCallLogPermission.collectAsStateWithLifecycle()
    val hasPhonePerm by viewModel.hasPhoneStatePermission.collectAsStateWithLifecycle()
    val isDefaultDialer by viewModel.isDefaultDialer.collectAsStateWithLifecycle()
    val defaultDialerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshPermissionsAndDeviceData()
    }
    val contactBackgrounds by viewModel.contactBackgrounds.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val callRecords by viewModel.callRecords.collectAsStateWithLifecycle()
    val activeSims by viewModel.activeSims.collectAsStateWithLifecycle()
    val dialNumber by viewModel.dialNumber.collectAsStateWithLifecycle()
    val selectedSimSlot by viewModel.selectedSimSlot.collectAsStateWithLifecycle()
    val recentsFilter by viewModel.recentsFilter.collectAsStateWithLifecycle()
    val recentsSort by viewModel.recentsSort.collectAsStateWithLifecycle()
    val recentsSearch by viewModel.recentsSearch.collectAsStateWithLifecycle()
    val contactsSearch by viewModel.contactsSearch.collectAsStateWithLifecycle()
    val callPreviewPayload by viewModel.callPreviewPayload.collectAsStateWithLifecycle()
    val snackbarRes by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(isReady) {
        if (isReady) {
            delay(550)
            showSplash = false
        }
    }

    var handledInitialTel by remember(initialTelNumber) { mutableStateOf(false) }
    LaunchedEffect(initialTelNumber, showSplash, settings.onboardingCompleted) {
        if (!handledInitialTel && !showSplash && settings.onboardingCompleted && !initialTelNumber.isNullOrBlank()) {
            handledInitialTel = true
            viewModel.setDialNumber(initialTelNumber)
            runCatching {
                navController.navigate(Routes.DIALPAD) {
                    launchSingleTop = true
                }
            }
        }
    }

    LaunchedEffect(snackbarRes) {
        val resId = snackbarRes ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(context.getString(resId))
        viewModel.consumeSnackbar()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomNav = currentDestination?.route in PrimaryTabs.map { it.route }

    if (showSplash) {
        SplashOverlay()
        return
    }

    if (!settings.onboardingCompleted) {
        OnboardingScreen(
            hasContactsPermission = hasContactsPerm,
            hasCallLogPermission = hasCallLogPerm,
            hasPhoneStatePermission = hasPhonePerm,
            isDefaultDialer = isDefaultDialer,
            onPermissionsUpdated = { viewModel.refreshPermissionsAndDeviceData() },
            onComplete = { viewModel.completeOnboarding() },
        )
        return
    }

    val favoriteIds = remember(favorites) { favorites.map { it.contactId }.toSet() }
    val unknownCallerLabel = stringResource(R.string.recents_unknown_caller)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail && showBottomNav) {
                NavigationRail(
                    containerColor = ext.cardSurface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    PrimaryTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = stringResource(tab.labelRes),
                                )
                            },
                            label = {
                                Text(stringResource(tab.labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            },
                            modifier = Modifier.testTag(tab.testTag),
                        )
                    }
                }
            }

            Scaffold(
                containerColor = ext.canvasBackground,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    AnimatedVisibility(
                        visible = showBottomNav && !useRail,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        NavigationBar(
                            containerColor = ext.cardSurface,
                            tonalElevation = 0.dp,
                        ) {
                            PrimaryTabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            stringResource(tab.labelRes),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ext.accent,
                                        selectedTextColor = ext.accent,
                                        indicatorColor = ext.accentSoft,
                                        unselectedIconColor = ext.textSecondary,
                                        unselectedTextColor = ext.textSecondary,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (currentDestination?.route == Routes.CALL_PREVIEW ||
                                currentDestination?.route?.startsWith("bg_preview") == true
                            ) {
                                Modifier
                            } else {
                                Modifier.padding(innerPadding)
                            },
                        ),
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.RECENTS,
                    ) {
                        composable(Routes.RECENTS) {
                            RecentsScreen(
                                records = callRecords,
                                contacts = contacts,
                                filter = recentsFilter,
                                sortOrder = recentsSort,
                                searchQuery = recentsSearch,
                                onFilterChange = viewModel::setRecentsFilter,
                                onSortChange = viewModel::setRecentsSort,
                                onSearchChange = viewModel::setRecentsSearch,
                                onCall = { num ->
                                    if (!viewModel.placeCall(context, num)) {
                                        viewModel.emitSnackbar(R.string.dialpad_no_dialer_app)
                                    }
                                },
                                onMessage = { num ->
                                    if (!viewModel.sendMessage(context, num)) {
                                        viewModel.emitSnackbar(R.string.dialpad_no_sms_app)
                                    }
                                },
                                onOpenContact = { c -> navController.navigate(Routes.contactDetail(c.id)) },
                                onAddContactWithNumber = { num -> navController.navigate(Routes.contactEdit(phone = num)) },
                                onDeleteRecord = viewModel::deleteCallRecord,
                                onDeleteRecords = viewModel::deleteCallRecords,
                                onClearAll = viewModel::clearCallHistory,
                                onPreviewIncoming = {
                                    val first = contacts.firstOrNull()
                                    viewModel.prepareCallPreview(
                                        contact = first,
                                        phoneNumber = first?.primaryPhone.orEmpty(),
                                        fallbackName = unknownCallerLabel,
                                        initialState = CallPreviewState.INCOMING,
                                    )
                                    navController.navigate(Routes.CALL_PREVIEW)
                                },
                            )
                        }

                        composable(Routes.CONTACTS) {
                            ContactsScreen(
                                contacts = contacts,
                                contactBackgrounds = contactBackgrounds,
                                favoriteIds = favoriteIds,
                                isLoading = contactsLoading,
                                hasPermission = hasContactsPerm,
                                searchQuery = contactsSearch,
                                onSearchChange = viewModel::setContactsSearch,
                                onPermissionsUpdated = viewModel::refreshPermissionsAndDeviceData,
                                onOpenContact = { c -> navController.navigate(Routes.contactDetail(c.id)) },
                                onAddContact = { navController.navigate(Routes.contactEdit()) },
                                onCallContact = { c ->
                                    if (!viewModel.placeCall(context, c.primaryPhone, c)) {
                                        viewModel.emitSnackbar(R.string.dialpad_no_dialer_app)
                                    }
                                },
                            )
                        }

                        composable(Routes.DIALPAD) {
                            DialpadScreen(
                                number = dialNumber,
                                contacts = contacts,
                                activeSims = activeSims,
                                selectedSimSlot = selectedSimSlot,
                                hapticsEnabled = settings.hapticsEnabled,
                                onDigitPress = viewModel::appendDigit,
                                onBackspace = viewModel::deleteLastDigit,
                                onClearAll = viewModel::clearDialNumber,
                                onSetNumber = viewModel::setDialNumber,
                                onSelectSimSlot = viewModel::setSelectedSimSlot,
                                onCall = { num ->
                                    if (!viewModel.placeCall(context, num)) {
                                        viewModel.emitSnackbar(R.string.dialpad_no_dialer_app)
                                    }
                                },
                                onMessage = { num ->
                                    if (!viewModel.sendMessage(context, num)) {
                                        viewModel.emitSnackbar(R.string.dialpad_no_sms_app)
                                    }
                                },
                                onAddContact = { num -> navController.navigate(Routes.contactEdit(phone = num)) },
                                onPreviewCall = { num, contact ->
                                    viewModel.prepareCallPreview(
                                        contact = contact ?: viewModel.findContactByPhone(num),
                                        phoneNumber = num,
                                        fallbackName = if (num.isBlank()) unknownCallerLabel else num,
                                        initialState = CallPreviewState.DIALING,
                                    )
                                    navController.navigate(Routes.CALL_PREVIEW)
                                },
                                onNotify = viewModel::emitSnackbar,
                            )
                        }

                        composable(Routes.FAVORITES) {
                            FavoritesScreen(
                                favorites = favorites,
                                allContacts = contacts,
                                onCall = { num ->
                                    if (!viewModel.placeCall(context, num)) {
                                        viewModel.emitSnackbar(R.string.dialpad_no_dialer_app)
                                    }
                                },
                                onMessage = { num ->
                                    if (!viewModel.sendMessage(context, num)) {
                                        viewModel.emitSnackbar(R.string.dialpad_no_sms_app)
                                    }
                                },
                                onOpenContact = { c -> navController.navigate(Routes.contactDetail(c.id)) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onRemoveFavorite = viewModel::removeFavorite,
                                onMoveFavorite = viewModel::moveFavorite,
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                activeSims = activeSims,
                                callRecordsCount = callRecords.size,
                                customBackgroundsCount = contactBackgrounds.size,
                                favoritesCount = favorites.size,
                                isDefaultDialer = isDefaultDialer,
                                onRequestDefaultDialer = {
                                    val intent = com.example.telecom.DefaultDialerHelper.createRequestDefaultDialerIntent(context)
                                    if (intent != null) {
                                        runCatching { defaultDialerLauncher.launch(intent) }
                                    }
                                },
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetLanguage = onLanguageSelected,
                                onSetAnimationEnabled = viewModel::setAnimationEnabled,
                                onSetHapticsEnabled = viewModel::setHapticsEnabled,
                                onSetDialpadHighlight = viewModel::setDialpadHighlightEnabled,
                                onSetDefaultSim = viewModel::setDefaultSimPreference,
                                onOpenGlobalGallery = {
                                    navController.navigate(Routes.bgGallery(BackgroundGalleryMode.GLOBAL))
                                },
                                onOpenUnknownGallery = {
                                    navController.navigate(Routes.bgGallery(BackgroundGalleryMode.UNKNOWN))
                                },
                                onResetContactBackgrounds = {
                                    viewModel.resetAllContactBackgrounds()
                                    viewModel.emitSnackbar(R.string.action_applied)
                                },
                                onPreviewCallState = { state ->
                                    val first = contacts.firstOrNull()
                                    viewModel.prepareCallPreview(
                                        contact = first,
                                        phoneNumber = first?.primaryPhone.orEmpty(),
                                        fallbackName = unknownCallerLabel,
                                        initialState = state,
                                    )
                                    navController.navigate(Routes.CALL_PREVIEW)
                                },
                                onReopenOnboarding = viewModel::reopenOnboarding,
                            )
                        }

                        composable(
                            route = Routes.CONTACT_DETAIL,
                            arguments = listOf(navArgument("contactId") { type = NavType.StringType }),
                        ) { entry ->
                            val contactId = entry.arguments?.getString("contactId").orEmpty()
                            val contact = viewModel.findContactById(contactId)
                            if (contact != null) {
                                val assigned = contactBackgrounds.firstOrNull { it.contactId == contact.id }
                                ContactDetailScreen(
                                    contact = contact,
                                    assignedBackground = assigned,
                                    globalBackgroundId = settings.globalBackgroundId,
                                    animationEnabled = settings.animationEnabled,
                                    isFavorite = favoriteIds.contains(contact.id),
                                    onBack = { navController.popBackStack() },
                                    onCall = { num ->
                                        if (!viewModel.placeCall(context, num, contact)) {
                                            viewModel.emitSnackbar(R.string.dialpad_no_dialer_app)
                                        }
                                    },
                                    onMessage = { num ->
                                        if (!viewModel.sendMessage(context, num)) {
                                            viewModel.emitSnackbar(R.string.dialpad_no_sms_app)
                                        }
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(contact) },
                                    onEdit = { navController.navigate(Routes.contactEdit(contactId = contact.id)) },
                                    onDelete = {
                                        viewModel.deleteContact(contact.id) { ok ->
                                            if (ok) {
                                                viewModel.emitSnackbar(R.string.action_deleted)
                                                navController.popBackStack()
                                            } else {
                                                viewModel.emitSnackbar(R.string.contact_save_error)
                                            }
                                        }
                                    },
                                    onChangeBackground = {
                                        navController.navigate(Routes.bgGallery(BackgroundGalleryMode.CONTACT, contact.id))
                                    },
                                    onRemoveBackground = {
                                        viewModel.removeContactBackground(contact.id)
                                        viewModel.emitSnackbar(R.string.action_applied)
                                    },
                                    onPreviewCall = {
                                        viewModel.prepareCallPreview(
                                            contact = contact,
                                            phoneNumber = contact.primaryPhone,
                                            fallbackName = contact.displayName,
                                            initialState = CallPreviewState.INCOMING,
                                        )
                                        navController.navigate(Routes.CALL_PREVIEW)
                                    },
                                )
                            }
                        }

                        composable(
                            route = Routes.CONTACT_EDIT,
                            arguments = listOf(
                                navArgument("contactId") { type = NavType.StringType; defaultValue = "" },
                                navArgument("phone") { type = NavType.StringType; defaultValue = "" },
                            ),
                        ) { entry ->
                            val contactId = entry.arguments?.getString("contactId").orEmpty()
                            val phone = entry.arguments?.getString("phone").orEmpty()
                            val existing = viewModel.findContactById(contactId.takeIf { it.isNotBlank() })
                            AddEditContactScreen(
                                existingContact = existing,
                                initialPhone = phone,
                                onBack = { navController.popBackStack() },
                                onSave = { name, primary, extra, email ->
                                    if (existing == null) {
                                        viewModel.addContact(name, primary, extra, email) { ok ->
                                            viewModel.emitSnackbar(if (ok) R.string.contact_saved_device else R.string.contact_save_error)
                                            if (ok) navController.popBackStack()
                                        }
                                    } else {
                                        viewModel.updateContact(existing.id, name, primary, extra, email) { ok ->
                                            viewModel.emitSnackbar(if (ok) R.string.action_saved else R.string.contact_save_error)
                                            if (ok) navController.popBackStack()
                                        }
                                    }
                                },
                            )
                        }

                        composable(
                            route = Routes.BG_GALLERY,
                            arguments = listOf(
                                navArgument("mode") { type = NavType.StringType; defaultValue = BackgroundGalleryMode.GLOBAL.name },
                                navArgument("contactId") { type = NavType.StringType; defaultValue = "" },
                            ),
                        ) { entry ->
                            val modeName = entry.arguments?.getString("mode") ?: BackgroundGalleryMode.GLOBAL.name
                            val mode = runCatching { BackgroundGalleryMode.valueOf(modeName) }
                                .getOrDefault(BackgroundGalleryMode.GLOBAL)
                            val contactId = entry.arguments?.getString("contactId").orEmpty()
                            val contact = viewModel.findContactById(contactId.takeIf { it.isNotBlank() })
                            val selectedId = when (mode) {
                                BackgroundGalleryMode.GLOBAL -> settings.globalBackgroundId
                                BackgroundGalleryMode.UNKNOWN -> settings.unknownBackgroundId
                                BackgroundGalleryMode.CONTACT -> contactBackgrounds.firstOrNull { it.contactId == contactId }?.backgroundId
                                    ?: settings.globalBackgroundId
                            }
                            BackgroundGalleryScreen(
                                mode = mode,
                                targetContact = contact,
                                selectedBackgroundId = selectedId,
                                globalBackgroundId = settings.globalBackgroundId,
                                animationEnabled = settings.animationEnabled,
                                customizedContactsCount = contactBackgrounds.size,
                                onBack = { navController.popBackStack() },
                                onToggleAnimation = viewModel::setAnimationEnabled,
                                onPreviewTheme = { theme ->
                                    navController.navigate(Routes.bgPreview(theme.id, mode, contactId))
                                },
                                onRestoreDefault = if (mode == BackgroundGalleryMode.CONTACT && contact != null) {
                                    {
                                        viewModel.removeContactBackground(contact.id)
                                        viewModel.emitSnackbar(R.string.action_applied)
                                    }
                                } else null,
                            )
                        }

                        composable(
                            route = Routes.BG_PREVIEW,
                            arguments = listOf(
                                navArgument("bgId") { type = NavType.StringType },
                                navArgument("mode") { type = NavType.StringType; defaultValue = BackgroundGalleryMode.GLOBAL.name },
                                navArgument("contactId") { type = NavType.StringType; defaultValue = "" },
                            ),
                        ) { entry ->
                            val bgId = entry.arguments?.getString("bgId")
                            val modeName = entry.arguments?.getString("mode") ?: BackgroundGalleryMode.GLOBAL.name
                            val mode = runCatching { BackgroundGalleryMode.valueOf(modeName) }
                                .getOrDefault(BackgroundGalleryMode.GLOBAL)
                            val contactId = entry.arguments?.getString("contactId").orEmpty()
                            val contact = viewModel.findContactById(contactId.takeIf { it.isNotBlank() })
                            val theme = CallerBackgroundCatalog.findById(bgId)
                            BackgroundPreviewScreen(
                                theme = theme,
                                mode = mode,
                                targetContact = contact,
                                initialAnimationEnabled = settings.animationEnabled,
                                onBack = { navController.popBackStack() },
                                onApply = { animated ->
                                    when (mode) {
                                        BackgroundGalleryMode.GLOBAL -> {
                                            viewModel.setGlobalBackground(theme.id)
                                            viewModel.setAnimationEnabled(animated)
                                        }
                                        BackgroundGalleryMode.UNKNOWN -> {
                                            viewModel.setUnknownBackground(theme.id)
                                        }
                                        BackgroundGalleryMode.CONTACT -> {
                                            if (contact != null) {
                                                viewModel.assignContactBackground(contact, theme.id, animated)
                                            }
                                        }
                                    }
                                    viewModel.emitSnackbar(R.string.action_applied)
                                    navController.popBackStack()
                                },
                            )
                        }

                        composable(Routes.CALL_PREVIEW) {
                            val payload = callPreviewPayload
                            if (payload != null) {
                                CallPreviewScreen(
                                    payload = payload,
                                    onClose = { navController.popBackStack() },
                                    onPlaceRealCall = { num ->
                                        if (!viewModel.placeCall(context, num)) {
                                            viewModel.emitSnackbar(R.string.dialpad_no_dialer_app)
                                        }
                                    },
                                    onSendMessage = { num ->
                                        if (!viewModel.sendMessage(context, num)) {
                                            viewModel.emitSnackbar(R.string.dialpad_no_sms_app)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
