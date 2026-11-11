package ir.divarfiling.mobile.feature.tools

import ir.divarfiling.mobile.core.design.FormatUtils
import kotlin.math.abs

/** UI field metadata: defaults are REAL values, not placeholder-only text. */
data class ToolFieldSpec(
    val key: String,
    val label: String,
    val money: Boolean = false,
    val default: String = "",
    val hint: String = "",
)

data class ToolResult(
    val title: String,
    val rows: List<Pair<String, String>>,
    val highlight: Int,
    val explanation: String = "",
)

sealed interface ToolCalculation {
    data class Ready(val value: ToolResult) : ToolCalculation
    data class Invalid(val message: String) : ToolCalculation
}

/**
 * Same local calculation functions as workspace/services/tools.py (Django).
 * Market analytics is NOT calculated here: it requires authenticated Django
 * datasets and is routed through the existing workspace session bridge.
 */
object ToolCalculations {
    fun fields(id: SmartToolId, isRentCompare: Boolean = false): List<ToolFieldSpec> =
        when (id) {
            SmartToolId.MixedRent -> listOf(
                ToolFieldSpec("deposit", "ودیعه فعلی", money = true),
                ToolFieldSpec("rent", "اجاره ماهانه فعلی", money = true),
                ToolFieldSpec("rate", "نرخ تبدیل (هر ۱ تومان اجاره = چند تومان رهن)", default = "30"),
            )
            SmartToolId.DepositConvert -> listOf(
                ToolFieldSpec("deposit", "مبلغ رهن کامل", money = true),
                ToolFieldSpec("rent", "یا اجاره ماهانه", money = true),
                ToolFieldSpec("rate", "نرخ تبدیل", default = "30"),
            )
            SmartToolId.AreaPrice -> listOf(
                ToolFieldSpec("pps", "قیمت هر متر", money = true),
                ToolFieldSpec("area", "متراژ (متر مربع)"),
                ToolFieldSpec("total", "قیمت کل", money = true),
            )
            SmartToolId.Compare -> if (isRentCompare) listOf(
                ToolFieldSpec("a_deposit", "آگهی الف · رهن", money = true),
                ToolFieldSpec("a_rent", "آگهی الف · اجاره ماهانه", money = true),
                ToolFieldSpec("a_area", "متراژ آگهی الف"),
                ToolFieldSpec("b_deposit", "آگهی ب · رهن", money = true),
                ToolFieldSpec("b_rent", "آگهی ب · اجاره ماهانه", money = true),
                ToolFieldSpec("b_area", "متراژ آگهی ب"),
                ToolFieldSpec("rate", "نرخ تبدیل", default = "30"),
            ) else listOf(
                ToolFieldSpec("a_price", "قیمت فروش آگهی الف", money = true),
                ToolFieldSpec("a_area", "متراژ آگهی الف"),
                ToolFieldSpec("b_price", "قیمت فروش آگهی ب", money = true),
                ToolFieldSpec("b_area", "متراژ آگهی ب"),
            )
            SmartToolId.Discount -> listOf(
                ToolFieldSpec("price", "قیمت پیشنهادی فروشنده", money = true),
                ToolFieldSpec("pct", "درصد تخفیف", default = "5"),
            )
            SmartToolId.SalesCommission -> listOf(
                ToolFieldSpec("price", "قیمت نهایی معامله", money = true),
                ToolFieldSpec("buyer", "کمیسیون خریدار (%)", default = "1"),
                ToolFieldSpec("seller", "کمیسیون فروشنده (%)", default = "1"),
            )
            SmartToolId.RentCommission -> listOf(
                ToolFieldSpec("rent", "اجاره ماهانه", money = true),
                ToolFieldSpec("tenant", "سهم مستأجر (%)", default = "50"),
                ToolFieldSpec("landlord", "سهم مالک (%)", default = "50"),
            )
            SmartToolId.Budget -> listOf(
                ToolFieldSpec("budget", "بودجه مشتری", money = true),
                ToolFieldSpec("pps", "قیمت هر متر (اختیاری)", money = true),
                ToolFieldSpec("area", "متراژ دلخواه (اختیاری)"),
            )
            else -> emptyList()
        }

    fun calculate(
        id: SmartToolId,
        input: Map<String, String>,
        isRentCompare: Boolean = false,
    ): ToolCalculation {
        fun long(key: String) = parseNumber(input[key]).toLongOrNull()
        fun number(key: String) = parseNumber(input[key]).toDoubleOrNull()
        fun positive(key: String) = long(key)?.takeIf { it > 0L }
        fun positiveNumber(key: String) = number(key)?.takeIf { it > 0.0 && it.isFinite() }
        fun pct(key: String): Double? = number(key)?.takeIf { it.isFinite() && it in 0.0..100.0 }
        fun rate(): Int? = long("rate")?.takeIf { it in 1..100000 }?.toInt()
        fun money(value: Long): String = FormatUtils.formatPriceToman(value)
        fun need(message: String): ToolCalculation = ToolCalculation.Invalid(message)
        fun ready(title: String, rows: List<Pair<String,String>>, highlight: Int, explanation: String = "") =
            ToolCalculation.Ready(ToolResult(title, rows, highlight, explanation))

        return when (id) {
            SmartToolId.MixedRent -> {
                val d = long("deposit") ?: 0L
                val r = long("rent") ?: 0L
                val conversion = rate() ?: return need("نرخ تبدیل معتبر و بزرگ‌تر از صفر وارد کنید.")
                if (d < 0 || r < 0 || (d == 0L && r == 0L))
                    return need("مبلغ ودیعه یا اجاره ماهانه باید بزرگ‌تر از صفر باشد.")
                if (r > (Long.MAX_VALUE - d) / conversion)
                    return need("مبلغ واردشده بیش از حد مجاز است.")
                val v = SmartToolsEngine.mixedRentCalc(d, r, conversion)
                    ?: return need("اطلاعات کافی برای تبدیل وارد نشده است.")
                ready("معادل رهن و اجاره",
                    listOf("رهن کامل معادل" to money(v.fullDeposit),
                        "اجاره کامل معادل" to money(v.fullRent),
                        "نرخ تبدیل" to "${v.rate} به ۱"),
                    0, "تبدیل بر مبنای نرخ انتخابی است، نه نرخ قطعی بازار.")
            }
            SmartToolId.DepositConvert -> {
                val deposit = long("deposit") ?: 0L
                val rent = long("rent") ?: 0L
                val conversion = rate() ?: return need("نرخ تبدیل معتبر وارد کنید.")
                if (deposit < 0 || rent < 0 || (deposit == 0L && rent == 0L) ||
                    (deposit > 0L && rent > 0L))
                    return need("فقط یکی از دو مبلغ رهن کامل یا اجاره ماهانه را وارد کنید.")
                if (rent > Long.MAX_VALUE / conversion)
                    return need("مبلغ اجاره بیش از حد مجاز است.")
                val v = SmartToolsEngine.depositRentConvert(
                    fullDeposit = deposit.takeIf { it > 0 },
                    fullRent = rent.takeIf { it > 0 },
                    rate = conversion,
                )
                ready("تبدیل رهن و اجاره",
                    listOf(
                        "رهن کامل" to money(v.fullDeposit ?: deposit),
                        "اجاره ماهانه" to money(v.monthlyRent ?: rent),
                        "نرخ تبدیل" to "${conversion} به ۱",
                    ), if (deposit > 0L) 1 else 0,
                    "این محاسبه با نرخ انتخابی شما انجام می‌شود.")
            }
            SmartToolId.Compare -> {
                val areaA = positiveNumber("a_area")
                    ?: return need("متراژ آگهی الف را وارد کنید.")
                val areaB = positiveNumber("b_area")
                    ?: return need("متراژ آگهی ب را وارد کنید.")
                val conversion = if (isRentCompare) rate()
                    ?: return need("نرخ تبدیل اجاره معتبر نیست.") else 30
                val a = if (isRentCompare) CompareInput(
                    label = "آگهی الف", area = areaA,
                    deposit = long("a_deposit") ?: 0L, rent = long("a_rent") ?: 0L,
                ) else CompareInput("آگهی الف", positive("a_price"), area = areaA)
                val b = if (isRentCompare) CompareInput(
                    label = "آگهی ب", area = areaB,
                    deposit = long("b_deposit") ?: 0L, rent = long("b_rent") ?: 0L,
                ) else CompareInput("آگهی ب", positive("b_price"), area = areaB)
                if (isRentCompare) {
                    val entries = listOf(a.deposit, a.rent, b.deposit, b.rent)
                    if (entries.any { (it ?: 0L) < 0L }) return need("مقادیر رهن و اجاره نمی‌توانند منفی باشند.")
                    if (((a.deposit ?: 0L) == 0L && (a.rent ?: 0L) == 0L) ||
                        ((b.deposit ?: 0L) == 0L && (b.rent ?: 0L) == 0L))
                        return need("برای هر آگهی دست‌کم یک مبلغ رهن یا اجاره وارد کنید.")
                    val vals = listOf(a, b)
                    if (vals.any { (it.rent ?: 0L) > (Long.MAX_VALUE - (it.deposit ?: 0L)) / conversion })
                        return need("مبلغ واردشده بیش از حد مجاز است.")
                } else if (a.price == null || b.price == null) {
                    return need("قیمت هر دو آگهی را وارد کنید.")
                }
                val v = SmartToolsEngine.compareProperties(a, b, isRentCompare, conversion)
                if (v.a == null || v.b == null)
                    return need("اطلاعات کافی برای مقایسه وجود ندارد.")
                ready("مقایسه قیمت هر متر",
                    listOf("آگهی الف" to money(v.a.perSqm),
                        "آگهی ب" to money(v.b.perSqm),
                        "نتیجه" to (v.verdict ?: "داده کافی نیست"),
                        "اختلاف" to (v.diffPct?.let { "${kotlin.math.abs(it)}٪" } ?: "—")),
                    2,
                    if (isRentCompare) "مبنای مقایسه: رهن کامل معادل به ازای هر متر."
                    else "مبنای مقایسه: قیمت فروش هر مترمربع.")
            }
            SmartToolId.AreaPrice -> {
                val pps = positive("pps")
                val area = positiveNumber("area")
                val total = positive("total")
                if (listOf(pps, area, total).count { it != null } < 2)
                    return need("از بین قیمت هر متر، متراژ و قیمت کل، حداقل دو مقدار وارد کنید.")
                val result = SmartToolsEngine.areaPriceCalc(
                    pricePerSqm = pps?.toDouble(), area = area, totalPrice = total,
                ) ?: return need("ورودی‌ها معتبر نیستند.")
                ready("محاسبه متراژ و قیمت",
                    listOfNotNull(
                        result.pricePerSqm?.toLong()?.let { "قیمت هر متر" to money(it) },
                        result.area?.let { "متراژ" to "${it} مترمربع" },
                        result.totalPrice?.let { "قیمت کل" to money(it) },
                    ), 0, "نتیجه بر اساس داده‌های واردشده توسط شماست.")
            }
            SmartToolId.Discount -> {
                val price = positive("price") ?: return need("قیمت اولیه را وارد کنید.")
                val discount = pct("pct") ?: return need("درصد تخفیف باید بین ۰ تا ۱۰۰ باشد.")
                val v = SmartToolsEngine.discountCalc(price, discount)
                ready("نتیجه مذاکره",
                    listOf("قیمت نهایی" to money(v.finalPrice),
                        "مبلغ تخفیف" to money(v.savings),
                        "درصد تخفیف" to "${v.discountPct}٪"),
                    0)
            }
            SmartToolId.SalesCommission -> {
                val price = positive("price") ?: return need("قیمت نهایی فروش را وارد کنید.")
                val buyer = pct("buyer") ?: return need("درصد کمیسیون خریدار باید بین ۰ تا ۱۰۰ باشد.")
                val seller = pct("seller") ?: return need("درصد کمیسیون فروشنده باید بین ۰ تا ۱۰۰ باشد.")
                val v = SmartToolsEngine.commissionCalc(price, buyer, seller)
                ready("برآورد کمیسیون فروش",
                    listOf("جمع کمیسیون" to money(v.totalCommission),
                        "سهم خریدار" to money(v.buyerCommission),
                        "سهم فروشنده" to money(v.sellerCommission)),
                    0, "نرخ‌ها قابل ویرایش هستند؛ مالیات و تعرفه قانونی در این برآورد لحاظ نشده‌اند.")
            }
            SmartToolId.RentCommission -> {
                val rent = positive("rent") ?: return need("اجاره ماهانه را وارد کنید.")
                val tenant = pct("tenant") ?: return need("سهم مستأجر باید بین ۰ تا ۱۰۰ باشد.")
                val landlord = pct("landlord") ?: return need("سهم مالک باید بین ۰ تا ۱۰۰ باشد.")
                val v = SmartToolsEngine.rentCommissionCalc(rent, tenant, landlord)
                ready("برآورد کمیسیون اجاره",
                    listOf("جمع کمیسیون" to money(v.totalCommission),
                        "سهم مستأجر" to money(v.tenantCommission),
                        "سهم مالک" to money(v.landlordCommission)),
                    0, "این محاسبه تخمینی است و جایگزین تعرفه قانونی روز نیست.")
            }
            SmartToolId.Budget -> {
                val budget = positive("budget") ?: return need("بودجه مشتری را وارد کنید.")
                val pps = positive("pps")?.toDouble()
                val area = positiveNumber("area")
                if (pps == null && area == null)
                    return need("قیمت هر متر یا متراژ موردنظر را وارد کنید.")
                val v = SmartToolsEngine.budgetCalc(budget, pps, area)
                when (v.mode) {
                    "max_area" -> ready("توان خرید مشتری",
                        listOf("حداکثر متراژ" to "${v.maxArea} مترمربع",
                            "بودجه" to money(v.budget)), 0)
                    "required_pps" -> ready("قیمت هر متر قابل خرید",
                        listOf("حداکثر قیمت هر متر" to money(v.requiredPps ?: 0L),
                            "بودجه" to money(v.budget)), 0)
                    "affordability" -> ready("بررسی بودجه",
                        listOf("قیمت ملک" to money(v.totalPrice ?: 0L),
                            "بودجه مشتری" to money(v.budget),
                            "وضعیت" to if (v.affordable == true) "در محدوده بودجه" else "بالاتر از بودجه",
                            if (v.affordable == true) "بودجه باقی‌مانده" to money(v.surplus ?: 0L)
                            else "کمبود بودجه" to money(v.shortfall ?: 0L)), 2)
                    else -> need("بودجه و مشخصات ملک را بررسی کنید.")
                }
            }
            else -> need("این ابزار برای محاسبه به داده زنده فایلینگ نیاز دارد.")
        }
    }

    /** Supports Persian and Arabic numerals and decimal separators. */
    private fun parseNumber(raw: String?): String {
        val source = (raw ?: "").trim()
        val digits = buildString(source.length) {
            for (ch in source) {
                append(when (ch) {
                    in '۰'..'۹' -> '0' + (ch - '۰')
                    in '٠'..'٩' -> '0' + (ch - '٠')
                    '٫' -> '.'
                    ',' , '٬', '،', ' ', '\u00A0' -> continue
                    else -> ch
                })
            }
        }
        return digits
    }
}
