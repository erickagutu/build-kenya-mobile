package com.example.data

import androidx.annotation.DrawableRes

/**
 * Generic sealed UI state for async repository reads.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
    data object NoInternet : UiState<Nothing>
}

enum class CategoryId(val displayName: String, val shortName: String) {
    BUILDING_STONES("Building Stones", "Stones"),
    CEMENT_AGGREGATES("Cement & Aggregates", "Cement"),
    STRUCTURAL_STEEL("Structural Steel", "Steel"),
    TIMBER_BOARDS("Timber & Boards", "Timber"),
    HARDWARE_FIXINGS("Hardware & Fixings", "Hardware"),
    PAINTS_FINISHES("Paints & Finishes", "Paints"),
    ROOFING("Roofing", "Roofing"),
    PLUMBING_ELECTRICAL("Plumbing & Electrical", "Plumbing")
}

data class Category(
    val id: CategoryId,
    val name: String,
    val subtitle: String,
    @DrawableRes val imageRes: Int,
    val isFeatured: Boolean = false
)

enum class BrandId(val displayName: String, val specialty: String) {
    BAMBURI("Bamburi Cement", "Cement & Concrete"),
    MABATI("Mabati Rolling Mills", "Roofing Solutions"),
    TONONOKA("Tononoka Steel", "Structural Steel"),
    CROWN("Crown Paints", "Architectural Paints"),
    SADOLIN("Sadolin", "Wood & Wall Finishes"),
    EA_CABLES("East African Cables", "Electrical Cables"),
    DAVIS_SHIRTLIFF("Davis & Shirtliff", "Water & Pumps"),
    BASCO("Basco Paints", "Duracoat Finishes")
}

data class Brand(
    val id: BrandId,
    val name: String,
    val specialty: String,
    val initials: String
)

enum class StockStatus(val label: String) {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock")
}

data class PriceTier(
    val minQty: Int,
    val maxQty: Int?, // null means "and above" (e.g., 200+)
    val unitPriceKsh: Double,
    val discountLabel: String? = null
) {
    fun rangeLabel(unitPlural: String): String = when (maxQty) {
        null -> "$minQty+ $unitPlural"
        else -> "$minQty–$maxQty $unitPlural"
    }

    fun matches(quantity: Int): Boolean {
        return quantity >= minQty && (maxQty == null || quantity <= maxQty)
    }
}

data class Product(
    val id: String,
    val name: String,
    val categoryId: CategoryId,
    val brandId: BrandId,
    val basePriceKsh: Double,
    val originalPriceKsh: Double? = null,
    val unit: String,          // e.g., "bag", "tonne", "piece", "metre"
    val unitPlural: String,    // e.g., "bags", "tonnes", "pieces", "metres"
    val stockStatus: StockStatus,
    val description: String,
    val specifications: Map<String, String>,
    val priceTiers: List<PriceTier>,
    @DrawableRes val primaryImageRes: Int,
    @DrawableRes val galleryImageRes: List<Int>,
    val isFeatured: Boolean = false,
    val badgeText: String? = null
) {
    fun unitPriceForQuantity(quantity: Int): Double {
        val qty = quantity.coerceAtLeast(1)
        return priceTiers.firstOrNull { it.matches(qty) }?.unitPriceKsh ?: basePriceKsh
    }

    fun lowestTierPrice(): Double = priceTiers.minOfOrNull { it.unitPriceKsh } ?: basePriceKsh

    fun lowestTierMinQty(): Int? = priceTiers.minByOrNull { it.unitPriceKsh }?.minQty

    fun savingsPerUnit(quantity: Int): Double {
        return (basePriceKsh - unitPriceForQuantity(quantity)).coerceAtLeast(0.0)
    }
}

data class PromoSlide(
    val id: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val ctaText: String,
    val targetCategory: CategoryId? = null,
    val opensQuote: Boolean = false,
    @DrawableRes val imageRes: Int
)

data class CatalogData(
    val categories: List<Category>,
    val brands: List<Brand>,
    val products: List<Product>,
    val promoSlides: List<PromoSlide>
)

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val activeUnitPrice: Double get() = product.unitPriceForQuantity(quantity)
    val lineTotal: Double get() = activeUnitPrice * quantity
    val baseLineTotal: Double get() = product.basePriceKsh * quantity
    val lineSavings: Double get() = (baseLineTotal - lineTotal).coerceAtLeast(0.0)
    val activeTier: PriceTier? get() = product.priceTiers.firstOrNull { it.matches(quantity) }
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    NAME_AZ("Name: A–Z")
}

data class ShopFilters(
    val query: String = "",
    val selectedCategories: Set<CategoryId> = emptySet(),
    val selectedBrands: Set<BrandId> = emptySet(),
    val maxPriceKsh: Double? = null,
    val inStockOnly: Boolean = false,
    val sortOption: SortOption = SortOption.FEATURED
) {
    val activeFilterCount: Int
        get() = selectedCategories.size +
            selectedBrands.size +
            (if (maxPriceKsh != null) 1 else 0) +
            (if (inStockOnly) 1 else 0)
}

data class QuoteLineItem(
    val id: String,
    val productName: String = "",
    val quantity: String = "",
    val unit: String = "bags"
)

data class SubmittedQuote(
    val referenceNumber: String,
    val fullName: String,
    val company: String,
    val phone: String,
    val email: String,
    val deliveryLocation: String,
    val requiredDate: String,
    val items: List<QuoteLineItem>,
    val notes: String,
    val attachmentName: String?
)

object AppConstants {
    const val BRAND_NAME = "Build Kenya"
    const val DOMAIN = "buildkenya.co.ke"
    const val PHONE_DISPLAY = "+254 712 216022"
    const val WHATSAPP_NUMBER = "254712216022"
    const val EMAIL = "sales@buildkenya.co.ke"
    const val MPESA_TILL = "5305742"
    const val ADDRESS = "Enterprise Road, Industrial Area, Nairobi, Kenya"
    const val HOURS = "Mon–Fri: 7:30 AM – 5:30 PM | Sat: 8:00 AM – 2:00 PM"

    val AVAILABLE_UNITS = listOf(
        "bags", "tonnes", "pieces", "metres", "sheets", "tins", "coils", "lengths", "trips", "rolls"
    )
}
