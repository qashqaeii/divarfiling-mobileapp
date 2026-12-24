package ir.divarfiling.mobile.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import ir.divarfiling.mobile.core.design.components.LocalDfMotionAllowed
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import dagger.hilt.android.EntryPointAccessors
import ir.divarfiling.mobile.feature.postcall.PostCallEntryPoint
import ir.divarfiling.mobile.feature.postcall.ui.PostCallInAppOverlay
import ir.divarfiling.mobile.feature.postcall.ui.PostCallSetupScreen
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.net.Uri
import ir.divarfiling.mobile.core.UrlQueryEncoding
import ir.divarfiling.mobile.core.design.components.DfBottomNavigation
import ir.divarfiling.mobile.core.design.DfIcons
import ir.divarfiling.mobile.core.design.components.DfNavItem
import ir.divarfiling.mobile.core.design.components.DfScreenContainerColor
import ir.divarfiling.mobile.feature.auth.LoginScreen
import ir.divarfiling.mobile.feature.crm.MatchRadarScreen
import ir.divarfiling.mobile.feature.crm.ContactDetailScreen
import ir.divarfiling.mobile.feature.crm.ContactsScreen
import ir.divarfiling.mobile.feature.crm.CrmHubScreen
import ir.divarfiling.mobile.feature.crm.DealDetailScreen
import ir.divarfiling.mobile.feature.contracts.ContractCreateScreen
import ir.divarfiling.mobile.feature.contracts.ContractDetailScreen
import ir.divarfiling.mobile.feature.contracts.ContractHandoverWizardScreen
import ir.divarfiling.mobile.feature.contracts.ContractPdfScreen
import ir.divarfiling.mobile.feature.contracts.ContractWizardScreen
import ir.divarfiling.mobile.feature.contracts.ContractsHomeScreen
import ir.divarfiling.mobile.feature.crm.WorkspaceWebScreen
import ir.divarfiling.mobile.feature.crm.DealFinanceDashboardScreen
import ir.divarfiling.mobile.feature.crm.DealsScreen
import ir.divarfiling.mobile.feature.crm.PropertiesScreen
import ir.divarfiling.mobile.feature.contentstudio.ContentStudioScreen
import ir.divarfiling.mobile.feature.crm.PropertyDetailScreen
import ir.divarfiling.mobile.feature.crm.TodayScreen
import ir.divarfiling.mobile.feature.extract.ExtractScreen
import ir.divarfiling.mobile.feature.extract.schedule.ExtractSchedulesScreen
import ir.divarfiling.mobile.feature.filing.DatasetsScreen
import ir.divarfiling.mobile.feature.filing.FilingSearchScreen
import ir.divarfiling.mobile.feature.filing.ListingDetailScreen
import ir.divarfiling.mobile.feature.filing.ListingsScreen
import ir.divarfiling.mobile.feature.home.HomeScreen
import ir.divarfiling.mobile.feature.notifications.NotificationsScreen
import ir.divarfiling.mobile.feature.settings.InstallHelpScreen
import ir.divarfiling.mobile.feature.settings.SettingsScreen
import ir.divarfiling.mobile.feature.ai.AiAssistantScreen
import ir.divarfiling.mobile.feature.crm.calendar.CrmCalendarScreen
import ir.divarfiling.mobile.feature.crm.templates.MessageTemplatesScreen
import ir.divarfiling.mobile.feature.extract.cloud.CloudExtractScreen
import ir.divarfiling.mobile.feature.filing.insights.DatasetInsightsScreen
import ir.divarfiling.mobile.feature.filing.map.CrmPropertyMapScreen
import ir.divarfiling.mobile.feature.filing.map.DatasetMapScreen
import ir.divarfiling.mobile.feature.search.GlobalSearchScreen
import ir.divarfiling.mobile.feature.license.PlansScreen
import ir.divarfiling.mobile.feature.forum.ForumScreen
import ir.divarfiling.mobile.feature.more.MoreHubScreen
import ir.divarfiling.mobile.feature.support.SupportTicketDetailScreen
import ir.divarfiling.mobile.feature.support.SupportTicketsScreen
import ir.divarfiling.mobile.feature.tools.SmartToolCalculatorScreen
import ir.divarfiling.mobile.feature.tools.ToolsScreen
import ir.divarfiling.mobile.feature.tools.ToolsViewModel
import ir.divarfiling.mobile.feature.tools.SmartToolId
import ir.divarfiling.mobile.feature.tools.smartToolIdFromKey
import ir.divarfiling.mobile.feature.team.AgencyActivityScreen
import ir.divarfiling.mobile.feature.team.AgencyAdvancedSettingsScreen
import ir.divarfiling.mobile.feature.team.AgencyAuditScreen
import ir.divarfiling.mobile.feature.team.AgencyContractsScreen
import ir.divarfiling.mobile.feature.team.AgencyInviteAcceptScreen
import ir.divarfiling.mobile.feature.team.AgencyProfileScreen
import ir.divarfiling.mobile.feature.team.AgencyAdvisorDetailScreen
import ir.divarfiling.mobile.feature.team.AgencyPerformanceScreen
import ir.divarfiling.mobile.feature.team.AgencySpaceDetailScreen
import ir.divarfiling.mobile.feature.team.AgencySpaceHubScreen
import ir.divarfiling.mobile.feature.team.AgencySpaceListScreen
import ir.divarfiling.mobile.feature.team.AgencySpaceTab
import ir.divarfiling.mobile.feature.team.AgencySeatsScreen
import ir.divarfiling.mobile.feature.team.TeamAnnouncementsScreen
import ir.divarfiling.mobile.feature.team.TeamHubScreen
import ir.divarfiling.mobile.feature.team.TeamInboxScreen
import ir.divarfiling.mobile.feature.team.TeamMembersScreen
import ir.divarfiling.mobile.feature.team.TeamMessagesScreen
import ir.divarfiling.mobile.feature.team.TeamThreadDetailScreen
import kotlinx.coroutines.flow.first

object Routes {
    const val LOGIN = "login"
    const val MAIN = "main"
    const val HOME = "home"
    const val CRM = "crm"
    const val CRM_CONTACTS = "crm/contacts?customerType={customerType}"
    const val CRM_CONTACT_DETAIL = "crm/contacts/{contactId}?openMatches={openMatches}"
    const val CRM_TODAY = "crm/today"
    const val CRM_RADAR = "crm/radar"
    const val CRM_AUTOMATION = "crm/automation"
    const val CRM_DUPLICATES = "crm/duplicates"
    const val SYNC_CONFLICTS = "sync/conflicts"
    const val CRM_IMPORT = "crm/import?kind={kind}"
    fun crmImport(kind: String = "contacts") = "crm/import?kind=$kind"
    const val FILING = "filing"
    const val FILING_SEARCH = "filing/search?query={query}&datasetIds={datasetIds}&map={map}"
    const val FILING_RETENTION_WARNINGS = "filing/retention-warnings"
    const val FILING_LISTINGS = "filing/{datasetId}"
    const val FILING_LISTING_DETAIL = "filing/listing/{token}"
    const val EXTRACT = "extract"
    const val EXTRACT_SCHEDULES = "extract/schedules"
    const val SETTINGS = "settings"
    const val POST_CALL_SETUP = "settings/post-call-setup"
    const val PLANS = "plans"
    const val SETTINGS_INSTALL_HELP = "settings/install-help"
    const val MORE = "more"
    const val FORUM = "forum"
    const val FILING_INSIGHTS = "filing/{datasetId}/insights?mapHandoff={mapHandoff}"
    const val FILING_MAP = "filing/{datasetId}/map"
    const val TEMPLATES = "templates"
    const val CALENDAR = "calendar"
    const val AI = "ai?contactId={contactId}&listingToken={listingToken}&mode={mode}"
    const val SUPPORT = "support"
    const val SUPPORT_DETAIL = "support/{ticketId}"
    const val CLOUD_EXTRACT = "cloud-extract"
    const val CRM_DEALS = "crm/deals?customerId={customerId}&propertyId={propertyId}&openCreate={openCreate}"
    const val CRM_DEALS_FINANCE = "crm/deals/finance"
    const val CRM_DEAL_DETAIL = "crm/deals/{dealId}"
    const val CRM_CONTRACTS = "crm/contracts"
    const val CRM_CONTRACT_DETAIL = "crm/contracts/{contractId}"
    const val CRM_CONTRACT_CREATE = "crm/contracts/create?dealId={dealId}"
    const val CRM_CONTRACT_PDF = "crm/contracts/{contractId}/pdf?title={title}&handoverId={handoverId}"
    const val CRM_CONTRACT_WIZARD = "crm/contracts/{contractId}/wizard"
    const val CRM_CONTRACT_HANDOVER = "crm/contracts/{contractId}/handover/{handoverId}"
    const val WEBSITE_BUILDER = "workspace/website-builder"
    const val WORKSPACE_WEB = "workspace/web?bridgeUrl={bridgeUrl}&webTitle={webTitle}"

    fun workspaceWeb(bridgeUrl: String, webTitle: String = "میزکار") =
        "workspace/web?bridgeUrl=${UrlQueryEncoding.encodeQueryComponent(bridgeUrl)}" +
            "&webTitle=${UrlQueryEncoding.encodeQueryComponent(webTitle)}"
    const val GLOBAL_SEARCH = "search/global"
    const val CRM_PROPERTY_MAP = "crm/properties/map"
    const val CRM_PROPERTIES = "crm/properties"
    const val MARKETPLACE_PUBLISHER = "marketplace/publisher"
    const val MARKETPLACE_LEADS = "marketplace/leads/{propertyId}?matches={matches}"
    fun marketplaceLeads(propertyId: Long = 0L, matches: Boolean = false) = "marketplace/leads/$propertyId?matches=$matches"
    const val MARKETPLACE_STOREFRONT = "marketplace/storefront/{kind}"
    fun marketplaceStorefront(kind: String = "consultant") = "marketplace/storefront/$kind"
    const val CRM_PROPERTY_DETAIL = "crm/properties/{propertyId}?openEdit={openEdit}"
    const val CRM_PROPERTY_CONTENT_STUDIO = "crm/properties/{propertyId}/content-studio"
    const val NOTIFICATIONS = "notifications"
    const val TOOLS = "tools"
    const val TOOL_CALCULATOR = "tools/{toolId}"
    const val TEAM = "team"
    const val TEAM_MESSAGES = "team/messages"
    const val TEAM_THREAD = "team/messages/{threadId}"
    const val TEAM_MEMBERS = "team/members"
    const val TEAM_ANNOUNCEMENTS = "team/announcements"
    const val TEAM_INBOX = "team/inbox"
    const val TEAM_ADVISOR = "team/advisors/{memberId}"
    const val TEAM_PERFORMANCE = "team/performance"
    const val TEAM_SEATS = "team/seats"
    const val TEAM_ADVANCED = "team/advanced"
    const val TEAM_ACTIVITY = "team/activity"
    const val TEAM_CONTRACTS = "team/contracts"
    const val TEAM_PROFILE = "team/profile"
    const val TEAM_AUDIT = "team/audit"
    const val TEAM_INVITE = "team/invite/{token}"

    fun agencyInvite(token: String) = "team/invite/${Uri.encode(token)}"
    const val TEAM_SMART_ALERTS = "team/smart-alerts"
    const val TEAM_SPACE = "team/space"
    const val TEAM_SPACE_BROWSE = "team/space/browse/{tab}"
    const val TEAM_SPACE_DETAIL = "team/space/{itemId}"

    fun teamSpaceBrowse(tab: String = AgencySpaceTab.ALL) = "team/space/browse/$tab"

    fun teamSpaceDetail(itemId: Long) = "team/space/$itemId"

    fun teamAdvisor(memberId: Long) = "team/advisors/$memberId"

    fun globalSearch() = GLOBAL_SEARCH
    fun crmPropertyMap() = CRM_PROPERTY_MAP
    fun listings(datasetId: String) = "filing/$datasetId"
    fun contacts(customerType: String? = null) =
        "crm/contacts?customerType=${Uri.encode(customerType.orEmpty())}"
    fun toolCalculator(toolId: String) = "tools/$toolId"
    fun filingSearch(query: String = "") = "filing/search?query=${Uri.encode(query)}"
    fun multiDatasetBrowse(ids: Set<String>, map: Boolean) = "filing/search?query=&datasetIds=${Uri.encode(ids.sorted().joinToString(","))}&map=$map"
    fun filingRetentionWarnings() = FILING_RETENTION_WARNINGS
    fun contactDetail(contactId: Long, openMatches: Boolean = false) =
        "crm/contacts/$contactId?openMatches=$openMatches"
    fun dealDetail(dealId: Long) = "crm/deals/$dealId"
    fun contractDetail(contractId: Long) = "crm/contracts/$contractId"
    fun contractCreate(dealId: Long = 0) = "crm/contracts/create?dealId=$dealId"
    fun contractPdf(contractId: Long, title: String = "", handoverId: Long = 0L) =
        "crm/contracts/$contractId/pdf?title=${Uri.encode(title)}&handoverId=$handoverId"
    fun contractWizard(contractId: Long) = "crm/contracts/$contractId/wizard"
    fun contractHandover(contractId: Long, handoverId: Long) =
        "crm/contracts/$contractId/handover/$handoverId"
    fun deals(
        customerId: Long? = null,
        propertyId: Long? = null,
        openCreate: Boolean = false,
    ) = "crm/deals?customerId=${customerId ?: 0}&propertyId=${propertyId ?: 0}&openCreate=$openCreate"
    fun propertyDetail(propertyId: Long, openEdit: Boolean = false) =
        "crm/properties/$propertyId?openEdit=$openEdit"
    fun propertyContentStudio(propertyId: Long) = "crm/properties/$propertyId/content-studio"
    fun listingDetail(token: String) = "filing/listing/$token"
    fun datasetInsights(datasetId: String, handoff: String? = null) = "filing/$datasetId/insights" +
        (handoff?.let { "?mapHandoff=" + android.net.Uri.encode(it) } ?: "")
    fun datasetMap(datasetId: String) = "filing/$datasetId/map"
    fun supportDetail(ticketId: Long) = "support/$ticketId"
    fun ai(
        contactId: Long? = null,
        listingToken: String? = null,
        mode: String? = null,
    ): String {
        val contact = Uri.encode(contactId?.toString().orEmpty())
        val token = Uri.encode(listingToken.orEmpty())
        val action = Uri.encode(mode.orEmpty())
        return "ai?contactId=$contact&listingToken=$token&mode=$action"
    }
    fun teamThread(threadId: Long) = "team/messages/$threadId"

    val mainTabs = setOf(HOME, FILING, MORE, CRM_PROPERTIES, CRM_CONTACTS)
}

@Composable
fun DivarFilingNavHost(
    deepLink: DeepLinkTarget? = null,
    onDeepLinkHandled: () -> Unit = {},
    pendingPostCallContactId: Long? = null,
    onPostCallContactHandled: () -> Unit = {},
    sessionViewModel: SessionViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val motionAllowed = LocalDfMotionAllowed.current
    var isLoggedIn by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(Unit) {
        sessionViewModel.isLoggedIn.collect { loggedIn ->
            isLoggedIn = loggedIn
        }
    }

    when (isLoggedIn) {
        null -> { /* splash */ }
        false -> {
            LaunchedEffect(deepLink) {
                if (deepLink is DeepLinkTarget.AgencyInvite) {
                    sessionViewModel.rememberPendingInvite(deepLink.token)
                    onDeepLinkHandled()
                }
            }
            NavHost(
                navController, startDestination = Routes.LOGIN,
                enterTransition = { if (motionAllowed) fadeIn(tween(200)) else EnterTransition.None },
                exitTransition = { if (motionAllowed) fadeOut(tween(120)) else ExitTransition.None },
            ) {
                composable(Routes.LOGIN) {
                    LoginScreen(
                        onLoggedIn = { isLoggedIn = true },
                    )
                }
            }
        }
        true -> {
            LaunchedEffect(Unit) {
                sessionViewModel.consumePendingInvite()?.let { token ->
                    navController.navigate(Routes.agencyInvite(token))
                }
            }
            LaunchedEffect(deepLink) {
                deepLink?.let { target ->
                    if (target is DeepLinkTarget.Payment) {
                        sessionViewModel.rememberPendingOrder(target.orderId)
                    }
                    navController.navigateDeepLink(target)
                    onDeepLinkHandled()
                }
            }
            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                        sessionViewModel.consumePendingPayment()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }
            val bottomItems = listOf(
                DfNavItem(Routes.FILING, "فایلینگ", icon = DfIcons.Folder),
                DfNavItem(Routes.CRM_CONTACTS, "مخاطبین", icon = DfIcons.Users),
                DfNavItem(Routes.HOME, "میزکار", icon = DfIcons.Home, isCenter = true),
                DfNavItem(Routes.CRM_PROPERTIES, "املاک من", icon = DfIcons.Building),
                DfNavItem(Routes.MORE, "بیشتر", icon = DfIcons.Layers),
            )
            val navBackStack by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStack?.destination?.route
            // Keep global tabs for authenticated market tools without changing
            // behavior of unrelated WorkspaceWeb screens (contracts, imports).
            val isMarketToolsWeb = currentRoute == Routes.WORKSPACE_WEB &&
                navBackStack?.arguments?.getString("webTitle") in
                    setOf("ابزارهای بازار", "مقایسه پیشرفته")
            // Deals are part of the workspace, not a full-screen flow.
            // Keep the *same* global bottom navigation visible on list,
            // finance and deal dossier screens; their local sticky actions
            // will stack ABOVE it through the parent's Scaffold padding.
            val showBottomBar = currentRoute in Routes.mainTabs ||
                isMarketToolsWeb ||
                currentRoute in setOf(
                    Routes.CRM_DEALS,
                    Routes.CRM_DEAL_DETAIL,
                    Routes.CRM_DEALS_FINANCE,
                    Routes.CRM_CONTRACTS,
                    Routes.CRM_CONTRACT_DETAIL,
                    Routes.CRM_CONTRACT_CREATE,
                    Routes.CRM_CONTRACT_WIZARD,
                    Routes.CRM_CONTRACT_HANDOVER,
                    Routes.TOOLS,
                    Routes.TOOL_CALCULATOR,
                )
            val context = LocalContext.current
            val postCallEventHub = remember(context) {
                EntryPointAccessors.fromApplication(context, PostCallEntryPoint::class.java).postCallEventHub()
            }

            LaunchedEffect(pendingPostCallContactId) {
                val id = pendingPostCallContactId ?: return@LaunchedEffect
                if (id > 0L) {
                    navController.navigate(Routes.contactDetail(id))
                    onPostCallContactHandled()
                }
            }

            // Editing forms need the viewport, not a redundant global tab strip above the IME.
            val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                containerColor = DfScreenContainerColor,
                bottomBar = {
                    if (showBottomBar && !keyboardVisible) {
                        DfBottomNavigation(
                            items = bottomItems,
                            selectedRoute = when {
                                currentRoute == Routes.CRM_CONTACTS -> Routes.CRM_CONTACTS
                                currentRoute == Routes.FILING_LISTINGS -> Routes.FILING
                                // CRM deals can be entered from multiple tabs.
                                // Do not highlight the wrong global destination.
                                currentRoute == Routes.CRM_DEALS ||
                                    currentRoute == Routes.CRM_DEAL_DETAIL ||
                                    currentRoute == Routes.CRM_DEALS_FINANCE ||
                                    currentRoute == Routes.CRM_CONTRACTS ||
                                    currentRoute == Routes.CRM_CONTRACT_DETAIL ||
                                    currentRoute == Routes.CRM_CONTRACT_CREATE ||
                                    currentRoute == Routes.CRM_CONTRACT_WIZARD ||
                                    currentRoute == Routes.CRM_CONTRACT_HANDOVER ||
                                    currentRoute == Routes.TOOLS ||
                                    currentRoute == Routes.TOOL_CALCULATOR ||
                                    isMarketToolsWeb -> ""
                                else -> currentRoute ?: Routes.HOME
                            },
                            onItemClick = { route ->
                                val destination = if (route == Routes.CRM_CONTACTS) {
                                    Routes.contacts()
                                } else {
                                    route
                                }
                                navController.navigate(destination) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    }
                },
            ) { padding ->
                ir.divarfiling.mobile.core.design.components.DfScreenBackground(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .consumeWindowInsets(padding),
                ) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = { if (motionAllowed) fadeIn(tween(200)) else EnterTransition.None },
                    exitTransition = { if (motionAllowed) fadeOut(tween(120)) else ExitTransition.None },
                    popEnterTransition = { if (motionAllowed) fadeIn(tween(160)) else EnterTransition.None },
                    popExitTransition = { if (motionAllowed) fadeOut(tween(100)) else ExitTransition.None },
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            onNavigateToday = { navController.navigate(Routes.CRM_TODAY) },
                            onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                            onNavigateContacts = { navController.navigate(Routes.contacts()) },
                            onNavigateFiling = { navController.navigate(Routes.FILING) },
                            onNavigateFilingSearch = { navController.navigate(Routes.globalSearch()) },
                            onNavigateExtract = { navController.navigate(Routes.EXTRACT) },
                            onNavigateCrm = { navController.navigate(Routes.CRM) },
                            onNavigateProperties = { navController.navigate(Routes.CRM_PROPERTIES) },
                            onNavigateRadar = { navController.navigate(Routes.CRM_RADAR) },
                            onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                            onNavigatePostCallSetup = { navController.navigate(Routes.POST_CALL_SETUP) },
                            onNavigateTools = { navController.navigate(Routes.TOOLS) },
                            onNavigateMore = { navController.navigate(Routes.MORE) },
                            onNavigateWebsiteBuilder = { navController.navigate(Routes.WEBSITE_BUILDER) { launchSingleTop = true } },
                            onNavigateTeam = { navController.navigate(Routes.TEAM) },
                            onDatasetClick = { id -> navController.navigate(Routes.listings(id)) },
                            onNotificationDeepLink = { target -> navController.navigateDeepLink(target) },
                            onNavigateSyncConflicts = { navController.navigate(Routes.SYNC_CONFLICTS) },
                        )
                    }
                    composable(Routes.POST_CALL_SETUP) {
                        PostCallSetupScreen(
                            onBack = { navController.popBackStack() },
                            onFinished = {
                                navController.popBackStack()
                            },
                        )
                    }
                    composable(Routes.GLOBAL_SEARCH) {
                        GlobalSearchScreen(
                            onBack = { navController.popBackStack() },
                            onNavigate = { route -> navController.navigate(route) },
                        )
                    }
                    composable(Routes.CRM_PROPERTY_MAP) {
                        CrmPropertyMapScreen(
                            onBack = { navController.popBackStack() },
                            onPropertyClick = { id -> navController.navigate(Routes.propertyDetail(id)) },
                        )
                    }
                    composable(Routes.CRM) {
                        CrmHubScreen(
                            onBack = { navController.popBackStack() },
                            onContacts = { navController.navigate(Routes.contacts()) },
                            onToday = { navController.navigate(Routes.CRM_TODAY) },
                            onDeals = { navController.navigate(Routes.deals()) },
                            onFinance = { navController.navigate(Routes.CRM_DEALS_FINANCE) },
                            onProperties = { navController.navigate(Routes.CRM_PROPERTIES) },
                            onOwners = { navController.navigate(Routes.contacts("مالک")) },
                            onTemplates = { navController.navigate(Routes.TEMPLATES) },
                            onCalendar = { navController.navigate(Routes.CALENDAR) },
                            onAutomation = { navController.navigate(Routes.CRM_AUTOMATION) },
                            onRadar = { navController.navigate(Routes.CRM_RADAR) },
                            onImport = { navController.navigate(Routes.crmImport()) },
                        )
                    }
                    composable(Routes.CRM_IMPORT, arguments = listOf(navArgument("kind") { type = NavType.StringType; defaultValue = "contacts" })) {
                        ir.divarfiling.mobile.feature.crm.imports.CrmImportScreen(
                            onBack = { navController.popBackStack() },
                            onContacts = {
                                val popRoute = if (navController.previousBackStackEntry?.destination?.route == Routes.CRM_CONTACTS) Routes.CRM_CONTACTS else Routes.CRM_IMPORT
                                navController.navigate(Routes.contacts()) { popUpTo(popRoute) { inclusive = true } }
                            },
                            onProperties = {
                                val popRoute = if (navController.previousBackStackEntry?.destination?.route == Routes.CRM_PROPERTIES) Routes.CRM_PROPERTIES else Routes.CRM_IMPORT
                                navController.navigate(Routes.CRM_PROPERTIES) { popUpTo(popRoute) { inclusive = true } }
                            },
                        )
                    }
                    composable(Routes.SYNC_CONFLICTS) {
                        ir.divarfiling.mobile.feature.sync.SyncConflictsScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.CRM_DUPLICATES) {
                        ir.divarfiling.mobile.feature.crm.duplicates.ContactDuplicatesScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.CRM_AUTOMATION) {
                        ir.divarfiling.mobile.feature.crm.automation.AutomationScreen(onBack = { navController.popBackStack() })
                    }
                    composable(
                        route = Routes.CRM_CONTACTS,
                        arguments = listOf(
                            navArgument("customerType") {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                        ),
                    ) { entry ->
                        val ownerFilter = entry.arguments?.getString("customerType").orEmpty()
                        ContactsScreen(
                            onBack = if (ownerFilter.isNotBlank()) {
                                { navController.popBackStack() }
                            } else {
                                null
                            },
                            onContactClick = { id -> navController.navigate(Routes.contactDetail(id)) },
                            onPropertyClick = { id -> navController.navigate(Routes.propertyDetail(id)) },
                            onContactSuggest = { id ->
                                navController.navigate(Routes.contactDetail(id, openMatches = true))
                            },
                            onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                            onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                            onNavigateWebBridge = { url ->
                                navController.navigate(Routes.workspaceWeb(url, "ورود مخاطب"))
                            },
                            onNavigateImport = { navController.navigate(Routes.crmImport("contacts")) },
                            onNavigateDuplicates = { navController.navigate(Routes.CRM_DUPLICATES) },
                            onSmartCommandNavigateToday = { navController.navigate(Routes.CRM_TODAY) },
                            onSmartCommandNavigateProperties = { navController.navigate(Routes.CRM_PROPERTIES) },
                        )
                    }
                    composable(
                        route = Routes.CRM_CONTACT_DETAIL,
                        arguments = listOf(
                            navArgument("contactId") { type = NavType.LongType },
                            navArgument("openMatches") {
                                type = NavType.BoolType
                                defaultValue = false
                            },
                        ),
                    ) {
                        ContactDetailScreen(
                            onBack = { navController.popBackStack() },
                            onDealClick = { id -> navController.navigate(Routes.dealDetail(id)) },
                            onPropertyClick = { id -> navController.navigate(Routes.propertyDetail(id)) },
                            onCreateDeal = { contactId ->
                                navController.navigate(Routes.deals(customerId = contactId, openCreate = true))
                            },
                            onOpenAi = { contactId ->
                                navController.navigate(Routes.ai(contactId = contactId, mode = "draft"))
                            },
                            onOpenAgencySpaceItem = { id ->
                                navController.navigate(Routes.teamSpaceDetail(id))
                            },
                        )
                    }
                    composable(
                        route = Routes.CRM_DEALS,
                        arguments = listOf(
                            navArgument("customerId") {
                                type = NavType.LongType
                                defaultValue = 0L
                            },
                            navArgument("propertyId") {
                                type = NavType.LongType
                                defaultValue = 0L
                            },
                            navArgument("openCreate") {
                                type = NavType.BoolType
                                defaultValue = false
                            },
                        ),
                    ) {
                        DealsScreen(
                            onBack = { navController.popBackStack() },
                            onDealClick = { id -> navController.navigate(Routes.dealDetail(id)) },
                            onNavigateContacts = { navController.navigate(Routes.contacts()) },
                            onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                            onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                            onNavigateFinance = { navController.navigate(Routes.CRM_DEALS_FINANCE) },
                        )
                    }
                    composable(Routes.CRM_DEALS_FINANCE) {
                        DealFinanceDashboardScreen(
                            onBack = { navController.popBackStack() },
                            onDealClick = { id -> navController.navigate(Routes.dealDetail(id)) },
                        )
                    }
                    composable(
                        route = Routes.CRM_DEAL_DETAIL,
                        arguments = listOf(navArgument("dealId") { type = NavType.LongType }),
                    ) {
                        DealDetailScreen(
                            onBack = { navController.popBackStack() },
                            onContactClick = { id -> navController.navigate(Routes.contactDetail(id)) },
                            onPropertyClick = { id -> navController.navigate(Routes.propertyDetail(id)) },
                            onNavigateWebBridge = { url ->
                                navController.navigate(Routes.workspaceWeb(url, "قرارداد"))
                            },
                            onOpenContractDetail = { contractId ->
                                navController.navigate(Routes.contractDetail(contractId))
                            },
                            onOpenContractWizard = { contractId ->
                                navController.navigate(Routes.contractWizard(contractId)) { launchSingleTop = true }
                            },
                        )
                    }
                    composable(Routes.CRM_CONTRACTS) {
                        ContractsHomeScreen(
                            onBack = { navController.popBackStack() },
                            onContractClick = { id -> navController.navigate(Routes.contractDetail(id)) },
                            onContinueWizard = { id -> navController.navigate(Routes.contractWizard(id)) { launchSingleTop = true } },
                            onCreateContract = { navController.navigate(Routes.contractCreate()) },
                            onNavigatePlans = { navController.navigate(Routes.PLANS) },
                        )
                    }
                    composable(
                        route = Routes.CRM_CONTRACT_CREATE,
                        arguments = listOf(
                            navArgument("dealId") {
                                type = NavType.LongType
                                defaultValue = 0L
                            },
                        ),
                    ) {
                        ContractCreateScreen(
                            onBack = { navController.popBackStack() },
                            onCreatedNavigateWizard = { id ->
                                navController.navigate(Routes.contractWizard(id)) {
                                    popUpTo(Routes.CRM_CONTRACT_CREATE) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            onNavigateWebBridge = { url -> navController.navigate(Routes.workspaceWeb(url, "قرارداد")) },
                        )
                    }
                    composable(
                        route = Routes.CRM_CONTRACT_DETAIL,
                        arguments = listOf(navArgument("contractId") { type = NavType.LongType }),
                    ) { entry ->
                        val refreshFlow = entry.savedStateHandle.getStateFlow("refresh_contract", false)
                        val hybridRefresh by refreshFlow.collectAsStateWithLifecycle()
                        ContractDetailScreen(
                            onBack = { navController.popBackStack() },
                            onNavigateWebBridge = { url -> navController.navigate(Routes.workspaceWeb(url, "قرارداد")) },
                            onNavigateWizard = { id -> navController.navigate(Routes.contractWizard(id)) { launchSingleTop = true } },
                            onNavigateHandover = { cId, hoId ->
                                navController.navigate(Routes.contractHandover(cId, hoId))
                            },
                            onOpenHandoverPdf = { cId, hoId ->
                                navController.navigate(Routes.contractPdf(cId, "صورت‌جلسه تحویل", hoId))
                            },
                            onOpenPdf = { id, title -> navController.navigate(Routes.contractPdf(id, title)) },
                            onNavigateDeal = { dealId -> navController.navigate(Routes.dealDetail(dealId)) },
                            hybridRefreshPending = hybridRefresh,
                            onHybridRefreshConsumed = { entry.savedStateHandle["refresh_contract"] = false },
                        )
                    }
                    composable(
                        route = Routes.CRM_CONTRACT_HANDOVER,
                        arguments = listOf(
                            navArgument("contractId") { type = NavType.LongType },
                            navArgument("handoverId") { type = NavType.LongType },
                        ),
                    ) {
                        ContractHandoverWizardScreen(
                            onBack = { navController.popBackStack() },
                            onFinished = { navController.popBackStack() },
                            onOpenPdf = { cId, hoId ->
                                navController.navigate(Routes.contractPdf(cId, "صورت‌جلسه تحویل", hoId))
                            },
                        )
                    }
                    composable(
                        route = Routes.CRM_CONTRACT_WIZARD,
                        arguments = listOf(navArgument("contractId") { type = NavType.LongType }),
                    ) { entry ->
                        ContractWizardScreen(
                            onBack = { navController.popBackStack() },
                            onNavigateWebBridge = { url ->
                                navController.navigate(Routes.workspaceWeb(url, "قرارداد"))
                            },
                            onOpenPdf = { id, title -> navController.navigate(Routes.contractPdf(id, title)) },
                            onFinished = {
                                val contractId = entry.arguments?.getLong("contractId") ?: 0L
                                val previous = navController.previousBackStackEntry
                                previous?.savedStateHandle?.set("refresh_contract", true)
                                if (contractId > 0L && previous?.destination?.route == Routes.CRM_CONTRACT_DETAIL &&
                                    previous?.arguments?.getLong("contractId") == contractId) {
                                    navController.popBackStack()
                                } else if (contractId > 0L) {
                                    navController.navigate(Routes.contractDetail(contractId)) {
                                        popUpTo(Routes.CRM_CONTRACT_WIZARD) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                } else {
                                    navController.popBackStack()
                                }
                            },
                        )
                    }
                    composable(
                        route = Routes.CRM_CONTRACT_PDF,
                        arguments = listOf(
                            navArgument("contractId") { type = NavType.LongType },
                            navArgument("title") {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                            navArgument("handoverId") {
                                type = NavType.LongType
                                defaultValue = 0L
                            },
                        ),
                    ) {
                        ContractPdfScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.WEBSITE_BUILDER) {
                        ir.divarfiling.mobile.feature.websitebuilder.WebsiteBuilderScreen(
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(
                        route = Routes.WORKSPACE_WEB,
                        arguments = listOf(
                            navArgument("bridgeUrl") { type = NavType.StringType },
                            navArgument("webTitle") {
                                type = NavType.StringType
                                defaultValue = "میزکار"
                            },
                        ),
                    ) { entry ->
                        val bridgeUrl = entry.arguments?.getString("bridgeUrl").orEmpty()
                        val webTitle = entry.arguments?.getString("webTitle").orEmpty()
                        WorkspaceWebScreen(
                            bridgeUrl = bridgeUrl,
                            title = webTitle.ifBlank { "میزکار" },
                            onBack = { navController.popBackStack() },
                            onFinished = {
                                navController.previousBackStackEntry?.savedStateHandle?.set("refresh_contract", true)
                                navController.popBackStack()
                            },
                        )
                    }
                    composable(Routes.MARKETPLACE_STOREFRONT, arguments = listOf(navArgument("kind") { type = NavType.StringType })) {
                        ir.divarfiling.mobile.feature.marketplace.StorefrontScreen(
                            onBack = { navController.popBackStack() },
                            onProperty = { id -> navController.navigate(Routes.propertyDetail(id)) },
                            onContact = { id -> navController.navigate(Routes.contactDetail(id)) },
                        )
                    }
                    composable(Routes.MARKETPLACE_LEADS, arguments = listOf(navArgument("propertyId") { type = NavType.LongType }, navArgument("matches") { type = NavType.BoolType; defaultValue = false })) {
                        ir.divarfiling.mobile.feature.marketplace.MarketplaceLeadScreen(
                            onBack = { navController.popBackStack() },
                            onProperty = { id -> navController.navigate(Routes.propertyDetail(id)) },
                            onContact = { id -> navController.navigate(Routes.contactDetail(id)) },
                        )
                    }
                    composable(Routes.MARKETPLACE_PUBLISHER) {
                        ir.divarfiling.mobile.feature.marketplace.MarketplacePublisherScreen(
                            onStorefront = { navController.navigate(Routes.marketplaceStorefront()) },
                            onLeads = { navController.navigate(Routes.marketplaceLeads()) },
                            onBack = { navController.popBackStack() },
                            onProperty = { id -> navController.navigate(Routes.propertyDetail(id)) },
                        )
                    }
                    composable(Routes.CRM_RADAR) {
                        MatchRadarScreen(
                            onBack = { navController.popBackStack() },
                            onContact = { id -> navController.navigate(Routes.contactDetail(id, openMatches = true)) },
                        )
                    }
                    composable(
                        route = "crm/radar/property/{propertyId}",
                        arguments = listOf(navArgument("propertyId") { type = NavType.LongType }),
                    ) { entry ->
                        MatchRadarScreen(
                            onBack = { navController.popBackStack() },
                            onContact = { id -> navController.navigate(Routes.contactDetail(id, openMatches = true)) },
                            initialPropertyId = entry.arguments?.getLong("propertyId"),
                        )
                    }
                    composable(Routes.CRM_PROPERTIES) {
                        PropertiesScreen(
                            onNavigateImport = { navController.navigate(Routes.crmImport("properties")) },
                            onNavigateMarketplace = { navController.navigate(Routes.MARKETPLACE_PUBLISHER) },
                            onBack = { navController.popBackStack() },
                            onPropertyClick = { id -> navController.navigate(Routes.propertyDetail(id)) },
                            onContactClick = { id -> navController.navigate(Routes.contactDetail(id)) },
                            onPropertyDuplicated = { id ->
                                navController.navigate(Routes.propertyDetail(id, openEdit = true))
                            },
                            onNavigateMap = { navController.navigate(Routes.crmPropertyMap()) },
                            onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                            onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                            onSmartCommandNavigateToday = { navController.navigate(Routes.CRM_TODAY) },
                            onSmartCommandNavigateContacts = { navController.navigate(Routes.contacts()) },
                        )
                    }
                    composable(
                        route = Routes.CRM_PROPERTY_DETAIL,
                        arguments = listOf(
                            navArgument("propertyId") { type = NavType.LongType },
                            navArgument("openEdit") {
                                type = NavType.BoolType
                                defaultValue = false
                            },
                        ),
                    ) {
                        PropertyDetailScreen(
                            onReverseRadar = { id -> navController.navigate("crm/radar/property/$id") },
                            onMarketplaceLeads = { id -> navController.navigate(Routes.marketplaceLeads(id)) },
                            onBack = { navController.popBackStack() },
                            onContactClick = { id -> navController.navigate(Routes.contactDetail(id)) },
                            onOpenContentStudio = { id ->
                                navController.navigate(Routes.propertyContentStudio(id))
                            },
                            onOpenAgencySpaceItem = { id ->
                                navController.navigate(Routes.teamSpaceDetail(id))
                            },
                            onCreateDeal = { customerId, propertyId ->
                                navController.navigate(
                                    Routes.deals(
                                        customerId = customerId,
                                        propertyId = propertyId,
                                        openCreate = true,
                                    ),
                                )
                            },
                            onDuplicated = { newId ->
                                navController.navigate(Routes.propertyDetail(newId, openEdit = true)) {
                                    val current = navController.currentBackStackEntry?.destination?.id
                                    if (current != null) {
                                        popUpTo(current) { inclusive = true }
                                    }
                                }
                            },
                        )
                    }
                    composable(
                        route = Routes.CRM_PROPERTY_CONTENT_STUDIO,
                        arguments = listOf(
                            navArgument("propertyId") { type = NavType.LongType },
                        ),
                    ) {
                        ContentStudioScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.CRM_TODAY) {
                        TodayScreen(
                            onBack = null,
                            onContactClick = { id -> navController.navigate(Routes.contactDetail(id)) },
                            onPropertyClick = { id -> navController.navigate(Routes.propertyDetail(id)) },
                            onSmartCommandNavigateContacts = { navController.navigate(Routes.contacts()) },
                            onSmartCommandNavigateProperties = { navController.navigate(Routes.CRM_PROPERTIES) },
                        )
                    }
                    composable(Routes.FILING) {
                        DatasetsScreen(
                            onDatasetClick = { id -> navController.navigate(Routes.listings(id)) },
                            onGlobalSearch = { query -> navController.navigate(if(query.isBlank()) Routes.globalSearch() else Routes.filingSearch(query)) },
                            onMultiDatasetBrowse = { ids, map -> navController.navigate(Routes.multiDatasetBrowse(ids, map)) },
                            onDatasetInsights = { id -> navController.navigate(Routes.datasetInsights(id)) },
                            onDatasetMap = { id -> navController.navigate(Routes.datasetMap(id)) },
                            onNavigateExtract = { navController.navigate(Routes.EXTRACT) },
                            onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                            onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                        )
                    }
                    composable(
                        route = Routes.FILING_SEARCH,
                        arguments = listOf(
                            navArgument("query") {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                            navArgument("datasetIds") { type = NavType.StringType; defaultValue = "" },
                            navArgument("map") { type = NavType.BoolType; defaultValue = false },
                        ),
                    ) { entry ->
                        val query = entry.arguments?.getString("query").orEmpty()
                        FilingSearchScreen(
                            initialQuery = query,
                            initialDatasetIds = entry.arguments?.getString("datasetIds").orEmpty(),
                            initialMap = entry.arguments?.getBoolean("map") ?: false,
                            onBack = { navController.popBackStack() },
                            onListingClick = { token -> navController.navigate(Routes.listingDetail(token)) },
                        )
                    }
                    composable(Routes.FILING_RETENTION_WARNINGS) {
                        FilingSearchScreen(
                            initialRetentionWarning = true,
                            onBack = { navController.popBackStack() },
                            onListingClick = { token -> navController.navigate(Routes.listingDetail(token)) },
                        )
                    }
                    composable(
                        route = Routes.FILING_LISTINGS,
                        arguments = listOf(navArgument("datasetId") { type = NavType.StringType }),
                    ) { entry ->
                        val id = entry.arguments?.getString("datasetId") ?: return@composable
                        ListingsScreen(
                            datasetId = id,
                            onBack = { navController.popBackStack() },
                            onListingClick = { token -> navController.navigate(Routes.listingDetail(token)) },
                            onInsights = { navController.navigate(Routes.datasetInsights(id)) { launchSingleTop = true } },
                            onMap = { navController.navigate(Routes.datasetMap(id)) { launchSingleTop = true } },
                        )
                    }
                    composable(
                        route = Routes.FILING_LISTING_DETAIL,
                        arguments = listOf(navArgument("token") { type = NavType.StringType }),
                    ) {
                        ListingDetailScreen(
                            onBack = { navController.popBackStack() },
                            onOpenCreatedProperty = { id -> navController.navigate(Routes.propertyDetail(id)) },
                            onOpenAi = { token ->
                                navController.navigate(
                                    Routes.ai(listingToken = token, mode = "summarize"),
                                )
                            },
                            onOpenContact = { contactId ->
                                navController.navigate(Routes.contactDetail(contactId))
                            },
                        )
                    }
                    composable(
                        route = Routes.FILING_INSIGHTS,
                        arguments = listOf(navArgument("datasetId") { type = NavType.StringType },
                            navArgument("mapHandoff") { type = NavType.StringType; nullable = true; defaultValue = null }),
                    ) { entry ->
                        val id = entry.arguments?.getString("datasetId") ?: return@composable
                        DatasetInsightsScreen(
                            onBack = { navController.popBackStack() },
                            onListingClick = { token -> navController.navigate(Routes.listingDetail(token)) },
                            onListings = { navController.openDatasetWorkspace(id, Routes.listings(id)) },
                            onMap = { navController.openDatasetWorkspace(id, Routes.datasetMap(id)) },
                        )
                    }
                    composable(
                        route = Routes.FILING_MAP,
                        arguments = listOf(navArgument("datasetId") { type = NavType.StringType }),
                    ) { entry ->
                        val id = entry.arguments?.getString("datasetId") ?: return@composable
                        DatasetMapScreen(
                            onBack = { navController.popBackStack() },
                            onListingClick = { token -> navController.navigate(Routes.listingDetail(token)) },
                            onListings = { navController.openDatasetWorkspace(id, Routes.listings(id)) },
                            onInsights = { navController.openDatasetWorkspace(id, Routes.datasetInsights(id)) },
                            onAnalysisHandoff = { payload -> navController.navigate(Routes.datasetInsights(id,payload)) },
                        )
                    }
                    composable(Routes.EXTRACT) {
                        ExtractScreen(
                            onViewDataset = { id ->
                                navController.navigate(Routes.listings(id))
                            },
                            onOpenSchedules = { navController.navigate(Routes.EXTRACT_SCHEDULES) },
                            onBack = { navController.popBackStack() },
                            onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                            onMenuClick = { navController.navigate(Routes.SETTINGS) },
                            onNavigatePlans = { navController.navigate(Routes.PLANS) },
                        )
                    }
                    composable(Routes.EXTRACT_SCHEDULES) {
                        ExtractSchedulesScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            onLoggedOut = { isLoggedIn = false },
                            onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                            onNavigateTools = { navController.navigate(Routes.TOOLS) },
                            onNavigateSupport = { navController.navigate(Routes.SUPPORT) },
                            onNavigateInstallHelp = { navController.navigate(Routes.SETTINGS_INSTALL_HELP) },
                            onNavigatePlans = { navController.navigate(Routes.PLANS) },
                            onNavigatePostCallSetup = { navController.navigate(Routes.POST_CALL_SETUP) },
                        )
                    }
                    composable(Routes.PLANS) {
                        PlansScreen(
                            onBack = { navController.popBackStack() },
                            onStartUsing = {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                    composable(Routes.SETTINGS_INSTALL_HELP) {
                        InstallHelpScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.MORE) {
                        MoreHubScreen(
                            onNavigateTools = { navController.navigate(Routes.TOOLS) },
                            onNavigateExtract = { navController.navigate(Routes.EXTRACT) },
                            onNavigateFilingSearch = { navController.navigate(Routes.globalSearch()) },
                            onNavigateTemplates = { navController.navigate(Routes.TEMPLATES) },
                            onNavigateCalendar = { navController.navigate(Routes.CALENDAR) },
                            onNavigateAi = { navController.navigate(Routes.ai()) },
                            onNavigateCloudExtract = { navController.navigate(Routes.CLOUD_EXTRACT) },
                            onNavigateTeam = { navController.navigate(Routes.TEAM) },
                            onNavigateSupport = { navController.navigate(Routes.SUPPORT) },
                            onNavigateInstallHelp = { navController.navigate(Routes.SETTINGS_INSTALL_HELP) },
                            onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                            onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                            onNavigateDeals = { navController.navigate(Routes.deals()) },
                            onNavigateContracts = { navController.navigate(Routes.CRM_CONTRACTS) },
                            onNavigateProperties = { navController.navigate(Routes.CRM_PROPERTIES) },
                            onNavigateCrm = { navController.navigate(Routes.CRM) },
                            onNavigatePlans = { navController.navigate(Routes.PLANS) },
                            onNavigateForum = { navController.navigate(Routes.FORUM) },
                            onNavigateWebsiteBuilder = { navController.navigate(Routes.WEBSITE_BUILDER) { launchSingleTop = true } },
                            onLoggedOut = { isLoggedIn = false },
                        )
                    }
                    composable(Routes.FORUM) {
                        ForumScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.TEAM) {
                        TeamHubScreen(
                            onBack = { navController.popBackStack() },
                            onOpenMessages = { navController.navigate(Routes.TEAM_MESSAGES) },
                            onOpenMembers = { navController.navigate(Routes.TEAM_MEMBERS) },
                            onOpenAnnouncements = { navController.navigate(Routes.TEAM_ANNOUNCEMENTS) },
                            onOpenInbox = { navController.navigate(Routes.TEAM_INBOX) },
                            onOpenPerformance = { navController.navigate(Routes.TEAM_PERFORMANCE) },
                            onOpenSeats = { navController.navigate(Routes.TEAM_SEATS) },
                            onOpenAdvanced = { navController.navigate(Routes.TEAM_ADVANCED) },
                            onOpenActivity = { navController.navigate(Routes.TEAM_ACTIVITY) },
                            onOpenAgencyContracts = { navController.navigate(Routes.TEAM_CONTRACTS) },
                            onOpenAgencySpace = { navController.navigate(Routes.TEAM_SPACE) },
                            onNavigateWebBridge = { url ->
                                navController.navigate(Routes.workspaceWeb(url, "میزکار تیم"))
                            },
                        )
                    }
                    composable(Routes.TEAM_MESSAGES) {
                        TeamMessagesScreen(
                            onBack = { navController.popBackStack() },
                            onOpenThread = { id -> navController.navigate(Routes.teamThread(id)) },
                        )
                    }
                    composable(
                        route = Routes.TEAM_THREAD,
                        arguments = listOf(navArgument("threadId") { type = NavType.LongType }),
                    ) {
                        TeamThreadDetailScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.TEAM_MEMBERS) {
                        TeamMembersScreen(
                            onBack = { navController.popBackStack() },
                            onAdvisorClick = { id -> navController.navigate(Routes.teamAdvisor(id)) },
                        )
                    }
                    composable(
                        route = Routes.TEAM_ADVISOR,
                        arguments = listOf(navArgument("memberId") { type = NavType.LongType }),
                    ) {
                        val memberId = it.arguments?.getLong("memberId") ?: 0L
                        AgencyAdvisorDetailScreen(
                            memberId = memberId,
                            onBack = { navController.popBackStack() },
                            onOpenPerformance = { navController.navigate(Routes.TEAM_PERFORMANCE) },
                            onOpenSeats = { navController.navigate(Routes.TEAM_SEATS) },
                            onOpenContact = { id -> navController.navigate(Routes.contactDetail(id)) },
                            onOpenProperty = { id -> navController.navigate(Routes.propertyDetail(id)) },
                            onOpenDeal = { id -> navController.navigate(Routes.dealDetail(id)) },
                            onOpenContract = { id -> navController.navigate(Routes.contractDetail(id)) },
                            onOpenListing = { token -> navController.navigate(Routes.listingDetail(token)) },
                        )
                    }
                    composable(Routes.TEAM_PERFORMANCE) {
                        AgencyPerformanceScreen(
                            onBack = { navController.popBackStack() },
                            onAdvisorClick = { id -> navController.navigate(Routes.teamAdvisor(id)) },
                        )
                    }
                    composable(Routes.TEAM_SEATS) {
                        AgencySeatsScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.TEAM_ACTIVITY) {
                        AgencyActivityScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.TEAM_CONTRACTS) {
                        AgencyContractsScreen(
                            onBack = { navController.popBackStack() },
                            onContractClick = { id -> navController.navigate(Routes.contractDetail(id)) },
                            onContinueWizard = { id -> navController.navigate(Routes.contractWizard(id)) { launchSingleTop = true } },
                        )
                    }
                    composable(Routes.TEAM_PROFILE) {
                        AgencyProfileScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.TEAM_AUDIT) {
                        AgencyAuditScreen(onBack = { navController.popBackStack() })
                    }
                    composable(
                        route = Routes.TEAM_INVITE,
                        arguments = listOf(navArgument("token") { type = NavType.StringType }),
                    ) {
                        val token = it.arguments?.getString("token").orEmpty()
                        AgencyInviteAcceptScreen(
                            token = token,
                            onBack = { navController.popBackStack() },
                            onAccepted = {
                                navController.navigate(Routes.TEAM) {
                                    popUpTo(Routes.TEAM_INVITE) { inclusive = true }
                                }
                            },
                        )
                    }
                    composable(Routes.TEAM_ADVANCED) {
                        AgencyAdvancedSettingsScreen(
                            onBack = { navController.popBackStack() },
                            onOpenActivity = { navController.navigate(Routes.TEAM_ACTIVITY) },
                            onOpenProfile = { navController.navigate(Routes.TEAM_PROFILE) },
                            onOpenStorefront = { navController.navigate(Routes.marketplaceStorefront("agency")) },
                            onOpenAudit = { navController.navigate(Routes.TEAM_AUDIT) },
                            onOpenBridge = { url ->
                                navController.navigate(Routes.workspaceWeb(url, "تنظیمات پیشرفته"))
                            },
                        )
                    }
                    composable(Routes.TEAM_ANNOUNCEMENTS) {
                        TeamAnnouncementsScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.TEAM_INBOX) {
                        TeamInboxScreen(
                            onBack = { navController.popBackStack() },
                            onOpenContact = { id -> navController.navigate(Routes.contactDetail(id)) },
                        )
                    }
                    composable(Routes.TEAM_SMART_ALERTS) {
                        ir.divarfiling.mobile.feature.team.AgencySmartAlertsSheet(
                            onClose = { navController.popBackStack() },
                            onOpen = { alert ->
                                when (alert.target) {
                                    "match", "urgent", "collaboration" -> navController.navigate(Routes.teamSpaceBrowse())
                                    else -> alert.itemId?.let { navController.navigate(Routes.teamSpaceDetail(it)) }
                                }
                            },
                        )
                    }
                    composable(Routes.TEAM_SPACE) {
                        AgencySpaceHubScreen(
                            onBack = { navController.popBackStack() },
                            onOpenBrowse = { tab ->
                                navController.navigate(Routes.teamSpaceBrowse(tab))
                            },
                        )
                    }
                    composable(
                        route = Routes.TEAM_SPACE_BROWSE,
                        arguments = listOf(
                            navArgument("tab") {
                                type = NavType.StringType
                                defaultValue = AgencySpaceTab.ALL
                            },
                        ),
                    ) {
                        AgencySpaceListScreen(
                            onBack = { navController.popBackStack() },
                            onOpenItem = { id -> navController.navigate(Routes.teamSpaceDetail(id)) },
                            onOpenCopiedTarget = { kind, targetId ->
                                when (kind) {
                                    "property" -> navController.navigate(Routes.propertyDetail(targetId))
                                    "customer" -> navController.navigate(Routes.contactDetail(targetId))
                                }
                            },
                        )
                    }
                    composable(
                        route = Routes.TEAM_SPACE_DETAIL,
                        arguments = listOf(navArgument("itemId") { type = NavType.LongType }),
                    ) {
                        val spaceItemId = it.arguments?.getLong("itemId") ?: 0L
                        AgencySpaceDetailScreen(
                            itemId = spaceItemId,
                            onBack = { navController.popBackStack() },
                            onOpenCopiedTarget = { kind, targetId ->
                                when (kind) {
                                    "property" -> navController.navigate(Routes.propertyDetail(targetId))
                                    "customer" -> navController.navigate(Routes.contactDetail(targetId))
                                }
                            },
                        )
                    }
                    composable(Routes.TEMPLATES) {
                        MessageTemplatesScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.CALENDAR) {
                        CrmCalendarScreen(
                            onBack = { navController.popBackStack() },
                            onOpenContact = { id -> navController.navigate(Routes.contactDetail(id)) },
                        )
                    }
                    composable(
                        route = Routes.AI,
                        arguments = listOf(
                            navArgument("contactId") {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                            navArgument("listingToken") {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                            navArgument("mode") {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                        ),
                    ) {
                        AiAssistantScreen(
                            onBack = { navController.popBackStack() },
                            onNavigateContact = { id -> navController.navigate(Routes.contactDetail(id)) },
                            onNavigateProperty = { id ->
                                navController.navigate(Routes.propertyDetail(id))
                            },
                            onNavigateToday = { navController.navigate(Routes.CRM_TODAY) },
                        )
                    }
                    composable(Routes.SUPPORT) {
                        SupportTicketsScreen(
                            onBack = { navController.popBackStack() },
                            onOpenTicket = { id -> navController.navigate(Routes.supportDetail(id)) },
                        )
                    }
                    composable(
                        route = Routes.SUPPORT_DETAIL,
                        arguments = listOf(navArgument("ticketId") { type = NavType.LongType }),
                    ) {
                        SupportTicketDetailScreen(onBack = { navController.popBackStack() })
                    }
                    composable(Routes.CLOUD_EXTRACT) {
                        CloudExtractScreen(
                            onBack = { navController.popBackStack() },
                            onOpenDataset = { id -> navController.navigate(Routes.listings(id)) },
                        )
                    }
                    composable(Routes.NOTIFICATIONS) {
                        NotificationsScreen(
                            onBack = { navController.popBackStack() },
                            onDeepLink = { target -> navController.navigateDeepLink(target) },
                        )
                    }
                    composable(Routes.TOOLS) {
                        ToolsScreen(
                            onBack = { navController.popBackStack() },
                            onNavigateNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                            onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                            onToolClick = { toolId ->
                                navController.navigate(Routes.toolCalculator(toolId.key))
                            },
                            onWebBridge = { bridgeUrl ->
                                navController.navigate(Routes.workspaceWeb(bridgeUrl, "ابزارهای بازار"))
                            },
                        )
                    }
                    composable(
                        route = Routes.TOOL_CALCULATOR,
                        arguments = listOf(navArgument("toolId") { type = NavType.StringType }),
                    ) { entry ->
                        val key = entry.arguments?.getString("toolId").orEmpty()
                        val toolId = smartToolIdFromKey(key)
                        if (toolId != null) {
                            if (toolId == SmartToolId.NearbyAccess) {
                                ir.divarfiling.mobile.feature.tools.GeoToolsScreen(onBack = { navController.popBackStack() })
                            } else if (toolId == SmartToolId.Compare) {
                                val toolsViewModel: ToolsViewModel = hiltViewModel()
                                val toolState by toolsViewModel.uiState.collectAsStateWithLifecycle()
                                LaunchedEffect(toolState.marketBridgeUrl) {
                                    toolState.marketBridgeUrl?.let { url ->
                                        toolsViewModel.consumeMarketToolNavigation()
                                        navController.navigate(
                                            Routes.workspaceWeb(url, "مقایسه پیشرفته")
                                        )
                                    }
                                }
                                SmartToolCalculatorScreen(
                                    toolId = toolId,
                                    onBack = { navController.popBackStack() },
                                    onAdvancedCompare = toolsViewModel::openAdvancedCompare,
                                    advancedCompareLoading = toolState.isOpeningMarketTool,
                                    advancedCompareError = toolState.marketToolError,
                                )
                            } else {
                                SmartToolCalculatorScreen(
                                    toolId = toolId,
                                    onBack = { navController.popBackStack() },
                                )
                            }
                        }
                    }
                }
                    PostCallInAppOverlay(
                        eventHub = postCallEventHub,
                        onOpenContact = { contactId ->
                            navController.navigate(Routes.contactDetail(contactId))
                            postCallEventHub.dismiss()
                        },
                    )
                }
            }
        }
    }
}

/** Keep the existing listings entry (and its ViewModel) when switching siblings.
 * Direct links without a listings entry replace their current sibling instead. */
private fun NavHostController.openDatasetWorkspace(datasetId: String, target: String) {
    val listings = Routes.listings(datasetId)
    val hasListings = runCatching { getBackStackEntry(listings) }.isSuccess
    if (hasListings) {
        popBackStack(listings, inclusive = false)
        if (target == listings) return
    } else {
        val current = currentBackStackEntry?.destination?.route
        if (current == Routes.FILING_INSIGHTS || current == Routes.FILING_MAP) {
            navigate(target) {
                popUpTo(current) { inclusive = true }
                launchSingleTop = true
            }
            return
        }
    }
    navigate(target) { launchSingleTop = true }
}
