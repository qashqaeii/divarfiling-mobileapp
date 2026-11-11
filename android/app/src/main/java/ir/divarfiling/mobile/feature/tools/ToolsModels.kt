package ir.divarfiling.mobile.feature.tools

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import ir.divarfiling.mobile.core.design.AppColors
import ir.divarfiling.mobile.core.design.DfIcons

/**
 * Django source of truth: templates/workspace/tools/index.html,
 * workspace/services/tools.py and workspace/services/tools_market.py.
 * Web has 12 workspace-tool IDs. The standalone compare page is retained
 * as an additional convenience entry in Android (13 items total).
 */
enum class SmartToolId(val key: String) {
    NearbyAccess("nearby_access"),
    MixedRent("mixed"),
    DepositConvert("deposit"),
    AreaPrice("area"),
    Compare("compare"),
    Discount("discount"),
    SalesCommission("commission"),
    RentCommission("rent_commission"),
    Budget("budget"),
    Pricing("pricing"),
    Evaluate("evaluate"),
    Opportunities("opportunities"),
    Neighborhood("neighborhood"),
}

enum class SmartToolGroup(val label: String, val description: String) {
    Location("تحلیل موقعیت", "دسترسی‌ها و امکانات اطراف ملک"),
    Price("قیمت و معامله", "محاسبات رهن، اجاره و قیمت"),
    Negotiation("مذاکره و هزینه", "تخفیف و کمیسیون دو طرف"),
    Customer("مشتری", "بررسی توان خرید مشتری"),
    Market("تحلیل بازار", "مبتنی بر داده واقعی فایلینگ"),
}

data class SmartTool(
    val id: SmartToolId,
    val number: Int,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val background: Color,
    val group: SmartToolGroup,
    val requiresMarketData: Boolean = false,
)

val smartToolsCatalog: List<SmartTool> = listOf(
    SmartTool(
        SmartToolId.NearbyAccess, 1, "دسترسی‌های اطراف",
        "امکانات و نقاط مهم اطراف ملک", DfIcons.MapPin,
        AppColors.Green, AppColors.GreenLight, SmartToolGroup.Location,
        requiresMarketData = true,
    ),
    SmartTool(
        SmartToolId.MixedRent, 2, "رهن ترکیبی",
        "معادل رهن کامل یا اجاره کامل را محاسبه کنید",
        DfIcons.RotateCcw, AppColors.Purple, AppColors.PurpleContainer, SmartToolGroup.Price,
    ),
    SmartTool(
        SmartToolId.DepositConvert, 3, "تبدیل رهن و اجاره",
        "تبدیل رهن کامل به اجاره یا برعکس", DfIcons.RefreshCw,
        AppColors.Blue, AppColors.BlueLight, SmartToolGroup.Price,
    ),
    SmartTool(
        SmartToolId.AreaPrice, 4, "متراژ و قیمت",
        "قیمت هر متر، متراژ یا قیمت کل ملک", DfIcons.Ruler,
        AppColors.Amber, AppColors.AmberLight, SmartToolGroup.Price,
    ),
    // This one is available at /workspace/compare/ separately from the 12 web-tool tabs.
    SmartTool(
        SmartToolId.Compare, 5, "مقایسه دو آگهی",
        "مقایسه قیمت هر متر در فروش یا اجاره", DfIcons.Scale,
        AppColors.Blue, AppColors.BlueLight, SmartToolGroup.Price,
    ),
    SmartTool(
        SmartToolId.Discount, 6, "تخفیف و مذاکره",
        "محاسبه مبلغ تخفیف و قیمت پس از مذاکره", DfIcons.Percent,
        AppColors.Pink, AppColors.PinkLight, SmartToolGroup.Negotiation,
    ),
    SmartTool(
        SmartToolId.SalesCommission, 7, "کمیسیون فروش",
        "کمیسیون خریدار و فروشنده", DfIcons.Handshake,
        AppColors.Green, AppColors.GreenLight, SmartToolGroup.Negotiation,
    ),
    SmartTool(
        SmartToolId.RentCommission, 8, "کمیسیون اجاره",
        "سهم مستأجر و مالک از کمیسیون", DfIcons.Calculator,
        AppColors.Purple, AppColors.PurpleContainer, SmartToolGroup.Negotiation,
    ),
    SmartTool(
        SmartToolId.Budget, 9, "بودجه مشتری",
        "متراژ قابل خرید و میزان کمبود بودجه", DfIcons.Coins,
        AppColors.Blue, AppColors.BlueLight, SmartToolGroup.Customer,
    ),
    SmartTool(
        SmartToolId.Pricing, 10, "قیمت‌گذاری هوشمند",
        "برآورد قیمت با اطلاعات بازار فایل فعال", DfIcons.WandSparkles,
        AppColors.Amber, AppColors.AmberLight, SmartToolGroup.Market,
        requiresMarketData = true,
    ),
    SmartTool(
        SmartToolId.Evaluate, 11, "ارزیابی آنی آگهی",
        "بررسی قیمت آگهی نسبت به بازار", DfIcons.TrendingUp,
        AppColors.Pink, AppColors.PinkLight, SmartToolGroup.Market,
        requiresMarketData = true,
    ),
    SmartTool(
        SmartToolId.Opportunities, 12, "فرصت‌های زیر بازار",
        "آگهی‌های دارای قیمت مناسب در فایل", DfIcons.Sparkles,
        AppColors.Green, AppColors.GreenLight, SmartToolGroup.Market,
        requiresMarketData = true,
    ),
    SmartTool(
        SmartToolId.Neighborhood, 13, "بازه قیمت محله",
        "مقایسه محدوده قیمت در محله‌های مختلف", DfIcons.Map,
        AppColors.Blue, AppColors.BlueLight, SmartToolGroup.Market,
        requiresMarketData = true,
    ),
)

/** Match the 12 tool keys actually available in the Django workspace. */
val djangoWorkspaceToolKeys = setOf(
    "nearby_access", "mixed", "deposit", "area", "discount",
    "commission", "rent_commission", "budget", "pricing",
    "evaluate", "opportunities", "neighborhood",
)
