package com.example.data

import com.example.R
import kotlinx.coroutines.delay

/**
 * Repository boundary for Build Kenya catalog and submissions.
 * Replace [MockCatalogRepository] with a Retrofit/Ktor implementation when connecting the live API.
 */
interface CatalogRepository {
    suspend fun fetchCatalog(): Result<CatalogData>
    suspend fun submitQuoteRequest(
        fullName: String,
        company: String,
        phone: String,
        email: String,
        deliveryLocation: String,
        requiredDate: String,
        items: List<QuoteLineItem>,
        notes: String,
        attachmentName: String?
    ): Result<SubmittedQuote>

    suspend fun submitEnquiry(
        name: String,
        contact: String,
        subject: String,
        message: String
    ): Result<String>
}

class MockCatalogRepository : CatalogRepository {

    override suspend fun fetchCatalog(): Result<CatalogData> {
        delay(320) // Brief delay so the loading state renders cleanly
        return Result.success(
            CatalogData(
                categories = categories,
                brands = brands,
                products = products,
                promoSlides = promoSlides
            )
        )
    }

    override suspend fun submitQuoteRequest(
        fullName: String,
        company: String,
        phone: String,
        email: String,
        deliveryLocation: String,
        requiredDate: String,
        items: List<QuoteLineItem>,
        notes: String,
        attachmentName: String?
    ): Result<SubmittedQuote> {
        delay(450)
        val suffix = (1000..9999).random()
        return Result.success(
            SubmittedQuote(
                referenceNumber = "BK-Q-2026-$suffix",
                fullName = fullName.trim(),
                company = company.trim(),
                phone = phone.trim(),
                email = email.trim(),
                deliveryLocation = deliveryLocation.trim(),
                requiredDate = requiredDate.trim(),
                items = items.filter { it.productName.isNotBlank() },
                notes = notes.trim(),
                attachmentName = attachmentName
            )
        )
    }

    override suspend fun submitEnquiry(
        name: String,
        contact: String,
        subject: String,
        message: String
    ): Result<String> {
        delay(400)
        return Result.success("BK-ENQ-${(100..999).random()}")
    }

    companion object {
        private val categories = listOf(
            Category(
                id = CategoryId.STRUCTURAL_STEEL,
                name = "Structural Steel",
                subtitle = "Rebars, RHS, angles & beams",
                imageRes = R.drawable.img_cat_steel,
                isFeatured = true
            ),
            Category(
                id = CategoryId.CEMENT_AGGREGATES,
                name = "Cement & Aggregates",
                subtitle = "Cement, ballast & river sand",
                imageRes = R.drawable.img_cat_cement,
                isFeatured = true
            ),
            Category(
                id = CategoryId.TIMBER_BOARDS,
                name = "Timber & Boards",
                subtitle = "Cypress, marine ply & MDF",
                imageRes = R.drawable.img_cat_timber,
                isFeatured = true
            ),
            Category(
                id = CategoryId.HARDWARE_FIXINGS,
                name = "Hardware & Fixings",
                subtitle = "Nails, bolts, hinges & tools",
                imageRes = R.drawable.img_cat_hardware,
                isFeatured = true
            ),
            Category(
                id = CategoryId.BUILDING_STONES,
                name = "Building Stones",
                subtitle = "Machine-cut & foundation blocks",
                imageRes = R.drawable.img_cat_cement,
                isFeatured = false
            ),
            Category(
                id = CategoryId.PAINTS_FINISHES,
                name = "Paints & Finishes",
                subtitle = "Emulsions, primers & wood care",
                imageRes = R.drawable.img_cat_hardware,
                isFeatured = false
            ),
            Category(
                id = CategoryId.ROOFING,
                name = "Roofing",
                subtitle = "Box profile, Versatile & gutters",
                imageRes = R.drawable.img_cat_steel,
                isFeatured = false
            ),
            Category(
                id = CategoryId.PLUMBING_ELECTRICAL,
                name = "Plumbing & Electrical",
                subtitle = "Cables, pipes, pumps & fittings",
                imageRes = R.drawable.img_cat_hardware,
                isFeatured = false
            )
        )

        private val brands = listOf(
            Brand(BrandId.BAMBURI, "Bamburi Cement", "Cement", "BC"),
            Brand(BrandId.MABATI, "Mabati Rolling Mills", "Roofing", "MRM"),
            Brand(BrandId.TONONOKA, "Tononoka Steel", "Steel", "TS"),
            Brand(BrandId.CROWN, "Crown Paints", "Paints", "CP"),
            Brand(BrandId.SADOLIN, "Sadolin", "Coatings", "SD"),
            Brand(BrandId.EA_CABLES, "East African Cables", "Electrical", "EAC"),
            Brand(BrandId.DAVIS_SHIRTLIFF, "Davis & Shirtliff", "Water & Pumps", "D&S"),
            Brand(BrandId.BASCO, "Basco Paints", "Finishes", "BP")
        )

        private val promoSlides = listOf(
            PromoSlide(
                id = "promo_bulk_cement",
                badge = "Best Bulk Deals",
                title = "Save up to 7% OFF",
                subtitle = "On 200+ bags of cement & aggregates.",
                ctaText = "Shop Now",
                targetCategory = CategoryId.CEMENT_AGGREGATES,
                imageRes = R.drawable.img_cat_cement
            ),
            PromoSlide(
                id = "promo_steel_yard",
                badge = "Direct Mill Steel",
                title = "Structural Steel",
                subtitle = "Certified D8–D25 rebars & RHS tubes.",
                ctaText = "Shop Steel",
                targetCategory = CategoryId.STRUCTURAL_STEEL,
                imageRes = R.drawable.img_cat_steel
            ),
            PromoSlide(
                id = "promo_boq_quote",
                badge = "Trade & Contractors",
                title = "Upload Your BOQ",
                subtitle = "Fast wholesale quotes & site dispatch.",
                ctaText = "Get Quote",
                opensQuote = true,
                imageRes = R.drawable.img_cat_timber
            )
        )

        private val products = listOf(
            // ---- CEMENT & AGGREGATES ----
            Product(
                id = "cem-01",
                name = "Bamburi Nguvu Cement 32.5N (50kg)",
                categoryId = CategoryId.CEMENT_AGGREGATES,
                brandId = BrandId.BAMBURI,
                basePriceKsh = 760.0,
                originalPriceKsh = 810.0,
                unit = "bag",
                unitPlural = "bags",
                stockStatus = StockStatus.IN_STOCK,
                description = "General-purpose Portland pozzolana cement formulated for masonry, plastering, screed, and residential concrete works across Kenya.",
                specifications = linkedMapOf(
                    "Strength Class" to "32.5N",
                    "Pack Weight" to "50 kg",
                    "Standard" to "KS EAS 18-1",
                    "Ideal Use" to "Masonry, plaster, slabs",
                    "Origin" to "Kenya"
                ),
                priceTiers = listOf(
                    PriceTier(1, 49, 760.0),
                    PriceTier(50, 199, 735.0, "Save 3%"),
                    PriceTier(200, null, 710.0, "Save 7%")
                ),
                primaryImageRes = R.drawable.img_cat_cement,
                galleryImageRes = listOf(R.drawable.img_cat_cement, R.drawable.img_cat_steel),
                isFeatured = true,
                badgeText = "BULK TIER"
            ),
            Product(
                id = "cem-02",
                name = "Bamburi PowerPlus Cement 42.5N (50kg)",
                categoryId = CategoryId.CEMENT_AGGREGATES,
                brandId = BrandId.BAMBURI,
                basePriceKsh = 860.0,
                unit = "bag",
                unitPlural = "bags",
                stockStatus = StockStatus.IN_STOCK,
                description = "High early-strength structural cement engineered for multi-storey columns, beams, suspended slabs, and precast concrete elements.",
                specifications = linkedMapOf(
                    "Strength Class" to "42.5N",
                    "Pack Weight" to "50 kg",
                    "Standard" to "KS EAS 18-1",
                    "Ideal Use" to "Columns, beams, slabs"
                ),
                priceTiers = listOf(
                    PriceTier(1, 49, 860.0),
                    PriceTier(50, 199, 835.0, "Save 3%"),
                    PriceTier(200, null, 805.0, "Save 6%")
                ),
                primaryImageRes = R.drawable.img_cat_cement,
                galleryImageRes = listOf(R.drawable.img_cat_cement),
                isFeatured = false
            ),
            Product(
                id = "cem-03",
                name = "Crushed Granite Ballast (1/2\" – 3/4\")",
                categoryId = CategoryId.CEMENT_AGGREGATES,
                brandId = BrandId.BAMBURI,
                basePriceKsh = 1650.0,
                unit = "tonne",
                unitPlural = "tonnes",
                stockStatus = StockStatus.IN_STOCK,
                description = "Clean, graded machine-crushed granite ballast ideal for structural concrete mixes and foundations. Available in tipper loads.",
                specifications = linkedMapOf(
                    "Aggregate Size" to "1/2\" – 3/4\"",
                    "Delivery Mode" to "7T, 14T or 20T Tipper",
                    "Sourcing" to "Mlolongo / Katani Quarry"
                ),
                priceTiers = listOf(
                    PriceTier(1, 13, 1650.0),
                    PriceTier(14, 29, 1550.0, "Save 6%"),
                    PriceTier(30, null, 1480.0, "Save 10%")
                ),
                primaryImageRes = R.drawable.img_cat_cement,
                galleryImageRes = listOf(R.drawable.img_cat_cement)
            ),
            Product(
                id = "cem-04",
                name = "Clean River Sand (Plaster & Concrete)",
                categoryId = CategoryId.CEMENT_AGGREGATES,
                brandId = BrandId.BAMBURI,
                basePriceKsh = 2300.0,
                unit = "tonne",
                unitPlural = "tonnes",
                stockStatus = StockStatus.LOW_STOCK,
                description = "Washed coarse river sand free from silt and clay, delivering strong mortar adhesion and smooth plastering finishes.",
                specifications = linkedMapOf(
                    "Grade" to "Medium–Coarse Washed",
                    "Delivery Mode" to "Tipper load",
                    "Typical Load" to "10 / 14 / 20 tonnes"
                ),
                priceTiers = listOf(
                    PriceTier(1, 9, 2300.0),
                    PriceTier(10, 24, 2180.0, "Save 5%"),
                    PriceTier(25, null, 2080.0, "Save 10%")
                ),
                primaryImageRes = R.drawable.img_cat_cement,
                galleryImageRes = listOf(R.drawable.img_cat_cement)
            ),

            // ---- STRUCTURAL STEEL ----
            Product(
                id = "stl-01",
                name = "Deformed Steel Bar D12 (12m Length)",
                categoryId = CategoryId.STRUCTURAL_STEEL,
                brandId = BrandId.TONONOKA,
                basePriceKsh = 1320.0,
                originalPriceKsh = 1420.0,
                unit = "piece",
                unitPlural = "pieces",
                stockStatus = StockStatus.IN_STOCK,
                description = "High-tensile ribbed reinforcement bar (TMT 500) certified for concrete columns, beams, ring beams, and slab mats.",
                specifications = linkedMapOf(
                    "Diameter" to "12 mm (D12)",
                    "Length" to "12 metres",
                    "Steel Grade" to "BS 4449 / KS 573",
                    "Finish" to "Ribbed Deformed"
                ),
                priceTiers = listOf(
                    PriceTier(1, 49, 1320.0),
                    PriceTier(50, 149, 1270.0, "Save 4%"),
                    PriceTier(150, null, 1220.0, "Save 8%")
                ),
                primaryImageRes = R.drawable.img_cat_steel,
                galleryImageRes = listOf(R.drawable.img_cat_steel),
                isFeatured = true,
                badgeText = "SALE"
            ),
            Product(
                id = "stl-02",
                name = "Deformed Steel Bar D16 (12m Length)",
                categoryId = CategoryId.STRUCTURAL_STEEL,
                brandId = BrandId.TONONOKA,
                basePriceKsh = 2350.0,
                unit = "piece",
                unitPlural = "pieces",
                stockStatus = StockStatus.IN_STOCK,
                description = "Heavy-duty high-yield reinforcement steel bar designed for main load-bearing columns, plinth beams, and retaining walls.",
                specifications = linkedMapOf(
                    "Diameter" to "16 mm (D16)",
                    "Length" to "12 metres",
                    "Steel Grade" to "TMT 500 / KS 573"
                ),
                priceTiers = listOf(
                    PriceTier(1, 29, 2350.0),
                    PriceTier(30, 99, 2260.0, "Save 4%"),
                    PriceTier(100, null, 2180.0, "Save 7%")
                ),
                primaryImageRes = R.drawable.img_cat_steel,
                galleryImageRes = listOf(R.drawable.img_cat_steel)
            ),
            Product(
                id = "stl-03",
                name = "Mild Steel RHS 100×50×2.0mm (6m)",
                categoryId = CategoryId.STRUCTURAL_STEEL,
                brandId = BrandId.TONONOKA,
                basePriceKsh = 2780.0,
                unit = "length",
                unitPlural = "lengths",
                stockStatus = StockStatus.IN_STOCK,
                description = "Cold-formed rectangular hollow section steel tube suitable for roof trusses, steel gates, mezzanines, and structural frames.",
                specifications = linkedMapOf(
                    "Section Size" to "100 mm × 50 mm",
                    "Wall Thickness" to "2.0 mm",
                    "Length" to "6 metres",
                    "Finish" to "Black Mild Steel"
                ),
                priceTiers = listOf(
                    PriceTier(1, 19, 2780.0),
                    PriceTier(20, 49, 2670.0, "Save 4%"),
                    PriceTier(50, null, 2560.0, "Save 8%")
                ),
                primaryImageRes = R.drawable.img_cat_steel,
                galleryImageRes = listOf(R.drawable.img_cat_steel)
            ),

            // ---- TIMBER & BOARDS ----
            Product(
                id = "tmb-01",
                name = "Treated Cypress Timber 4×2\" (12ft)",
                categoryId = CategoryId.TIMBER_BOARDS,
                brandId = BrandId.TONONOKA,
                basePriceKsh = 480.0,
                unit = "piece",
                unitPlural = "pieces",
                stockStatus = StockStatus.IN_STOCK,
                description = "Pressure-treated kiln-dried cypress structural timber resistant to termites and rot — suited for roofing rafters and framing.",
                specifications = linkedMapOf(
                    "Section" to "4\" × 2\" (100×50 mm)",
                    "Length" to "12 ft (3.6 m)",
                    "Treatment" to "CCA Treated",
                    "Species" to "Kenyan Cypress"
                ),
                priceTiers = listOf(
                    PriceTier(1, 49, 480.0),
                    PriceTier(50, 199, 450.0, "Save 6%"),
                    PriceTier(200, null, 425.0, "Save 11%")
                ),
                primaryImageRes = R.drawable.img_cat_timber,
                galleryImageRes = listOf(R.drawable.img_cat_timber),
                isFeatured = true,
                badgeText = "BULK TIER"
            ),
            Product(
                id = "tmb-02",
                name = "Marine Plywood 18mm (8ft × 4ft Sheet)",
                categoryId = CategoryId.TIMBER_BOARDS,
                brandId = BrandId.TONONOKA,
                basePriceKsh = 3950.0,
                unit = "sheet",
                unitPlural = "sheets",
                stockStatus = StockStatus.IN_STOCK,
                description = "Moisture-resistant phenolic marine plywood engineered for concrete slab formwork, shuttering, and outdoor cabinetry.",
                specifications = linkedMapOf(
                    "Thickness" to "18 mm",
                    "Sheet Size" to "2440 × 1220 mm",
                    "Core" to "Hardwood Multi-Ply",
                    "Glue Bond" to "WBP Waterproof"
                ),
                priceTiers = listOf(
                    PriceTier(1, 19, 3950.0),
                    PriceTier(20, 49, 3780.0, "Save 4%"),
                    PriceTier(50, null, 3620.0, "Save 8%")
                ),
                primaryImageRes = R.drawable.img_cat_timber,
                galleryImageRes = listOf(R.drawable.img_cat_timber)
            ),

            // ---- HARDWARE & FIXINGS ----
            Product(
                id = "hdw-01",
                name = "Galvanized Roofing Nails 3\" (1kg Pack)",
                categoryId = CategoryId.HARDWARE_FIXINGS,
                brandId = BrandId.MABATI,
                basePriceKsh = 285.0,
                unit = "bag",
                unitPlural = "packs",
                stockStatus = StockStatus.IN_STOCK,
                description = "Rust-resistant twisted-shank galvanized roofing nails complete with umbrella heads and waterproof washers.",
                specifications = linkedMapOf(
                    "Size" to "3 Inch (75 mm)",
                    "Pack Weight" to "1 kg",
                    "Coating" to "Hot-Dip Galvanized"
                ),
                priceTiers = listOf(
                    PriceTier(1, 24, 285.0),
                    PriceTier(25, 99, 265.0, "Save 7%"),
                    PriceTier(100, null, 245.0, "Save 14%")
                ),
                primaryImageRes = R.drawable.img_cat_hardware,
                galleryImageRes = listOf(R.drawable.img_cat_hardware),
                isFeatured = true
            ),
            Product(
                id = "hdw-02",
                name = "Heavy-Duty Steel Hex Bolts M12×100mm",
                categoryId = CategoryId.HARDWARE_FIXINGS,
                brandId = BrandId.TONONOKA,
                basePriceKsh = 65.0,
                unit = "piece",
                unitPlural = "pieces",
                stockStatus = StockStatus.IN_STOCK,
                description = "Grade 8.8 zinc-plated steel hex bolts supplied with matching nut and flat washer for structural steel connections.",
                specifications = linkedMapOf(
                    "Thread Size" to "M12 × 100 mm",
                    "Grade" to "8.8 High Tensile",
                    "Finish" to "Zinc Plated"
                ),
                priceTiers = listOf(
                    PriceTier(1, 99, 65.0),
                    PriceTier(100, 499, 55.0, "Save 15%"),
                    PriceTier(500, null, 48.0, "Save 26%")
                ),
                primaryImageRes = R.drawable.img_cat_hardware,
                galleryImageRes = listOf(R.drawable.img_cat_hardware)
            ),

            // ---- BUILDING STONES ----
            Product(
                id = "stn-01",
                name = "Machine-Cut Quarry Stone 6×9\" (Ndenderu)",
                categoryId = CategoryId.BUILDING_STONES,
                brandId = BrandId.BAMBURI,
                basePriceKsh = 48.0,
                unit = "piece",
                unitPlural = "pieces",
                stockStatus = StockStatus.IN_STOCK,
                description = "Uniformly dressed Ndenderu machine-cut building blocks providing clean mortar joints and faster walling progress.",
                specifications = linkedMapOf(
                    "Size" to "6\" × 9\" (150 × 225 mm)",
                    "Length" to "18\" (450 mm)",
                    "Quarry Grade" to "Class A Hardcore"
                ),
                priceTiers = listOf(
                    PriceTier(1, 499, 48.0),
                    PriceTier(500, 1499, 44.0, "Save 8%"),
                    PriceTier(1500, null, 41.0, "Save 15%")
                ),
                primaryImageRes = R.drawable.img_cat_cement,
                galleryImageRes = listOf(R.drawable.img_cat_cement)
            ),
            Product(
                id = "stn-02",
                name = "Foundation Stone 9×9\" (Heavy Load)",
                categoryId = CategoryId.BUILDING_STONES,
                brandId = BrandId.BAMBURI,
                basePriceKsh = 62.0,
                unit = "piece",
                unitPlural = "pieces",
                stockStatus = StockStatus.LOW_STOCK,
                description = "Dense load-bearing foundation quarry stone ideal for strip foundations, ground-floor sub-walls, and perimeter walls.",
                specifications = linkedMapOf(
                    "Size" to "9\" × 9\" (225 × 225 mm)",
                    "Compressive Strength" to "High Density"
                ),
                priceTiers = listOf(
                    PriceTier(1, 299, 62.0),
                    PriceTier(300, 999, 57.0, "Save 8%"),
                    PriceTier(1000, null, 53.0, "Save 15%")
                ),
                primaryImageRes = R.drawable.img_cat_cement,
                galleryImageRes = listOf(R.drawable.img_cat_cement)
            ),

            // ---- ROOFING ----
            Product(
                id = "rfg-01",
                name = "Box Profile Mabati Gauge 28 (Pre-Painted)",
                categoryId = CategoryId.ROOFING,
                brandId = BrandId.MABATI,
                basePriceKsh = 690.0,
                originalPriceKsh = 750.0,
                unit = "metre",
                unitPlural = "metres",
                stockStatus = StockStatus.IN_STOCK,
                description = "Genuine colour-coated Aluzinc box profile iron sheets cut to custom roof lengths. Available in Charcoal Grey, Tile Red & Forest Green.",
                specifications = linkedMapOf(
                    "Gauge" to "28G (0.40 mm)",
                    "Effective Width" to "762 mm",
                    "Coating" to "Aluzinc AZ150",
                    "Warranty" to "Colour-Fast"
                ),
                priceTiers = listOf(
                    PriceTier(1, 49, 690.0),
                    PriceTier(50, 149, 660.0, "Save 4%"),
                    PriceTier(150, null, 630.0, "Save 9%")
                ),
                primaryImageRes = R.drawable.img_cat_steel,
                galleryImageRes = listOf(R.drawable.img_cat_steel),
                isFeatured = true,
                badgeText = "POPULAR"
            ),
            Product(
                id = "rfg-02",
                name = "Versatile Tile Profile Sheet Gauge 28",
                categoryId = CategoryId.ROOFING,
                brandId = BrandId.MABATI,
                basePriceKsh = 820.0,
                unit = "metre",
                unitPlural = "metres",
                stockStatus = StockStatus.OUT_OF_STOCK,
                description = "Premium architectural tile-profile coated roofing sheet combining traditional aesthetics with lightweight steel durability.",
                specifications = linkedMapOf(
                    "Gauge" to "28G",
                    "Profile" to "Step-Tile",
                    "Colours" to "Tile Red, Charcoal"
                ),
                priceTiers = listOf(
                    PriceTier(1, 49, 820.0),
                    PriceTier(50, 149, 785.0, "Save 4%"),
                    PriceTier(150, null, 755.0, "Save 8%")
                ),
                primaryImageRes = R.drawable.img_cat_steel,
                galleryImageRes = listOf(R.drawable.img_cat_steel)
            ),

            // ---- PAINTS & FINISHES ----
            Product(
                id = "pnt-01",
                name = "Crown Vinyl Matt Emulsion (20L Tin)",
                categoryId = CategoryId.PAINTS_FINISHES,
                brandId = BrandId.CROWN,
                basePriceKsh = 6850.0,
                unit = "tin",
                unitPlural = "tins",
                stockStatus = StockStatus.IN_STOCK,
                description = "Washable interior acrylic emulsion delivering rich opaque coverage and a smooth low-sheen finish for walls and ceilings.",
                specifications = linkedMapOf(
                    "Volume" to "20 Litres",
                    "Coverage" to "12–14 m² / L",
                    "Finish" to "Vinyl Matt",
                    "Drying Time" to "1–2 hours"
                ),
                priceTiers = listOf(
                    PriceTier(1, 4, 6850.0),
                    PriceTier(5, 19, 6500.0, "Save 5%"),
                    PriceTier(20, null, 6190.0, "Save 10%")
                ),
                primaryImageRes = R.drawable.img_cat_hardware,
                galleryImageRes = listOf(R.drawable.img_cat_hardware)
            ),
            Product(
                id = "pnt-02",
                name = "Sadolin Exterior Weatherproof Silk (20L)",
                categoryId = CategoryId.PAINTS_FINISHES,
                brandId = BrandId.SADOLIN,
                basePriceKsh = 8900.0,
                unit = "tin",
                unitPlural = "tins",
                stockStatus = StockStatus.IN_STOCK,
                description = "UV-resistant exterior masonry finish formulated to protect concrete and rendered facades against rain, algae, and fading.",
                specifications = linkedMapOf(
                    "Volume" to "20 Litres",
                    "Application" to "Exterior Masonry",
                    "Finish" to "Silk Sheen"
                ),
                priceTiers = listOf(
                    PriceTier(1, 4, 8900.0),
                    PriceTier(5, 14, 8450.0, "Save 5%"),
                    PriceTier(15, null, 8100.0, "Save 9%")
                ),
                primaryImageRes = R.drawable.img_cat_hardware,
                galleryImageRes = listOf(R.drawable.img_cat_hardware)
            ),
            Product(
                id = "pnt-03",
                name = "Basco Duracoat Super Undercoat (4L)",
                categoryId = CategoryId.PAINTS_FINISHES,
                brandId = BrandId.BASCO,
                basePriceKsh = 1950.0,
                unit = "tin",
                unitPlural = "tins",
                stockStatus = StockStatus.IN_STOCK,
                description = "High-opacity oil-based primer and undercoat ensuring even adhesion for topcoats on timber doors, frames, and primed steel.",
                specifications = linkedMapOf(
                    "Volume" to "4 Litres",
                    "Base" to "Solvent / Alkyd",
                    "Colour" to "Pure White"
                ),
                priceTiers = listOf(
                    PriceTier(1, 9, 1950.0),
                    PriceTier(10, 29, 1820.0, "Save 7%"),
                    PriceTier(30, null, 1730.0, "Save 11%")
                ),
                primaryImageRes = R.drawable.img_cat_timber,
                galleryImageRes = listOf(R.drawable.img_cat_timber)
            ),

            // ---- PLUMBING & ELECTRICAL ----
            Product(
                id = "elc-01",
                name = "EA Cables 2.5mm² Twin & Earth (100m Coil)",
                categoryId = CategoryId.PLUMBING_ELECTRICAL,
                brandId = BrandId.EA_CABLES,
                basePriceKsh = 6400.0,
                originalPriceKsh = 6900.0,
                unit = "coil",
                unitPlural = "coils",
                stockStatus = StockStatus.IN_STOCK,
                description = "100% pure copper PVC-insulated electrical cable certified for domestic and commercial power socket ring circuits.",
                specifications = linkedMapOf(
                    "Cross-Section" to "2.5 mm²",
                    "Length" to "100 m Coil",
                    "Conductor" to "Pure Copper",
                    "Standard" to "KS 04-194"
                ),
                priceTiers = listOf(
                    PriceTier(1, 9, 6400.0),
                    PriceTier(10, 24, 6100.0, "Save 5%"),
                    PriceTier(25, null, 5850.0, "Save 9%")
                ),
                primaryImageRes = R.drawable.img_cat_hardware,
                galleryImageRes = listOf(R.drawable.img_cat_hardware),
                isFeatured = true,
                badgeText = "SALE"
            ),
            Product(
                id = "plm-01",
                name = "Davis & Shirtliff Pedrollo 1HP Water Pump",
                categoryId = CategoryId.PLUMBING_ELECTRICAL,
                brandId = BrandId.DAVIS_SHIRTLIFF,
                basePriceKsh = 14800.0,
                unit = "piece",
                unitPlural = "pieces",
                stockStatus = StockStatus.IN_STOCK,
                description = "Reliable single-phase booster pump engineered for residential tank filling, overhead water supply, and pressure boosting.",
                specifications = linkedMapOf(
                    "Power" to "1.0 HP (0.75 kW)",
                    "Voltage" to "230V Single Phase",
                    "Max Head" to "45 m",
                    "Inlet/Outlet" to "1\" BSP"
                ),
                priceTiers = listOf(
                    PriceTier(1, 2, 14800.0),
                    PriceTier(3, 5, 14100.0, "Save 5%"),
                    PriceTier(6, null, 13400.0, "Save 9%")
                ),
                primaryImageRes = R.drawable.img_cat_hardware,
                galleryImageRes = listOf(R.drawable.img_cat_hardware)
            )
        )
    }
}
