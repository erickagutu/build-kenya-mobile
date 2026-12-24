package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppConstants
import com.example.data.CategoryId
import com.example.data.UiState
import com.example.ui.components.BuildKenyaTopBar
import com.example.ui.components.CategoryDrawerContent
import com.example.ui.components.WhatsAppFab
import com.example.ui.screens.AboutContactScreen
import com.example.ui.screens.BulkQuoteScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.BuildKenyaColors
import com.example.ui.util.openWhatsApp
import com.example.viewmodel.BuildKenyaViewModel
import kotlinx.coroutines.launch

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val SHOP = "shop"
    const val QUOTE = "quote"
    const val CONTACT = "contact"
    const val CART = "cart"
    const val PRODUCT_DETAIL = "product/{productId}"

    fun productDetail(productId: String) = "product/$productId"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavTabs = listOf(
    BottomNavTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(Routes.SHOP, "Shop", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    BottomNavTab(Routes.QUOTE, "Quote", Icons.Filled.RequestQuote, Icons.Outlined.RequestQuote),
    BottomNavTab(Routes.CONTACT, "Contact", Icons.Filled.Call, Icons.Outlined.Call)
)

@Composable
fun BuildKenyaApp(
    viewModel: BuildKenyaViewModel = viewModel()
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val shopFilters by viewModel.shopFilters.collectAsStateWithLifecycle()
    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val quoteForm by viewModel.quoteForm.collectAsStateWithLifecycle()
    val enquiryForm by viewModel.enquiryForm.collectAsStateWithLifecycle()

    var autoFocusSearch by remember { mutableStateOf(false) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isMainTabRoute = currentRoute in bottomNavTabs.map { it.route }

    val categories = (catalogState as? UiState.Success)?.data?.categories.orEmpty()
    val productCounts = remember(allProducts) {
        CategoryId.entries.associateWith { cat -> allProducts.count { it.categoryId == cat } }
    }

    fun showSnack(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isMainTabRoute,
        drawerContent = {
            CategoryDrawerContent(
                categories = categories,
                productCounts = productCounts,
                selectedCategory = shopFilters.selectedCategories.singleOrNull(),
                onAllProductsClick = {
                    scope.launch { drawerState.close() }
                    viewModel.resetShopFilters()
                    navigateToTab(Routes.SHOP)
                },
                onCategoryClick = { catId ->
                    scope.launch { drawerState.close() }
                    viewModel.setSingleCategoryFilter(catId)
                    navigateToTab(Routes.SHOP)
                },
                onQuoteClick = {
                    scope.launch { drawerState.close() }
                    navigateToTab(Routes.QUOTE)
                },
                onWhatsAppClick = {
                    scope.launch { drawerState.close() }
                    openWhatsApp(context)
                }
            )
        }
    ) {
        Scaffold(
            containerColor = BuildKenyaColors.LightGrey,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (isMainTabRoute) {
                    BuildKenyaTopBar(
                        cartCount = cartState.lineCount,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onLogoClick = { navigateToTab(Routes.HOME) },
                        onSearchClick = {
                            autoFocusSearch = true
                            navigateToTab(Routes.SHOP)
                        },
                        onCartClick = { navController.navigate(Routes.CART) }
                    )
                }
            },
            bottomBar = {
                if (isMainTabRoute) {
                    BuildKenyaBottomBar(
                        currentRoute = currentRoute,
                        onTabSelected = { route -> navigateToTab(route) }
                    )
                }
            },
            floatingActionButton = {
                if (isMainTabRoute) {
                    WhatsAppFab(onClick = { openWhatsApp(context) })
                }
            }
        ) { innerPadding: PaddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                BuildKenyaNavHost(
                    navController = navController,
                    catalogState = catalogState,
                    filteredProducts = filteredProducts,
                    allProducts = allProducts,
                    shopFilters = shopFilters,
                    cartState = cartState,
                    quoteForm = quoteForm,
                    enquiryForm = enquiryForm,
                    autoFocusSearch = autoFocusSearch,
                    onConsumeAutoFocus = { autoFocusSearch = false },
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onNavigateTab = ::navigateToTab,
                    onShowSnack = ::showSnack,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun BuildKenyaNavHost(
    navController: NavHostController,
    catalogState: UiState<com.example.data.CatalogData>,
    filteredProducts: List<com.example.data.Product>,
    allProducts: List<com.example.data.Product>,
    shopFilters: com.example.data.ShopFilters,
    cartState: com.example.viewmodel.CartUiState,
    quoteForm: com.example.viewmodel.QuoteFormState,
    enquiryForm: com.example.viewmodel.EnquiryFormState,
    autoFocusSearch: Boolean,
    onConsumeAutoFocus: () -> Unit,
    onOpenDrawer: () -> Unit,
    onNavigateTab: (String) -> Unit,
    onShowSnack: (String) -> Unit,
    viewModel: BuildKenyaViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                catalogState = catalogState,
                onRetry = { offlineBypass ->
                    viewModel.loadCatalog(forceOfflineCheck = !offlineBypass)
                },
                onCategoryClick = { catId ->
                    viewModel.setSingleCategoryFilter(catId)
                    onNavigateTab(Routes.SHOP)
                },
                onViewAllCategories = onOpenDrawer,
                onBrandClick = { brandId ->
                    viewModel.setSingleBrandFilter(brandId)
                    onNavigateTab(Routes.SHOP)
                },
                onProductClick = { product ->
                    navController.navigate(Routes.productDetail(product.id))
                },
                onAddToCart = { product ->
                    viewModel.addToCart(product, 1)
                    onShowSnack("Added ${product.name} to cart")
                },
                onShopAllClick = {
                    viewModel.resetShopFilters()
                    onNavigateTab(Routes.SHOP)
                },
                onSearchClick = {
                    onNavigateTab(Routes.SHOP)
                },
                onQuoteClick = { onNavigateTab(Routes.QUOTE) },
                onContactClick = { onNavigateTab(Routes.CONTACT) },
                onCartClick = { navController.navigate(Routes.CART) }
            )
        }

        composable(Routes.SHOP) {
            ShopScreen(
                catalogState = catalogState,
                filteredProducts = filteredProducts,
                filters = shopFilters,
                autoFocusSearch = autoFocusSearch,
                onConsumeAutoFocus = onConsumeAutoFocus,
                onRetry = { offlineBypass ->
                    viewModel.loadCatalog(forceOfflineCheck = !offlineBypass)
                },
                onSearchChange = viewModel::updateSearchQuery,
                onCategoryChipClick = viewModel::setSingleCategoryFilter,
                onSortChange = viewModel::updateSortOption,
                onApplyFilters = viewModel::applyModalFilters,
                onToggleBrandChip = viewModel::toggleBrandFilter,
                onResetFilters = viewModel::resetShopFilters,
                onProductClick = { product ->
                    navController.navigate(Routes.productDetail(product.id))
                },
                onAddToCart = { product ->
                    viewModel.addToCart(product, 1)
                    onShowSnack("Added ${product.name} to cart")
                }
            )
        }

        composable(Routes.QUOTE) {
            BulkQuoteScreen(
                formState = quoteForm,
                catalogProducts = allProducts,
                onFieldChange = viewModel::updateQuoteField,
                onAddItem = viewModel::addQuoteLineItem,
                onRemoveItem = viewModel::removeQuoteLineItem,
                onUpdateItem = viewModel::updateQuoteLineItem,
                onAttachmentSelected = viewModel::setQuoteAttachment,
                onSubmit = viewModel::submitQuote,
                onStartNewQuote = viewModel::startNewQuote,
                onGoHome = { onNavigateTab(Routes.HOME) }
            )
        }

        composable(Routes.CONTACT) {
            AboutContactScreen(
                enquiryState = enquiryForm,
                onEnquiryChange = viewModel::updateEnquiryField,
                onSubmitEnquiry = viewModel::submitEnquiry,
                onDismissConfirmation = viewModel::dismissEnquiryConfirmation
            )
        }

        composable(
            route = Routes.PRODUCT_DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { entry ->
            val productId = entry.arguments?.getString("productId").orEmpty()
            val product = viewModel.findProductById(productId)
            ProductDetailScreen(
                product = product,
                cartCount = cartState.lineCount,
                onBackClick = { navController.popBackStack() },
                onCartClick = { navController.navigate(Routes.CART) },
                onAddToCart = { prod, qty ->
                    viewModel.addToCart(prod, qty)
                    onShowSnack("Added $qty ${prod.unitPlural} to cart")
                },
                onRequestQuote = { prod, qty ->
                    viewModel.prefillQuoteWithProduct(prod, qty)
                    onNavigateTab(Routes.QUOTE)
                }
            )
        }

        composable(Routes.CART) {
            CartCheckoutScreen(
                cartState = cartState,
                onBackClick = { navController.popBackStack() },
                onBrowseShop = { onNavigateTab(Routes.SHOP) },
                onUpdateQuantity = viewModel::updateCartQuantity,
                onRemoveItem = viewModel::removeFromCart,
                onClearCart = {
                    viewModel.clearCart()
                    onShowSnack("Cart cleared")
                },
                onTillCopied = {
                    onShowSnack("M-Pesa Till ${AppConstants.MPESA_TILL} copied")
                }
            )
        }
    }
}

@Composable
private fun BuildKenyaBottomBar(
    currentRoute: String?,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = BuildKenyaColors.White,
        contentColor = BuildKenyaColors.Black,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        bottomNavTabs.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(tab.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BuildKenyaColors.Green,
                    selectedTextColor = BuildKenyaColors.Green,
                    indicatorColor = BuildKenyaColors.GreenSoft,
                    unselectedIconColor = BuildKenyaColors.TextMuted,
                    unselectedTextColor = BuildKenyaColors.TextMuted
                ),
                modifier = Modifier.testTag("bottom_nav_${tab.route}")
            )
        }
    }
}
