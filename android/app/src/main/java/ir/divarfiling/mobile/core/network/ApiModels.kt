package ir.divarfiling.mobile.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
object EmptyDto

@Serializable
data class ApiResponse<T>(
    val ok: Boolean,
    val data: T? = null,
    val error: String? = null,
    val code: String? = null,
    val meta: ApiMeta? = null,
)

@Serializable
data class ApiMeta(
    val page: Int? = null,
    val total: Int? = null,
    @SerialName("page_size") val pageSize: Int? = null,
    val neighborhoods: List<String> = emptyList(),
    val sort: String? = null,
    val stats: SupportTicketStatsDto? = null,
    @SerialName("archive_kpi") val archiveKpi: ArchiveKpiDto? = null,
    val streets: List<String>? = null,
    @SerialName("street_counts") val streetCounts: Map<String, Int> = emptyMap(),
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
)

@Serializable
data class LoginData(
    val access: String,
    val refresh: String,
    @SerialName("expires_in") val expiresIn: Long? = null,
    val user: UserDto,
)

@Serializable
data class UserDto(
    val id: Long,
    @SerialName("full_name") val fullName: String,
    val phone: String? = null,
    @SerialName("agency_name") val agencyName: String? = null,
    @SerialName("phone_verified") val phoneVerified: Boolean = true,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("avatar_key") val avatarKey: String? = null,
    @SerialName("has_custom_avatar") val hasCustomAvatar: Boolean = false,
)

@Serializable
data class RefreshRequest(val refresh: String)

@Serializable
data class RefreshData(
    val access: String,
    val refresh: String? = null,
    @SerialName("expires_in") val expiresIn: Long? = null,
)

@Serializable
data class DeviceRegisterRequest(
    @SerialName("device_id") val deviceId: String,
    @SerialName("device_model") val deviceModel: String,
    @SerialName("os_version") val osVersion: String,
    @SerialName("app_version") val appVersion: String,
    @SerialName("fcm_token") val fcmToken: String = "",
)

@Serializable
data class DeviceFcmPatchRequest(
    @SerialName("fcm_token") val fcmToken: String,
)

@Serializable
data class LocalReminderDeliveredRequest(
    @SerialName("reminder_id") val reminderId: Long,
)

@Serializable
data class DeviceRegisterData(
    @SerialName("device_id") val deviceId: String,
  val license: LicenseDto? = null,
)

@Serializable
data class LicenseDto(
    val valid: Boolean = false,
    val plan: String? = null,
    @SerialName("mobile_extract_enabled") val mobileExtractEnabled: Boolean = false,
    @SerialName("expires_at") val expiresAt: String? = null,
    val features: LicenseFeaturesDto? = null,
)

@Serializable
data class LicenseFeaturesDto(
    @SerialName("crm_mobile") val crmMobile: Boolean = true,
    @SerialName("filing_view") val filingView: Boolean = true,
    @SerialName("light_extract") val lightExtract: Boolean = false,
    val map: Boolean = true,
    val push: Boolean = true,
)

@Serializable
data class LicenseStatusData(
    val valid: Boolean,
    val plan: String? = null,
    val features: LicenseFeaturesDto? = null,
    @SerialName("expires_at") val expiresAt: String? = null,
    @SerialName("days_remaining") val daysRemaining: Int? = null,
    @SerialName("expiring_soon") val expiringSoon: Boolean = false,
    @SerialName("license_id") val licenseId: Long? = null,
    val status: String? = null,
    @SerialName("can_renew") val canRenew: Boolean = false,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("purchased_at") val purchasedAt: String? = null,
)

@Serializable
data class OtpRequestBody(
    val phone: String,
    val purpose: String,
)

@Serializable
data class OtpVerifyBody(
    val phone: String,
    val purpose: String,
    val code: String,
)

@Serializable
data class OtpChallengeData(
    val phone: String? = null,
    @SerialName("phone_display") val phoneDisplay: String? = null,
    val purpose: String? = null,
    @SerialName("expires_in") val expiresIn: Int? = null,
    @SerialName("resend_in") val resendIn: Int? = null,
    @SerialName("challenge_token") val challengeToken: String? = null,
)

@Serializable
data class PasswordCompleteRequest(
    val phone: String,
    @SerialName("challenge_token") val challengeToken: String,
    val password: String,
    @SerialName("password_confirm") val passwordConfirm: String,
)

@Serializable
data class ExportPasswordRequest(val password: String)

@Serializable
data class ExportOtpVerifyRequest(
    @SerialName("password_challenge") val passwordChallenge: String,
    val code: String,
)

@Serializable
data class ExportResendOtpRequest(
    @SerialName("password_challenge") val passwordChallenge: String,
)

@Serializable
data class ExportSecurityChallengeData(
    @SerialName("phone_display") val phoneDisplay: String? = null,
    @SerialName("expires_in") val expiresIn: Int? = null,
    @SerialName("resend_in") val resendIn: Int? = null,
    @SerialName("password_challenge") val passwordChallenge: String? = null,
    @SerialName("debug_code") val debugCode: String? = null,
)

@Serializable
data class ExportSecurityTokenData(
    @SerialName("export_token") val exportToken: String,
    @SerialName("expires_in") val expiresIn: Long? = null,
    @SerialName("phone_display") val phoneDisplay: String? = null,
)

@Serializable
data class ShopPlanFeatureDto(
    val text: String,
    val icon: String = "fa-check",
)

@Serializable
data class ShopPlanDto(
    val id: Long,
    val name: String,
    @SerialName("plan_type") val planType: String? = null,
    @SerialName("duration_days") val durationDays: Int? = null,
    @SerialName("duration_label") val durationLabel: String? = null,
    val tagline: String? = null,
    val features: List<ShopPlanFeatureDto> = emptyList(),
    @SerialName("original_price") val originalPrice: Long? = null,
    @SerialName("final_price") val finalPrice: Long? = null,
    @SerialName("discount_amount") val discountAmount: Long? = null,
    @SerialName("has_discount") val hasDiscount: Boolean = false,
    @SerialName("is_featured") val isFeatured: Boolean = false,
    @SerialName("offer_badge") val offerBadge: String? = null,
    @SerialName("allow_bulk_purchase") val allowBulkPurchase: Boolean = false,
    @SerialName("min_quantity") val minQuantity: Int = 1,
    @SerialName("max_quantity") val maxQuantity: Int = 1,
    @SerialName("unit_original_price") val unitOriginalPrice: Long? = null,
    @SerialName("unit_final_price") val unitFinalPrice: Long? = null,
    @SerialName("base_unit_price") val baseUnitPrice: Long? = null,
    @SerialName("effective_unit_price") val effectiveUnitPrice: Long? = null,
    @SerialName("bulk_discount_percent") val bulkDiscountPercent: Int = 0,
    @SerialName("repeat_discount_percent") val repeatDiscountPercent: Int = 0,
    @SerialName("applied_discount_percent") val appliedDiscountPercent: Int = 0,
    @SerialName("applied_discount_reason") val appliedDiscountReason: String? = null,
    @SerialName("licenses_count") val licensesCount: Int? = null,
    @SerialName("total_activation_slots") val totalActivationSlots: Int? = null,
    @SerialName("purchase_blocked") val purchaseBlocked: Boolean = false,
    @SerialName("purchase_block_message") val purchaseBlockMessage: String? = null,
    @SerialName("purchase_block_reason") val purchaseBlockReason: String? = null,
    @SerialName("agency_pricing_version") val agencyPricingVersion: Int = 1,
    @SerialName("agency_target_discount_percent") val agencyTargetDiscountPercent: Int = 0,
)

@Serializable
data class RenewableLicenseDto(
    @SerialName("license_id") val licenseId: Long,
    val plan: String? = null,
    @SerialName("expires_at") val expiresAt: String? = null,
    @SerialName("is_expired") val isExpired: Boolean = false,
)

@Serializable
data class ShopPlansData(
    @SerialName("product_slug") val productSlug: String? = null,
    @SerialName("product_name") val productName: String? = null,
    val plans: List<ShopPlanDto> = emptyList(),
    @SerialName("renewable_license") val renewableLicense: RenewableLicenseDto? = null,
    @SerialName("phone_verified") val phoneVerified: Boolean = true,
)

@Serializable
data class ShopCheckoutRequest(
    @SerialName("plan_id") val planId: Long,
    @SerialName("renew_license_id") val renewLicenseId: Long? = null,
    @SerialName("discount_code") val discountCode: String? = null,
    val quantity: Int = 1,
    @SerialName("expected_amount") val expectedAmount: Long? = null,
)

@Serializable
data class ShopDiscountPreviewRequest(
    @SerialName("plan_id") val planId: Long,
    @SerialName("discount_code") val discountCode: String = "",
    val quantity: Int = 1,
    @SerialName("for_renewal") val forRenewal: Boolean = false,
)

@Serializable
data class ShopDiscountPreviewData(
    @SerialName("plan_id") val planId: Long? = null,
    val quantity: Int = 1,
    val code: String? = null,
    @SerialName("unit_original_price") val unitOriginalPrice: Long? = null,
    @SerialName("unit_final_price") val unitFinalPrice: Long? = null,
    @SerialName("base_unit_price") val baseUnitPrice: Long? = null,
    @SerialName("effective_unit_price") val effectiveUnitPrice: Long? = null,
    @SerialName("original_price") val originalPrice: Long? = null,
    @SerialName("base_final_price") val baseFinalPrice: Long? = null,
    @SerialName("discount_amount") val discountAmount: Long? = null,
    @SerialName("code_discount_amount") val codeDiscountAmount: Long? = null,
    @SerialName("final_price") val finalPrice: Long? = null,
    @SerialName("total_price") val totalPrice: Long? = null,
    @SerialName("bulk_discount_percent") val bulkDiscountPercent: Int = 0,
    @SerialName("repeat_discount_percent") val repeatDiscountPercent: Int = 0,
    @SerialName("applied_discount_percent") val appliedDiscountPercent: Int = 0,
    @SerialName("applied_discount_reason") val appliedDiscountReason: String? = null,
    @SerialName("licenses_count") val licensesCount: Int? = null,
    @SerialName("total_activation_slots") val totalActivationSlots: Int? = null,
    @SerialName("has_discount") val hasDiscount: Boolean = false,
    @SerialName("for_renewal") val forRenewal: Boolean = false,
    @SerialName("agency_pricing_version") val agencyPricingVersion: Int = 1,
    @SerialName("agency_target_discount_percent") val agencyTargetDiscountPercent: Int = 0,
)

@Serializable
data class ShopCheckoutData(
    @SerialName("order_id") val orderId: String,
    val status: String? = null,
    val amount: Long? = null,
    val quantity: Int = 1,
    @SerialName("plan_name") val planName: String? = null,
    @SerialName("pay_url") val payUrl: String? = null,
    val reused: Boolean = false,
    @SerialName("return_scheme") val returnScheme: String? = null,
)

@Serializable
data class ShopOrderStatusData(
    @SerialName("order_id") val orderId: String,
    val status: String,
    val amount: Long? = null,
    @SerialName("plan_name") val planName: String? = null,
    @SerialName("paid_at") val paidAt: String? = null,
    @SerialName("is_renewal") val isRenewal: Boolean = false,
)

@Serializable
data class ProfileUpdateRequest(
    @SerialName("full_name") val fullName: String? = null,
    val phone: String? = null,
)

@Serializable
data class ProfileAvatarKeyRequest(
    @SerialName("avatar_key") val avatarKey: String,
)

@Serializable
data class NotificationPrefsDto(
    @SerialName("crm_reminders") val crmReminders: Boolean = true,
    @SerialName("today_digest") val todayDigest: Boolean = true,
    @SerialName("customer_match") val customerMatch: Boolean = true,
    @SerialName("extract_complete") val extractComplete: Boolean = true,
    @SerialName("extract_schedule_due") val extractScheduleDue: Boolean = true,
    @SerialName("overdue_followup") val overdueFollowup: Boolean = true,
    @SerialName("license_alerts") val licenseAlerts: Boolean = true,
    @SerialName("announcements") val announcements: Boolean = true,
    @SerialName("digest_hour") val digestHour: Int = 8,
)

@Serializable
data class ReminderLocalDeliveredRequest(
    @SerialName("reminder_id") val reminderId: Long,
)

@Serializable
data class ArchiveDueStatusDto(
    val tier: Int = 6,
    val tone: String = "none",
    val color: String = "#6b7280",
    @SerialName("days_delta") val daysDelta: Int? = null,
    val label: String = "",
    val jalali: String = "",
)

@Serializable
data class ArchiveKpiDto(
    @SerialName("archive_total") val archiveTotal: Int = 0,
    @SerialName("archive_past_due") val archivePastDue: Int = 0,
    @SerialName("archive_due_today") val archiveDueToday: Int = 0,
    @SerialName("archive_due_week") val archiveDueWeek: Int = 0,
)

@Serializable
data class ContactDto(
    val id: Long,
    @SerialName("full_name") val fullName: String,
    val phone: String? = null,
    @SerialName("customer_type") val customerType: String? = null,
    val status: String? = null,
    val source: String? = null,
    val priority: String? = null,
    val tags: String? = null,
    val budget: Long? = null,
    @SerialName("budget_min") val budgetMin: Long? = null,
    @SerialName("budget_max") val budgetMax: Long? = null,
    @SerialName("deposit_min") val depositMin: Long? = null,
    @SerialName("deposit_max") val depositMax: Long? = null,
    @SerialName("rent_min") val rentMin: Long? = null,
    @SerialName("rent_max") val rentMax: Long? = null,
    @SerialName("property_type") val propertyType: String? = null,
    @SerialName("property_types") val propertyTypes: List<String> = emptyList(),
    @SerialName("min_area") val minArea: Int? = null,
    @SerialName("max_area") val maxArea: Int? = null,
    val rooms: String? = null,
    val areas: String? = null,
    val streets: String? = null,
    val notes: String? = null,
    @SerialName("next_follow_up_at") val nextFollowUpAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("match_eligible") val matchEligible: Boolean = false,
    @SerialName("is_builder") val isBuilder: Boolean = false,
    @SerialName("builder_buy_property_types") val builderBuyPropertyTypes: String? = null,
    @SerialName("builder_buy_budget_min") val builderBuyBudgetMin: Long? = null,
    @SerialName("builder_buy_budget_max") val builderBuyBudgetMax: Long? = null,
    @SerialName("builder_buy_areas") val builderBuyAreas: String? = null,
    @SerialName("builder_buy_min_area") val builderBuyMinArea: Int? = null,
    @SerialName("builder_buy_max_area") val builderBuyMaxArea: Int? = null,
    @SerialName("rooms_min") val roomsMin: Int? = null,
    @SerialName("rooms_max") val roomsMax: Int? = null,
    @SerialName("year_min") val yearMin: Int? = null,
    @SerialName("year_max") val yearMax: Int? = null,
    @SerialName("floor_min") val floorMin: Int? = null,
    @SerialName("floor_max") val floorMax: Int? = null,
    @SerialName("want_parking") val wantParking: Boolean = false,
    @SerialName("want_storage") val wantStorage: Boolean = false,
    @SerialName("want_elevator") val wantElevator: Boolean = false,
    val email: String? = null,
    @SerialName("phone_alt") val phoneAlt: String? = null,
    val city: String? = null,
    val district: String? = null,
    val job: String? = null,
    val gender: String? = null,
    @SerialName("company_name") val companyName: String? = null,
    @SerialName("national_id") val nationalId: String? = null,
    @SerialName("lease_deadline") val leaseDeadline: String? = null,
    val address: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("matching_tolerance_percent") val matchingTolerancePercent: Int? = null,
    @SerialName("social_links") val socialLinks: Map<String, String> = emptyMap(),
    @SerialName("active_channels") val activeChannels: List<String> = emptyList(),
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("avatar_key") val avatarKey: String? = null,
    @SerialName("is_archived") val isArchived: Boolean = false,
    @SerialName("archived_at") val archivedAt: String? = null,
    @SerialName("archive_reason") val archiveReason: String? = null,
    @SerialName("archive_reactivation_due") val archiveReactivationDue: String? = null,
    @SerialName("archive_due_status") val archiveDueStatus: ArchiveDueStatusDto? = null,
    @SerialName("display_status") val displayStatus: String? = null,
    @SerialName("last_communication_status") val lastCommunicationStatus: String? = null,
)

@Serializable
data class PropertyMatchDto(
    val source: String,
    val score: Int = 0,
    val title: String? = null,
    val image: String? = null,
    @SerialName("price_label") val priceLabel: String? = null,
    val neighborhood: String? = null,
    val city: String? = null,
    val area: Double? = null,
    val rooms: String? = null,
    val link: String? = null,
    val token: String? = null,
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("listing_id") val listingId: Long? = null,
    @SerialName("property_type") val propertyType: String? = null,
    @SerialName("match_intent") val matchIntent: String? = null,
    @SerialName("intent_label") val intentLabel: String? = null,
    val reasons: List<String> = emptyList(),
    @SerialName("internal_url") val internalUrl: String? = null,
    @SerialName("public_share_url") val publicShareUrl: String? = null,
    @SerialName("require_active") val requireActive: Boolean = false,
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    val images: List<String> = emptyList(),
    @SerialName("source_health") val sourceHealth: ListingSourceHealthDto? = null,
    @SerialName("source_status") val sourceStatus: String? = null,
)

@Serializable
data class ContactMatchGroupDto(
    val id: String = "",
    val title: String = "",
    val hint: String? = null,
    @SerialName("match_intent") val matchIntent: String? = null,
    @SerialName("crm_matches") val crmMatches: List<PropertyMatchDto> = emptyList(),
    @SerialName("divar_matches") val divarMatches: List<PropertyMatchDto> = emptyList(),
    @SerialName("total_count") val totalCount: Int = 0,
    @SerialName("crm_total_count") val crmTotalCount: Int = 0,
    @SerialName("divar_total_count") val divarTotalCount: Int = 0,
    @SerialName("crm_page") val crmPage: Int = 1,
    @SerialName("divar_page") val divarPage: Int = 1,
    @SerialName("crm_has_more") val crmHasMore: Boolean = false,
    @SerialName("divar_has_more") val divarHasMore: Boolean = false,
)

@Serializable
data class ContactMatchesData(
    val eligible: Boolean = false,
    val message: String? = null,
    @SerialName("is_builder") val isBuilder: Boolean = false,
    @SerialName("divar_locked") val divarLocked: Boolean = false,
    @SerialName("match_groups") val matchGroups: List<ContactMatchGroupDto> = emptyList(),
    @SerialName("crm_matches") val crmMatches: List<PropertyMatchDto> = emptyList(),
    @SerialName("divar_matches") val divarMatches: List<PropertyMatchDto> = emptyList(),
    @SerialName("total_count") val totalCount: Int = 0,
    @SerialName("crm_total_count") val crmTotalCount: Int = 0,
    @SerialName("divar_total_count") val divarTotalCount: Int = 0,
    @SerialName("crm_page") val crmPage: Int = 1,
    @SerialName("divar_page") val divarPage: Int = 1,
    @SerialName("match_page_size") val matchPageSize: Int = 0,
    @SerialName("crm_has_more") val crmHasMore: Boolean = false,
    @SerialName("divar_has_more") val divarHasMore: Boolean = false,
    @SerialName("matching_tolerance_percent") val matchingTolerancePercent: Int? = null,
)

@Serializable
data class ContactSuggestRequest(
    val matches: List<PropertyMatchDto>,
    val note: String? = null,
    @SerialName("require_public_links") val requirePublicLinks: Boolean = false,
    @SerialName("require_all") val requireAll: Boolean = false,
)

@Serializable
data class ContactPortfolioShareItem(
    val source: String,
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("listing_id") val listingId: Long? = null,
)

@Serializable
data class ContactPortfolioShareRequest(val items: List<ContactPortfolioShareItem>)

@Serializable
data class ContactPortfolioShareResponse(val text: String, val count: Int)

@Serializable
data class ContactSuggestResponse(
    @SerialName("suggested_count") val suggestedCount: Int = 0,
    @SerialName("whatsapp_text") val whatsappText: String? = null,
    @SerialName("public_url") val publicUrl: String? = null,
    val suggestions: List<ContactSuggestionItemDto> = emptyList(),
)

@Serializable
data class ContactSuggestionItemDto(
    @SerialName("customer_id") val customerId: Long = 0,
    val name: String? = null,
    val phone: String? = null,
    @SerialName("whatsapp_text") val whatsappText: String? = null,
    @SerialName("whatsapp_url") val whatsappUrl: String? = null,
    @SerialName("active_channels") val activeChannels: List<String> = emptyList(),
    @SerialName("social_links") val socialLinks: Map<String, String> = emptyMap(),
)

@Serializable
data class ContactCreateRequest(
    @SerialName("full_name") val fullName: String,
    val phone: String,
    val source: String = "موبایل",
    @SerialName("customer_type") val customerType: String = "سرنخ",
)

@Serializable
data class QuickLeadRequest(
    @SerialName("full_name") val fullName: String,
    val phone: String,
    val source: String = "موبایل",
    @SerialName("customer_type") val customerType: String? = null,
)

@Serializable
data class PostCallResolveRequest(
    val phone: String,
)

@Serializable
data class PostCallFollowUpBriefDto(
    val at: String? = null,
    val summary: String = "",
)

@Serializable
data class PostCallContactBriefDto(
    val id: Long,
    @SerialName("full_name") val fullName: String,
    val phone: String = "",
    @SerialName("customer_type") val customerType: String = "",
    val status: String = "",
    @SerialName("last_follow_up") val lastFollowUp: PostCallFollowUpBriefDto? = null,
    @SerialName("areas_summary") val areasSummary: String = "",
    @SerialName("budget_summary") val budgetSummary: String = "",
)

@Serializable
data class PostCallResolveData(
    val status: String,
    val phone: String = "",
    val contact: PostCallContactBriefDto? = null,
    val contacts: List<PostCallContactBriefDto> = emptyList(),
)

@Serializable
data class CrmNeighborhoodsData(
    val neighborhoods: List<String> = emptyList(),
    val streets: List<String> = emptyList(),
)

@Serializable
data class TodayData(
    val date: String? = null,
    val overdue: List<TodayItemDto> = emptyList(),
    val today: List<TodayItemDto> = emptyList(),
    val done: List<TodayItemDto> = emptyList(),
    val stats: TodayStatsDto? = null,
)

@Serializable
data class TodayItemDto(
    val type: String? = null,
    val contact: ContactDto? = null,
    val reminder: ReminderDto? = null,
)

@Serializable
data class TodayStatsDto(
    val total: Int = 0,
    val done: Int = 0,
)

@Serializable
data class ReminderDto(
    val id: Long? = null,
    val title: String,
    val note: String = "",
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("contact_name") val contactName: String = "",
    @SerialName("due_at") val dueAt: String? = null,
    val done: Boolean = false,
    val token: String = "",
    val recurrence: String = "",
    @SerialName("series_id") val seriesId: Long? = null,
)

@Serializable
data class DatasetDto(
    val id: String,
    val name: String,
    val source: String? = null,
    @SerialName("transaction_type") val transactionType: String? = null,
    @SerialName("subcategory") val subcategory: String? = null,
    val category: String? = null,
    val city: String? = null,
    val district: String? = null,
    @SerialName("item_count") val itemCount: Int = 0,
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("thumbnail_urls") val thumbnailUrls: List<String> = emptyList(),
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("last_opened_at") val lastOpenedAt: String? = null,
    @SerialName("genuine_personal_count") val genuinePersonalCount: Int = 0,
    @SerialName("disguised_consultant_count") val disguisedConsultantCount: Int = 0,
    @SerialName("consultant_count") val consultantCount: Int = 0,
    @SerialName("personal_other_count") val personalOtherCount: Int = 0,
    @SerialName("original_filename") val originalFilename: String? = null,
    @SerialName("file_format") val fileFormat: String? = null,
)

@Serializable
data class DatasetRenameRequest(
    val name: String,
)

@Serializable
data class DatasetMutationResponse(
    val dataset: DatasetDto? = null,
    @SerialName("deleted_count") val deletedCount: Int = 0,
)

@Serializable
data class ListingRetentionDto(
    val status: String = "normal",
    @SerialName("last_activity_at") val lastActivityAt: String? = null,
    @SerialName("scheduled_deletion_at") val scheduledDeletionAt: String? = null,
    @SerialName("days_remaining") val daysRemaining: Int? = null,
    @SerialName("retention_days") val retentionDays: Int? = null,
    @SerialName("is_protected") val isProtected: Boolean = false,
    @SerialName("protection_reason") val protectionReason: String? = null,
)

@Serializable
data class ListingSourceHealthDto(
    val status: String = "unchecked",
    @SerialName("last_checked_at") val lastCheckedAt: String? = null,
)

@Serializable
data class ListingDto(
    val token: String,
    val title: String? = null,
    val price: Long? = null,
    val deposit: Long? = null,
    val rent: Long? = null,
    val area: Int? = null,
    val rooms: Int? = null,
    val district: String? = null,
    val city: String? = null,
    @SerialName("location_summary") val locationSummary: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("share_link") val shareLink: String? = null,
    @SerialName("advertiser_type") val advertiserType: String? = null,
    @SerialName("advertiser_signal") val advertiserSignal: String? = null,
    @SerialName("advertiser_signal_label") val advertiserSignalLabel: String? = null,
    @SerialName("business_type") val businessType: String? = null,
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("dataset_id") val datasetId: String? = null,
    @SerialName("dataset_name") val datasetName: String? = null,
    @SerialName("price_per_sqm") val pricePerSqm: Long? = null,
    @SerialName("year_built") val yearBuilt: String? = null,
    val floor: String? = null,
    @SerialName("transaction_type") val transactionType: String? = null,
    @SerialName("feature_highlights") val featureHighlights: List<String> = emptyList(),
    @SerialName("scraped_at") val scrapedAt: String? = null,
    @SerialName("unit_status") val unitStatus: String? = null,
    @SerialName("has_parking") val hasParking: Boolean? = null,
    @SerialName("has_storage") val hasStorage: Boolean? = null,
    @SerialName("has_elevator") val hasElevator: Boolean? = null,
    @SerialName("value_score") val valueScore: Double? = null,
    @SerialName("market_tier") val marketTier: String? = null,
    val verdict: String? = null,
    @SerialName("is_added_to_personal") val isAddedToPersonal: Boolean = false,
    @SerialName("personal_property_id") val personalPropertyId: Long? = null,
    val retention: ListingRetentionDto? = null,
    @SerialName("source_health") val sourceHealth: ListingSourceHealthDto? = null,
)

@Serializable
data class ExtractionUploadRequest(
    val filters: ExtractionFiltersDto,
    @SerialName("started_at") val startedAt: String,
    @SerialName("finished_at") val finishedAt: String,
    val items: List<ExtractionItemDto>,
    @SerialName("run_id") val runId: Long? = null,
    @SerialName("schedule_id") val scheduleId: Long? = null,
)

@Serializable
data class ExtractionFiltersDto(
    @SerialName("city_id") val cityId: String,
    @SerialName("city_name") val cityName: String? = null,
    @SerialName("district_ids") val districtIds: List<String> = emptyList(),
    val category: String,
    val sort: String = "sort_date",
    @SerialName("max_items") val maxItems: Int,
    @SerialName("price_min") val priceMin: Long? = null,
    @SerialName("price_max") val priceMax: Long? = null,
    @SerialName("deposit_min") val depositMin: Long? = null,
    @SerialName("deposit_max") val depositMax: Long? = null,
    @SerialName("rent_min") val rentMin: Long? = null,
    @SerialName("rent_max") val rentMax: Long? = null,
    @SerialName("area_min") val areaMin: Int? = null,
    @SerialName("area_max") val areaMax: Int? = null,
    @SerialName("year_min") val yearMin: Int? = null,
    @SerialName("year_max") val yearMax: Int? = null,
    val rooms: List<String> = emptyList(),
    @SerialName("advertiser_filter") val advertiserFilter: String = "all",
    @SerialName("district_names") val districtNames: List<String> = emptyList(),
    @SerialName("province_name") val provinceName: String? = null,
    @SerialName("category_label") val categoryLabel: String? = null,
    @SerialName("transaction_type_label") val transactionTypeLabel: String? = null,
    @SerialName("output_name_hint") val outputNameHint: String? = null,
    @SerialName("search_query") val searchQuery: String? = null,
    @SerialName("source_client") val sourceClient: String = "android_light",
)

@Serializable
data class ExtractionItemDto(
    val token: String,
    val raw: JsonElement,
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("image_urls") val imageUrls: List<String> = emptyList(),
)

@Serializable
data class ExtractionUploadData(
    @SerialName("dataset_id") val datasetId: String,
    @SerialName("dataset_name") val datasetName: String? = null,
    @SerialName("ingested_count") val ingestedCount: Int,
    @SerialName("skipped_count") val skippedCount: Int = 0,
    @SerialName("created_count") val createdCount: Int = 0,
    @SerialName("updated_count") val updatedCount: Int = 0,
    @SerialName("duplicate_count") val duplicateCount: Int = 0,
    @SerialName("genuine_personal_count") val genuinePersonalCount: Int = 0,
    @SerialName("disguised_consultant_count") val disguisedConsultantCount: Int = 0,
    @SerialName("dataset_merged") val datasetMerged: Boolean = false,
    @SerialName("total_in_dataset") val totalInDataset: Int = 0,
)

@Serializable
data class ExtractionLimitsData(
    @SerialName("max_items") val maxItems: Int = 500,
    @SerialName("max_concurrent_hint") val maxConcurrentHint: Int = 2,
    @SerialName("extractions_today") val extractionsToday: Int = 0,
    @SerialName("extractions_daily_limit") val extractionsDailyLimit: Int = 10,
    @SerialName("can_extract_now") val canExtractNow: Boolean = true,
    @SerialName("remaining_today") val remainingToday: Int = 10,
)

@Serializable
data class ExtractionScheduleDto(
    val id: Long,
    val title: String,
    @SerialName("is_enabled") val isEnabled: Boolean = true,
    @SerialName("interval_hours") val intervalHours: Double = 6.0,
    val filters: ExtractionFiltersDto = ExtractionFiltersDto(cityId = "1", category = "apartment-rent", maxItems = 50),
    @SerialName("max_items") val maxItems: Int = 50,
    @SerialName("next_run_at") val nextRunAt: String? = null,
    @SerialName("last_run_at") val lastRunAt: String? = null,
    @SerialName("last_status") val lastStatus: String? = null,
    @SerialName("last_error") val lastError: String? = null,
    @SerialName("last_dataset_id") val lastDatasetId: String? = null,
    @SerialName("run_count") val runCount: Int = 0,
    @SerialName("consecutive_failures") val consecutiveFailures: Int = 0,
    @SerialName("primary_device_id") val primaryDeviceId: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class ExtractionRunDto(
    val id: Long,
    @SerialName("schedule_id") val scheduleId: Long? = null,
    val status: String? = null,
    val trigger: String? = null,
    val filters: ExtractionFiltersDto? = null,
    @SerialName("dataset_id") val datasetId: String? = null,
    @SerialName("ingested_count") val ingestedCount: Int = 0,
    @SerialName("created_count") val createdCount: Int = 0,
    @SerialName("updated_count") val updatedCount: Int = 0,
    @SerialName("skipped_count") val skippedCount: Int = 0,
    val error: String? = null,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("finished_at") val finishedAt: String? = null,
)

@Serializable
data class ExtractionScheduleCreateRequest(
    val title: String = "",
    @SerialName("interval_hours") val intervalHours: Double = 6.0,
    val filters: ExtractionFiltersDto,
    @SerialName("max_items") val maxItems: Int = 50,
    @SerialName("is_enabled") val isEnabled: Boolean = true,
)

@Serializable
data class ExtractionScheduleUpdateRequest(
    val title: String? = null,
    @SerialName("interval_hours") val intervalHours: Double? = null,
    val filters: ExtractionFiltersDto? = null,
    @SerialName("max_items") val maxItems: Int? = null,
    @SerialName("is_enabled") val isEnabled: Boolean? = null,
)

@Serializable
data class ExtractionRunFailRequest(
    val error: String = "",
)

@Serializable
data class ScheduleRunStartData(
    val run: ExtractionRunDto,
    val schedule: ExtractionScheduleDto? = null,
    val filters: ExtractionFiltersDto,
)

@Serializable
data class DashboardData(
    val stats: DashboardStatsDto = DashboardStatsDto(),
    @SerialName("today_preview") val todayPreview: List<TodayItemDto> = emptyList(),
    val notifications: List<NotificationDto> = emptyList(),
    @SerialName("notifications_unread") val notificationsUnread: Int = 0,
    @SerialName("latest_datasets") val latestDatasets: List<DatasetDto> = emptyList(),
    val license: LicenseStatusData? = null,
)

@Serializable
data class DashboardStatsDto(
    val contacts: Int = 0,
    @SerialName("contacts_new") val contactsNew: Int = 0,
    @SerialName("contacts_in_progress") val contactsInProgress: Int = 0,
    val deals: Int = 0,
    val properties: Int = 0,
    @SerialName("new_files_today") val newFilesToday: Int = 0,
    @SerialName("today_tasks_total") val todayTasksTotal: Int = 0,
    @SerialName("today_tasks_done") val todayTasksDone: Int = 0,
    @SerialName("overdue_count") val overdueCount: Int = 0,
    @SerialName("active_reminders") val activeReminders: Int = 0,
    @SerialName("overdue_followups") val overdueFollowups: Int = 0,
)

@Serializable
data class NotificationDto(
    val id: Long,
    val type: String? = null,
    val title: String,
    val body: String? = null,
    @SerialName("deep_link") val deepLink: String? = null,
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class ContactDetailData(
    val contact: ContactDto,
    val activities: List<ActivityDto> = emptyList(),
    val reminders: List<ReminderDto> = emptyList(),
    @SerialName("linked_listings") val linkedListings: List<LinkedListingDto> = emptyList(),
    val deals: List<DealDto> = emptyList(),
    val properties: List<PropertyDto> = emptyList(),
    val documents: List<CustomerDocumentDto> = emptyList(),
    @SerialName("agency_space") val agencySpace: AgencySpaceSourceContextDto? = null,
    @SerialName("agency_space_provenance") val agencySpaceProvenance: AgencySpaceProvenanceDto? = null,
    @SerialName("can_edit") val canEdit: Boolean = false,
)

@Serializable
data class ActivityDto(
    val id: Long,
    @SerialName("activity_type") val activityType: String? = null,
    @SerialName("activity_type_label") val activityTypeLabel: String? = null,
    val title: String? = null,
    val content: String? = null,
    val token: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("customer_id") val customerId: Long? = null,
    @SerialName("customer_name") val customerName: String? = null,
)

@Serializable
data class LinkedListingDto(
    val id: Long,
    val token: String,
    val title: String? = null,
    val price: String? = null,
    val area: String? = null,
    val link: String? = null,
    val role: String? = null,
    @SerialName("deal_type") val dealType: String? = null,
    val notes: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class CustomerDocumentDto(
    val id: Long,
    val title: String,
    @SerialName("doc_type") val docType: String? = null,
    @SerialName("file_url") val fileUrl: String? = null,
    @SerialName("uploaded_at") val uploadedAt: String? = null,
)

@Serializable
data class DealDto(
    val id: Long,
    val title: String,
    val stage: String? = null,
    val amount: Long? = null,
    @SerialName("listing_token") val listingToken: String? = null,
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("customer_id") val customerId: Long? = null,
    val probability: Int? = null,
    @SerialName("commission_rate") val commissionRate: Double? = null,
    @SerialName("commission_amount") val commissionAmount: Long? = null,
    val notes: String? = null,
    @SerialName("customer_name") val customerName: String? = null,
    @SerialName("property_title") val propertyTitle: String? = null,
    val checklist: List<DealChecklistItemDto> = emptyList(),
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("lost_reason") val lostReason: String? = null,
    @SerialName("contract_number") val contractNumber: String? = null,
    @SerialName("contract_amount") val contractAmount: Long? = null,
    @SerialName("contract_date") val contractDate: String? = null,
    @SerialName("expected_close_date") val expectedCloseDate: String? = null,
    @SerialName("is_stale") val isStale: Boolean = false,
    @SerialName("days_in_stage") val daysInStage: Int = 0,
    @SerialName("stage_color") val stageColor: String? = null,
    @SerialName("stage_bg") val stageBg: String? = null,
    @SerialName("stage_icon") val stageIcon: String? = null,
    @SerialName("rot_days") val rotDays: Int = 0,
    @SerialName("stage_description") val stageDescription: String? = null,
    @SerialName("deal_kind") val dealKind: String? = null,
    @SerialName("deal_kind_label") val dealKindLabel: String? = null,
    @SerialName("commission_mode") val commissionMode: String? = null,
    @SerialName("buyer_commission_rate") val buyerCommissionRate: Double? = null,
    @SerialName("seller_commission_rate") val sellerCommissionRate: Double? = null,
    @SerialName("buyer_commission_amount") val buyerCommissionAmount: Long? = null,
    @SerialName("seller_commission_amount") val sellerCommissionAmount: Long? = null,
    @SerialName("advisor_share_percent") val advisorSharePercent: Double? = null,
    @SerialName("agency_share_percent") val agencySharePercent: Double? = null,
    @SerialName("advisor_commission") val advisorCommission: Long? = null,
    @SerialName("agency_commission") val agencyCommission: Long? = null,
    @SerialName("deal_costs") val dealCosts: Long? = null,
    @SerialName("received_amount") val receivedAmount: Long? = null,
    val outstanding: Long? = null,
    @SerialName("net_advisor") val netAdvisor: Long? = null,
    @SerialName("payout_status") val payoutStatus: String? = null,
    @SerialName("payout_status_label") val payoutStatusLabel: String? = null,
    @SerialName("payout_notes") val payoutNotes: String? = null,
    @SerialName("next_action") val nextAction: DealNextActionDto? = null,
    @SerialName("last_follow_up") val lastFollowUp: DealLastFollowUpDto? = null,
    @SerialName("timeline_preview") val timelinePreview: List<DealTimelineItemDto> = emptyList(),
)

@Serializable
data class DealNextActionDto(
    val type: String? = null,
    val label: String? = null,
    val at: String? = null,
    val note: String? = null,
    @SerialName("is_overdue") val isOverdue: Boolean = false,
    @SerialName("schedule_label") val scheduleLabel: String? = null,
    @SerialName("compact_label") val compactLabel: String? = null,
    val icon: String? = null,
    @SerialName("at_input") val atInput: String? = null,
)

@Serializable
data class DealLastFollowUpDto(
    val type: String? = null,
    val label: String? = null,
    val note: String? = null,
    val at: String? = null,
)

@Serializable
data class DealTimelineItemDto(
    val kind: String? = null,
    val at: String? = null,
    @SerialName("day_label") val dayLabel: String? = null,
    @SerialName("time_label") val timeLabel: String? = null,
    @SerialName("datetime_label") val datetimeLabel: String? = null,
    val title: String? = null,
    val body: String? = null,
    val icon: String? = null,
    @SerialName("type_label") val typeLabel: String? = null,
)

@Serializable
data class DealJourneyCtaDto(
    val label: String = "",
    val description: String = "",
    val kind: String = "primary",
    val action: String = "",
    @SerialName("web_path") val webPath: String = "",
)

@Serializable
data class DealJourneySecondaryDto(
    val label: String = "",
    val action: String = "",
    @SerialName("web_path") val webPath: String = "",
    val warn: Boolean = false,
)

@Serializable
data class DealJourneyData(
    val headline: String = "",
    val subline: String = "",
    @SerialName("stage_kind") val stageKind: String = "",
    @SerialName("is_stale") val isStale: Boolean = false,
    val primary: DealJourneyCtaDto = DealJourneyCtaDto(),
    val secondary: List<DealJourneySecondaryDto> = emptyList(),
    @SerialName("create_contract_path") val createContractPath: String = "",
)

@Serializable
data class DealContractWorkspacePathsDto(
    val wizard: String = "",
    val manage: String = "",
)

@Serializable
data class DealContractItemDto(
    val id: Long,
    @SerialName("contract_type") val contractType: String = "",
    @SerialName("contract_type_label") val contractTypeLabel: String = "",
    @SerialName("internal_number") val internalNumber: String = "",
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    val parties: List<String> = emptyList(),
    @SerialName("signature_status") val signatureStatus: String = "",
    @SerialName("handover_status") val handoverStatus: String = "",
    @SerialName("updated_at") val updatedAt: String? = null,
    val cta: String = "",
    @SerialName("workspace_paths") val workspacePaths: DealContractWorkspacePathsDto = DealContractWorkspacePathsDto(),
    @SerialName("next_action") val nextAction: ContractNextActionDto = ContractNextActionDto(),
)

@Serializable
data class DealContractsData(
    @SerialName("deal_id") val dealId: Long = 0,
    val locked: Boolean = false,
    @SerialName("recommended_type") val recommendedType: String = "sale",
    val count: Int = 0,
    @SerialName("has_finalized_digital") val hasFinalizedDigital: Boolean = false,
    @SerialName("contract_metadata_locked") val contractMetadataLocked: Boolean = false,
    val items: List<DealContractItemDto> = emptyList(),
)

@Serializable
data class DealContractCreateRequest(
    @SerialName("contract_type") val contractType: String? = null,
)

@Serializable
data class DuplicateDealCheckData(
    val duplicate: Boolean = false,
    val deal: DealDto? = null,
)

@Serializable
data class DealCommissionMemberDto(
    @SerialName("member_id") val memberId: Long,
    val name: String = "",
    val role: String = "",
)

@Serializable
data class DealCommissionSplitRowDto(
    @SerialName("member_id") val memberId: Long,
    val name: String = "",
    val role: String = "",
    val percent: Double = 0.0,
    val amount: Long? = null,
)

@Serializable
data class DealCommissionSplitsData(
    @SerialName("deal_id") val dealId: Long = 0,
    @SerialName("total_commission") val totalCommission: Long = 0,
    @SerialName("allocated_percent") val allocatedPercent: Double = 0.0,
    @SerialName("is_complete") val isComplete: Boolean = true,
    @SerialName("can_edit") val canEdit: Boolean = false,
    val splits: List<DealCommissionSplitRowDto> = emptyList(),
    @SerialName("available_members") val availableMembers: List<DealCommissionMemberDto> = emptyList(),
)

@Serializable
data class DealCommissionSplitSaveRequest(
    val splits: List<DealCommissionSplitSaveRow> = emptyList(),
)

@Serializable
data class DealCommissionSplitSaveRow(
    @SerialName("member_id") val memberId: Long,
    val percent: Double,
)

@Serializable
data class WorkspaceBridgeRequest(
    val path: String,
)

@Serializable
data class WorkspaceBridgeData(
    @SerialName("bridge_url") val bridgeUrl: String,
    val path: String = "",
    @SerialName("expires_in") val expiresIn: Int = 300,
)

@Serializable
data class DealFollowUpRequest(
    val type: String,
    val note: String,
    @SerialName("next_action_type") val nextActionType: String? = null,
    @SerialName("next_action_at") val nextActionAt: String? = null,
    @SerialName("next_action_note") val nextActionNote: String? = null,
)

@Serializable
data class DealNextActionRequest(
    val type: String? = null,
    val at: String? = null,
    val note: String? = null,
    @SerialName("clear_next_action") val clearNextAction: Boolean? = null,
)

@Serializable
data class DealFollowUpResponse(
    @SerialName("next_action") val nextAction: DealNextActionDto? = null,
    @SerialName("timeline_preview") val timelinePreview: List<DealTimelineItemDto> = emptyList(),
)

@Serializable
data class DealChecklistItemDto(
    val id: String? = null,
    val label: String? = null,
    val required: Boolean = false,
    val done: Boolean = false,
)

@Serializable
data class PropertyDto(
    val id: Long,
    val title: String,
    @SerialName("deal_mode") val dealMode: String? = null,
    @SerialName("transaction_status") val transactionStatus: String? = null,
    @SerialName("property_type") val propertyType: String? = null,
    @SerialName("publish_status") val publishStatus: String? = null,
    val city: String? = null,
    val district: String? = null,
    val neighborhood: String? = null,
    val street: String? = null,
    @SerialName("sale_price") val salePrice: Long? = null,
    val rent: Long? = null,
    val deposit: Long? = null,
    val area: Double? = null,
    @SerialName("land_area") val landArea: Double? = null,
    @SerialName("frontage_width") val frontageWidth: Double? = null,
    @SerialName("postal_code") val postalCode: String? = null,
    val rooms: String? = null,
    val floor: Int? = null,
    @SerialName("total_floors") val totalFloors: Int? = null,
    @SerialName("build_year") val buildYear: Int? = null,
    @SerialName("has_parking") val hasParking: Boolean = false,
    @SerialName("has_storage") val hasStorage: Boolean = false,
    @SerialName("has_elevator") val hasElevator: Boolean = false,
    @SerialName("has_wardrobe") val hasWardrobe: Boolean = false,
    @SerialName("has_two_corner") val hasTwoCorner: Boolean = false,
    @SerialName("has_two_access") val hasTwoAccess: Boolean = false,
    @SerialName("has_wallpaper") val hasWallpaper: Boolean = false,
    @SerialName("has_knauf") val hasKnauf: Boolean = false,
    @SerialName("has_lighting") val hasLighting: Boolean = false,
    @SerialName("is_vacant") val isVacant: Boolean = false,
    @SerialName("tenant_name") val tenantName: String? = null,
    @SerialName("tenant_phone") val tenantPhone: String? = null,
    @SerialName("vacancy_date") val vacancyDate: String? = null,
    val amenities: String? = null,
    val address: String? = null,
    val notes: String? = null,
    val token: String? = null,
    val link: String? = null,
    val phone: String? = null,
    @SerialName("owner_name") val ownerName: String? = null,
    @SerialName("business_type") val businessType: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("feature_data") val featureData: Map<String, String> = emptyMap(),
    val images: List<String> = emptyList(),
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("is_archived") val isArchived: Boolean = false,
    @SerialName("archived_at") val archivedAt: String? = null,
    @SerialName("archive_reason") val archiveReason: String? = null,
    @SerialName("archive_reactivation_due") val archiveReactivationDue: String? = null,
    @SerialName("archive_due_status") val archiveDueStatus: ArchiveDueStatusDto? = null,
    @SerialName("rental_contract_end_date") val rentalContractEndDate: String? = null,
    val folders: List<PropertyFolderBriefDto> = emptyList(),
    @SerialName("already_added") val alreadyAdded: Boolean = false,
    val created: Boolean = true,
    @SerialName("marketplace_status") val marketplaceStatus: MarketplaceCardStatus? = null,
    @SerialName("property_code") val propertyCode: String? = null,
    @SerialName("acquisition_source") val acquisitionSource: String? = null,
)

@Serializable
data class PropertyArchiveRequest(
    val reason: String = "",
    @SerialName("contract_end_jalali") val contractEndJalali: String? = null,
    @SerialName("create_reminder") val createReminder: Boolean? = null,
    @SerialName("skip_contract_end") val skipContractEnd: Boolean? = null,
    @SerialName("reactivation_due_jalali") val reactivationDueJalali: String? = null,
)

@Serializable
data class PropertyRentalRenewalDto(
    @SerialName("is_rental") val isRental: Boolean = false,
    @SerialName("has_contract_end") val hasContractEnd: Boolean = false,
    @SerialName("contract_end_jalali") val contractEndJalali: String = "",
    @SerialName("followup_jalali") val followupJalali: String = "",
    @SerialName("suggested_contract_end_jalali") val suggestedContractEndJalali: String = "",
    @SerialName("reminder_id") val reminderId: Long? = null,
    @SerialName("reminder_state") val reminderState: String = "none",
    @SerialName("days_until_followup") val daysUntilFollowup: Int? = null,
    @SerialName("tracking_missing") val trackingMissing: Boolean = false,
)

@Serializable
data class PropertyRentalReminderRequest(
    @SerialName("contract_end_jalali") val contractEndJalali: String,
    @SerialName("create_reminder") val createReminder: Boolean = true,
)

@Serializable
data class PropertyRentalReminderResponse(
    @SerialName("rental_renewal") val rentalRenewal: PropertyRentalRenewalDto? = null,
    @SerialName("reminder_id") val reminderId: Long? = null,
    @SerialName("contract_end_jalali") val contractEndJalali: String? = null,
    @SerialName("followup_jalali") val followupJalali: String? = null,
)

@Serializable
data class PropertyBulkArchiveRequest(
    val action: String,
    @SerialName("property_ids") val propertyIds: List<Long>,
    val reason: String = "",
)

@Serializable
data class PropertyBulkArchiveResultDto(
    val archived: Int = 0,
    val restored: Int = 0,
    val skipped: Int = 0,
    val errors: Int = 0,
    val message: String = "",
    val partial: Boolean = false,
    val complete: Boolean = false,
)

@Serializable
data class DealCreateRequest(
    @SerialName("customer_id") val customerId: Long,
    val title: String = "",
    val stage: String = "سرنخ",
    val amount: Long? = null,
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("listing_token") val listingToken: String? = null,
    val notes: String = "",
    @SerialName("commission_rate") val commissionRate: Double? = null,
    @SerialName("expected_close_date") val expectedCloseDate: String? = null,
    val probability: Int? = null,
    @SerialName("next_action_type") val nextActionType: String? = null,
    @SerialName("next_action_at") val nextActionAt: String? = null,
    @SerialName("next_action_note") val nextActionNote: String? = null,
)

@Serializable
data class DealUpdateRequest(
    val title: String? = null,
    val stage: String? = null,
    val amount: Long? = null,
    val notes: String? = null,
    val probability: Int? = null,
    @SerialName("commission_rate") val commissionRate: Double? = null,
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("expected_close_date") val expectedCloseDate: String? = null,
    @SerialName("listing_token") val listingToken: String? = null,
    @SerialName("contract_number") val contractNumber: String? = null,
    @SerialName("contract_amount") val contractAmount: Long? = null,
    @SerialName("contract_date") val contractDate: String? = null,
)

@Serializable
data class DealChecklistToggleRequest(
    @SerialName("item_id") val itemId: String,
    val done: Boolean? = null,
)

@Serializable
data class DealChecklistProgressDto(
    val total: Int = 0,
    val done: Int = 0,
    @SerialName("required_total") val requiredTotal: Int = 0,
    @SerialName("required_done") val requiredDone: Int = 0,
    val pct: Int = 0,
    val complete: Boolean = false,
)

@Serializable
data class DealChecklistToggleResponse(
    val checklist: List<DealChecklistItemDto> = emptyList(),
    val progress: DealChecklistProgressDto? = null,
)

@Serializable
data class DealStageRequest(
    val stage: String,
    @SerialName("lost_reason") val lostReason: String? = null,
)

@Serializable
data class PropertyCreateRequest(
    val title: String,
    @SerialName("deal_mode") val dealMode: String = "فروش",
    @SerialName("transaction_status") val transactionStatus: String = "فعال",
    @SerialName("publish_status") val publishStatus: String = "پیش‌نویس",
    @SerialName("property_type") val propertyType: String = "آپارتمان",
    val city: String = "",
    val district: String = "",
    val neighborhood: String = "",
    val street: String = "",
    val address: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("sale_price") val salePrice: Long? = null,
    val rent: Long? = null,
    val deposit: Long? = null,
    val area: Double? = null,
    @SerialName("land_area") val landArea: Double? = null,
    @SerialName("frontage_width") val frontageWidth: Double? = null,
    @SerialName("postal_code") val postalCode: String = "",
    val rooms: String = "",
    val floor: Int? = null,
    @SerialName("total_floors") val totalFloors: Int? = null,
    @SerialName("build_year") val buildYear: Int? = null,
    @SerialName("has_parking") val hasParking: Boolean? = null,
    @SerialName("has_storage") val hasStorage: Boolean? = null,
    @SerialName("has_elevator") val hasElevator: Boolean? = null,
    @SerialName("has_wardrobe") val hasWardrobe: Boolean? = null,
    @SerialName("has_two_corner") val hasTwoCorner: Boolean? = null,
    @SerialName("has_two_access") val hasTwoAccess: Boolean? = null,
    @SerialName("has_wallpaper") val hasWallpaper: Boolean? = null,
    @SerialName("has_knauf") val hasKnauf: Boolean? = null,
    @SerialName("has_lighting") val hasLighting: Boolean? = null,
    @SerialName("is_vacant") val isVacant: Boolean? = null,
    @SerialName("tenant_name") val tenantName: String? = null,
    @SerialName("tenant_phone") val tenantPhone: String? = null,
    @SerialName("vacancy_date") val vacancyDate: String? = null,
    val amenities: String = "",
    val phone: String = "",
    @SerialName("business_type") val businessType: String = "",
    val images: List<String> = emptyList(),
    @SerialName("contact_id") val contactId: Long? = null,
    val token: String = "",
    val link: String = "",
    @SerialName("owner_phone") val ownerPhone: String = "",
    @SerialName("owner_name") val ownerName: String = "",
    val notes: String = "",
    @SerialName("feature_data") val featureData: Map<String, String> = emptyMap(),
    @SerialName("folder_id") val folderId: Long? = null,
    @SerialName("property_code") val propertyCode: String? = null,
    @SerialName("acquisition_source") val acquisitionSource: String? = null,
)

@Serializable
data class PropertyImageUploadData(
    val url: String = "",
    val images: List<String> = emptyList(),
)

@Serializable
data class PropertyUpdateRequest(
    val title: String? = null,
    @SerialName("deal_mode") val dealMode: String? = null,
    @SerialName("transaction_status") val transactionStatus: String? = null,
    @SerialName("publish_status") val publishStatus: String? = null,
    @SerialName("property_type") val propertyType: String? = null,
    val city: String? = null,
    val district: String? = null,
    val neighborhood: String? = null,
    val street: String? = null,
    @SerialName("sale_price") val salePrice: Long? = null,
    val rent: Long? = null,
    val deposit: Long? = null,
    val area: Double? = null,
    @SerialName("land_area") val landArea: Double? = null,
    @SerialName("frontage_width") val frontageWidth: Double? = null,
    @SerialName("postal_code") val postalCode: String? = null,
    val rooms: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val notes: String? = null,
    val floor: Int? = null,
    @SerialName("total_floors") val totalFloors: Int? = null,
    @SerialName("build_year") val buildYear: Int? = null,
    @SerialName("has_parking") val hasParking: Boolean? = null,
    @SerialName("has_storage") val hasStorage: Boolean? = null,
    @SerialName("has_elevator") val hasElevator: Boolean? = null,
    @SerialName("has_wardrobe") val hasWardrobe: Boolean? = null,
    @SerialName("has_two_corner") val hasTwoCorner: Boolean? = null,
    @SerialName("has_two_access") val hasTwoAccess: Boolean? = null,
    @SerialName("has_wallpaper") val hasWallpaper: Boolean? = null,
    @SerialName("has_knauf") val hasKnauf: Boolean? = null,
    @SerialName("has_lighting") val hasLighting: Boolean? = null,
    @SerialName("is_vacant") val isVacant: Boolean? = null,
    @SerialName("tenant_name") val tenantName: String? = null,
    @SerialName("tenant_phone") val tenantPhone: String? = null,
    @SerialName("vacancy_date") val vacancyDate: String? = null,
    val amenities: String? = null,
    @SerialName("owner_name") val ownerName: String? = null,
    @SerialName("owner_phone") val ownerPhone: String? = null,
    val phone: String? = null,
    val link: String? = null,
    val token: String? = null,
    @SerialName("business_type") val businessType: String? = null,
    val images: List<String>? = null,
    @SerialName("feature_data") val featureData: Map<String, String>? = null,
    @SerialName("reactivation_due_jalali") val reactivationDueJalali: String? = null,
    @SerialName("clear_archive_reactivation_due") val clearArchiveReactivationDue: Boolean? = null,
    @SerialName("property_code") val propertyCode: String? = null,
    @SerialName("acquisition_source") val acquisitionSource: String? = null,
)

@Serializable
data class PropertyStatusRequest(
    @SerialName("transaction_status") val transactionStatus: String,
)

@Serializable
data class PropertyLocationRequest(
    val latitude: Double,
    val longitude: Double,
)

@Serializable
data class PropertyNearbyPoisRequest(
    val refresh: Boolean = false,
)

@Serializable
data class PropertyContactLinkDto(
    val id: Long,
    @SerialName("customer_id") val customerId: Long,
    @SerialName("customer_name") val customerName: String,
    val phone: String? = null,
    val status: String? = null,
    val role: String? = null,
    @SerialName("deal_type") val dealType: String? = null,
    @SerialName("interest_level") val interestLevel: String? = null,
    @SerialName("is_primary") val isPrimary: Boolean = false,
    val notes: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class PropertyLinkContactRequest(
    @SerialName("customer_id") val customerId: Long? = null,
    @SerialName("full_name") val fullName: String = "",
    val phone: String = "",
    val role: String = "مالک",
    @SerialName("deal_type") val dealType: String = "سایر",
    @SerialName("interest_level") val interestLevel: String = "",
    @SerialName("is_primary") val isPrimary: Boolean = true,
    val notes: String = "",
)

@Serializable
data class ListingFeatureItemDto(
    val key: String? = null,
    val label: String? = null,
    val value: String? = null,
    val state: String? = null,
    @SerialName("is_chip") val isChip: Boolean = false,
    val chips: List<String> = emptyList(),
)

@Serializable
data class ListingFeatureGroupDto(
    val id: String? = null,
    val title: String? = null,
    val items: List<ListingFeatureItemDto> = emptyList(),
)

@Serializable
data class ListingFeatureCoreDto(
    val key: String? = null,
    val label: String? = null,
    val value: String? = null,
    val state: String? = null,
)

@Serializable
data class ListingFeatureProfileDto(
    val core: List<ListingFeatureCoreDto> = emptyList(),
    val groups: List<ListingFeatureGroupDto> = emptyList(),
    @SerialName("has_details") val hasDetails: Boolean = false,
    @SerialName("detail_count") val detailCount: Int = 0,
)

@Serializable
data class MapNavigationDto(
    val latitude: Double,
    val longitude: Double,
    @SerialName("google_url") val googleUrl: String = "",
    @SerialName("neshan_url") val neshanUrl: String = "",
    @SerialName("waze_url") val wazeUrl: String = "",
    @SerialName("balad_url") val baladUrl: String = "",
)

@Serializable
data class NearbyPoiItemDto(
    val key: String = "",
    val label: String = "",
    val icon: String = "",
    val color: String = "",
    val found: Boolean = false,
    val name: String = "",
    @SerialName("distance_m") val distanceM: Int? = null,
    @SerialName("distance_label") val distanceLabel: String = "",
    @SerialName("walk_label") val walkLabel: String = "",
    @SerialName("empty_label") val emptyLabel: String = "",
)

@Serializable
data class NearbyPoiGroupDto(
    val key: String = "",
    val label: String = "",
    @SerialName("found_count") val foundCount: Int = 0,
    val items: List<NearbyPoiItemDto> = emptyList(),
)

@Serializable
data class PropertyAccessGroupDto(
    val key: String = "",
    val label: String = "",
    val score: Int? = null,
    @SerialName("found_count") val foundCount: Int? = null,
    @SerialName("category_count") val categoryCount: Int? = null,
)

@Serializable
data class PropertyAccessScoreDto(
    val score: Int? = null,
    val grade: String? = null,
    @SerialName("grade_label") val gradeLabel: String? = null,
    val groups: List<PropertyAccessGroupDto> = emptyList(),
    @SerialName("method_note") val methodNote: String? = null,
    @SerialName("walk_disclaimer") val walkDisclaimer: String? = null,
    val summary: String? = null,
)

@Serializable
data class NearbyPoisPayloadDto(
    val status: String? = null,
    @SerialName("error_message") val errorMessage: String? = null,
    @SerialName("access_score") val accessScore: PropertyAccessScoreDto? = null,
    val ok: Boolean = true,
    val cached: Boolean = false,
    @SerialName("fetched_at") val fetchedAt: String? = null,
    @SerialName("fetched_at_label") val fetchedAtLabel: String? = null,
    @SerialName("radius_m") val radiusM: Int? = null,
    @SerialName("found_count") val foundCount: Int = 0,
    @SerialName("total_count") val totalCount: Int = 0,
    @SerialName("missing_count") val missingCount: Int = 0,
    val groups: List<NearbyPoiGroupDto> = emptyList(),
    val highlights: List<NearbyPoiItemDto> = emptyList(),
)

@Serializable
data class NearbyPoisContextDto(
    val pending: Boolean = false,
    val processing: Boolean = false,
    val failed: Boolean = false,
    val unavailable: Boolean = false,
    @SerialName("background_refresh") val backgroundRefresh: Boolean = false,
    @SerialName("access_score") val accessScore: PropertyAccessScoreDto? = null,
    @SerialName("has_coords") val hasCoords: Boolean = false,
    @SerialName("has_stored") val hasStored: Boolean = false,
    @SerialName("initial_payload") val initialPayload: NearbyPoisPayloadDto? = null,
    @SerialName("category_count") val categoryCount: Int = 0,
)

@Serializable
data class PropertyLocationUpdateData(
    val latitude: Double,
    val longitude: Double,
    @SerialName("map_navigation") val mapNavigation: MapNavigationDto? = null,
    val property: PropertyDto? = null,
)

@Serializable
data class PropertyGeoReverseResultDto(
    @SerialName("formatted_address") val formattedAddress: String? = null,
    @SerialName("location_precision") val locationPrecision: String? = null,
    val street: String? = null,
    val neighbourhood: String? = null,
    @SerialName("old_street_name") val oldStreetName: String? = null,
    @SerialName("street_distance_m") val streetDistanceM: Double? = null,
    @SerialName("neighbourhood_distance_m") val neighbourhoodDistanceM: Double? = null,
    @SerialName("field_sources") val fieldSources: Map<String, String?> = emptyMap(),
    @SerialName("confidence_level") val confidenceLevel: String? = null,
)

@Serializable
data class GeoToolsRequest(
    val latitude: Double,
    val longitude: Double,
    @SerialName("radius_m") val radiusM: Int = 1000,
)

@Serializable
data class GeoToolCategoryDto(
    val key: String = "",
    val label: String = "",
    @SerialName("group_label") val groupLabel: String = "",
    val count: Int = 0,
    val nearest: List<NearbyPoiItemDto> = emptyList(),
)

@Serializable
data class GeoToolMarkerDto(
    val key: String = "",
    val name: String = "",
    val label: String = "",
    @SerialName("distance_label") val distanceLabel: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
)

@Serializable
data class GeoToolAccessibilityDto(
    val markers: List<GeoToolMarkerDto> = emptyList(),
    val cached: Boolean = false,
    @SerialName("radius_label") val radiusLabel: String? = null,
    @SerialName("total_pois") val totalPois: Int = 0,
    @SerialName("categories_found") val categoriesFound: Int = 0,
    val categories: List<GeoToolCategoryDto> = emptyList(),
    @SerialName("report_copy") val reportCopy: String? = null,
    val disclaimer: String? = null,
    @SerialName("accessibility_score") val accessibilityScore: Int? = null,
    @SerialName("accessibility_grade_label") val accessibilityGradeLabel: String? = null,
)

@Serializable
data class PropertyGeoReverseConfirmRequest(
    val address: String,
    val action: String,
)

@Serializable
data class PropertyGeoReverseDto(
    val enabled: Boolean = true,
    @SerialName("has_coords") val hasCoords: Boolean = false,
    @SerialName("has_stored") val hasStored: Boolean = false,
    val status: String = "",
    val pending: Boolean = false,
    val failed: Boolean = false,
    @SerialName("formatted_address") val formattedAddress: String = "",
    @SerialName("location_precision") val locationPrecision: String = "",
    val result: PropertyGeoReverseResultDto? = null,
)

@Serializable
data class PropertyDetailData(
    @SerialName("geo_reverse_ctx") val geoReverseCtx: PropertyGeoReverseDto? = null,
    val property: PropertyDto,
    val contacts: List<PropertyContactLinkDto> = emptyList(),
    val activities: List<ActivityDto> = emptyList(),
    val documents: List<CustomerDocumentDto> = emptyList(),
    @SerialName("feature_profile") val featureProfile: ListingFeatureProfileDto? = null,
    @SerialName("listing_highlights") val listingHighlights: List<String> = emptyList(),
    @SerialName("can_edit") val canEdit: Boolean = true,
    @SerialName("mask_sensitive") val maskSensitive: Boolean = false,
    @SerialName("contact_count") val contactCount: Int = 0,
    @SerialName("public_share") val publicShare: ListingPublicShareDto? = null,
    @SerialName("available_folders") val availableFolders: List<PropertyFolderDto> = emptyList(),
    @SerialName("map_navigation") val mapNavigation: MapNavigationDto? = null,
    @SerialName("nearby_pois_ctx") val nearbyPoisCtx: NearbyPoisContextDto? = null,
    @SerialName("agency_space") val agencySpace: AgencySpaceSourceContextDto? = null,
    @SerialName("agency_space_provenance") val agencySpaceProvenance: AgencySpaceProvenanceDto? = null,
    @SerialName("rental_renewal") val rentalRenewal: PropertyRentalRenewalDto? = null,
    @SerialName("marketplace_enabled") val marketplaceEnabled: Boolean = false,
)

@Serializable
data class PropertyCabinetBriefDto(
    val id: Long,
    val name: String = "",
    val color: String = "#6366f1",
    val icon: String = "fa-folder",
)

@Serializable
data class PropertyCabinetDto(
    val id: Long,
    val name: String = "",
    val description: String = "",
    val color: String = "#6366f1",
    val icon: String = "fa-folder",
    @SerialName("sort_order") val sortOrder: Int = 0,
    @SerialName("is_pinned") val isPinned: Boolean = false,
    @SerialName("folder_count") val folderCount: Int = 0,
    @SerialName("property_count") val propertyCount: Int = 0,
)

@Serializable
data class PropertyCabinetCreateRequest(
    val name: String,
    val description: String = "",
    val color: String = "#6366f1",
    val icon: String = "fa-folder",
    @SerialName("is_pinned") val isPinned: Boolean = false,
)

@Serializable
data class PropertyCabinetUpdateRequest(
    val name: String? = null,
    val description: String? = null,
    val color: String? = null,
    val icon: String? = null,
    @SerialName("is_pinned") val isPinned: Boolean? = null,
)

@Serializable
data class PropertyCabinetReorderRequest(
    @SerialName("cabinet_ids") val cabinetIds: List<Long>,
)

@Serializable
data class PropertyFolderBriefDto(
    val id: Long,
    val name: String = "",
    val color: String = "#6366f1",
    val icon: String = "fa-folder",
)

@Serializable
data class PropertyFolderDto(
    val id: Long,
    val name: String = "",
    val description: String = "",
    val color: String = "#6366f1",
    val icon: String = "fa-folder",
    @SerialName("sort_order") val sortOrder: Int = 0,
    @SerialName("is_pinned") val isPinned: Boolean = false,
    @SerialName("property_count") val propertyCount: Int = 0,
    val cabinet: PropertyCabinetBriefDto? = null,
    @SerialName("cabinet_id") val cabinetId: Long? = null,
)

@Serializable
data class PropertyFolderCreateRequest(
    val name: String,
    val description: String = "",
    val color: String = "#6366f1",
    val icon: String = "fa-folder",
    @SerialName("is_pinned") val isPinned: Boolean = false,
    @SerialName("cabinet_id") val cabinetId: Long? = null,
)

@Serializable
data class PropertyFolderUpdateRequest(
    val name: String? = null,
    val description: String? = null,
    val color: String? = null,
    val icon: String? = null,
    @SerialName("is_pinned") val isPinned: Boolean? = null,
    @SerialName("cabinet_id") val cabinetId: Long? = null,
)

@Serializable
data class PropertyFolderReorderRequest(
    @SerialName("folder_ids") val folderIds: List<Long>,
)

@Serializable
data class DealPipelineData(
    val stages: List<String> = emptyList(),
    val columns: List<DealPipelineColumnDto> = emptyList(),
    val definitions: List<DealStageDefDto> = emptyList(),
)

@Serializable
data class DealPipelineColumnDto(
    val stage: String,
    val count: Int = 0,
    @SerialName("stale_count") val staleCount: Int = 0,
    @SerialName("total_value") val totalValue: Long = 0,
    val color: String? = null,
    val bg: String? = null,
    val icon: String? = null,
    val probability: Int? = null,
    val deals: List<DealDto> = emptyList(),
)

@Serializable
data class DealStageDefDto(
    val id: String = "",
    val name: String = "",
    val color: String = "#6366f1",
    val bg: String = "#eef2ff",
    val icon: String = "fa-handshake",
    val probability: Int = 50,
    @SerialName("rot_days") val rotDays: Int = 0,
    val kind: String = "active",
    val description: String = "",
    val locked: Boolean = false,
)

@Serializable
data class DealStagePresetDto(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val definitions: List<DealStageDefDto> = emptyList(),
    @SerialName("stage_names") val stageNames: List<String> = emptyList(),
)

@Serializable
data class DealStagesData(
    val stages: List<String> = emptyList(),
    val definitions: List<DealStageDefDto> = emptyList(),
    val presets: List<DealStagePresetDto> = emptyList(),
    @SerialName("won_stage") val wonStage: String = "بسته‌شده",
    @SerialName("lost_stage") val lostStage: String = "از دست رفته",
    val counts: Map<String, Int> = emptyMap(),
    val icons: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    @SerialName("max_stages") val maxStages: Int = 14,
    @SerialName("min_stages") val minStages: Int = 3,
)

@Serializable
data class DealStagesSaveRequest(
    val definitions: List<DealStageDefDto>? = null,
    val stages: List<String>? = null,
    val preset: String? = null,
    val reset: Boolean? = null,
)

@Serializable
data class DealFinanceSaveRequest(
    @SerialName("deal_kind") val dealKind: String? = null,
    @SerialName("commission_mode") val commissionMode: String? = null,
    @SerialName("buyer_commission_rate") val buyerCommissionRate: Double? = null,
    @SerialName("seller_commission_rate") val sellerCommissionRate: Double? = null,
    @SerialName("buyer_commission_amount") val buyerCommissionAmount: Long? = null,
    @SerialName("seller_commission_amount") val sellerCommissionAmount: Long? = null,
    @SerialName("advisor_share_percent") val advisorSharePercent: Double? = null,
    @SerialName("agency_share_percent") val agencySharePercent: Double? = null,
    @SerialName("deal_costs") val dealCosts: Long? = null,
    @SerialName("received_amount") val receivedAmount: Long? = null,
    @SerialName("payout_status") val payoutStatus: String? = null,
    @SerialName("payout_notes") val payoutNotes: String? = null,
)

@Serializable
data class DealFinanceDefaultsDto(
    @SerialName("sale_buyer_rate") val saleBuyerRate: Double = 0.5,
    @SerialName("sale_seller_rate") val saleSellerRate: Double = 0.5,
    @SerialName("rent_buyer_rate") val rentBuyerRate: Double = 50.0,
    @SerialName("rent_seller_rate") val rentSellerRate: Double = 50.0,
    @SerialName("advisor_share_percent") val advisorSharePercent: Double = 70.0,
    @SerialName("agency_share_percent") val agencySharePercent: Double = 30.0,
)

@Serializable
data class DealFinanceSettingsData(
    val defaults: DealFinanceDefaultsDto = DealFinanceDefaultsDto(),
)

@Serializable
data class DealFinancePeriodDto(
    val id: String = "",
    val label: String = "",
)

@Serializable
data class DealFinanceKpisDto(
    @SerialName("closed_count") val closedCount: Int = 0,
    val volume: Long = 0,
    @SerialName("commission_total") val commissionTotal: Long = 0,
    @SerialName("advisor_income") val advisorIncome: Long = 0,
    @SerialName("agency_income") val agencyIncome: Long = 0,
    val costs: Long = 0,
    @SerialName("net_income") val netIncome: Long = 0,
    val received: Long = 0,
    val outstanding: Long = 0,
    @SerialName("avg_deal") val avgDeal: Long = 0,
    @SerialName("avg_commission") val avgCommission: Long = 0,
    @SerialName("avg_advisor") val avgAdvisor: Long = 0,
)

@Serializable
data class DealFinanceSplitDto(
    val advisor: Long = 0,
    val agency: Long = 0,
    @SerialName("advisor_percent") val advisorPercent: Int = 70,
    @SerialName("agency_percent") val agencyPercent: Int = 30,
)

@Serializable
data class DealFinancePayoutDto(
    val status: String = "",
    val label: String = "",
    val count: Int = 0,
    val amount: Long = 0,
    val received: Long = 0,
)

@Serializable
data class DealFinanceMonthDto(
    val key: String = "",
    val label: String = "",
    val year: Int = 0,
    val count: Int = 0,
    val volume: Long = 0,
    val commission: Long = 0,
    val advisor: Long = 0,
    @SerialName("commission_pct") val commissionPct: Int = 0,
    @SerialName("advisor_pct") val advisorPct: Int = 0,
)

@Serializable
data class DealFinanceForecastDto(
    @SerialName("active_count") val activeCount: Int = 0,
    @SerialName("weighted_volume") val weightedVolume: Long = 0,
    @SerialName("weighted_commission") val weightedCommission: Long = 0,
    @SerialName("weighted_advisor") val weightedAdvisor: Long = 0,
)

@Serializable
data class DealFinanceDealRowDto(
    val id: Long,
    val title: String = "",
    @SerialName("customer_name") val customerName: String = "",
    val stage: String = "",
    val value: Long = 0,
    @SerialName("commission_amount") val commissionAmount: Long = 0,
    @SerialName("advisor_commission") val advisorCommission: Long = 0,
    @SerialName("agency_commission") val agencyCommission: Long = 0,
    @SerialName("payout_status") val payoutStatus: String = "",
    @SerialName("payout_status_label") val payoutStatusLabel: String = "",
    @SerialName("deal_kind_label") val dealKindLabel: String = "",
)

@Serializable
data class DealFinanceDashboardData(
    val period: String = "month",
    @SerialName("period_label") val periodLabel: String = "",
    val periods: List<DealFinancePeriodDto> = emptyList(),
    val kpis: DealFinanceKpisDto = DealFinanceKpisDto(),
    val split: DealFinanceSplitDto = DealFinanceSplitDto(),
    val payout: List<DealFinancePayoutDto> = emptyList(),
    val monthly: List<DealFinanceMonthDto> = emptyList(),
    val deals: List<DealFinanceDealRowDto> = emptyList(),
    val forecast: DealFinanceForecastDto = DealFinanceForecastDto(),
    val defaults: DealFinanceDefaultsDto = DealFinanceDefaultsDto(),
)

@Serializable
data class ListingPublicShareDto(
    @SerialName("share_url") val shareUrl: String = "",
    @SerialName("share_token") val shareToken: String = "",
    @SerialName("view_count") val viewCount: Int = 0,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("consultant_name") val consultantName: String = "",
    @SerialName("consultant_phone") val consultantPhone: String = "",
    @SerialName("welcome_message") val welcomeMessage: String = "",
    @SerialName("welcome_message_plain") val welcomeMessagePlain: String? = null,
    @SerialName("show_divar_link") val showDivarLink: Boolean = false,
    @SerialName("show_description") val showDescription: Boolean = true,
    @SerialName("show_full_address") val showFullAddress: Boolean = false,
    @SerialName("show_internal_notes") val showInternalNotes: Boolean = false,
    @SerialName("default_share_message") val defaultShareMessage: String = "",
    @SerialName("share_message_rendered") val shareMessageRendered: String = "",
    @SerialName("approximate_location") val approximateLocation: Boolean = false,
    @SerialName("approximate_location_radius_m") val approximateLocationRadiusM: Int = 500,
    @SerialName("show_nearby_pois") val showNearbyPois: Boolean = false,
    @SerialName("welcome_is_custom") val welcomeIsCustom: Boolean = false,
) {
    val editableWelcomeMessage: String get() = welcomeMessagePlain ?: welcomeMessage
}

@OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
@Serializable
data class ListingPublicShareUpdateRequest(
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("consultant_name") val consultantName: String? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("consultant_phone") val consultantPhone: String? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("welcome_message") val welcomeMessage: String? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("show_divar_link") val showDivarLink: Boolean? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("show_description") val showDescription: Boolean? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("save_display_as_default") val saveDisplayAsDefault: Boolean? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("show_full_address") val showFullAddress: Boolean? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("show_internal_notes") val showInternalNotes: Boolean? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("is_active") val isActive: Boolean? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("approximate_location") val approximateLocation: Boolean? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("approximate_location_radius_m") val approximateLocationRadiusM: Int? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("show_nearby_pois") val showNearbyPois: Boolean? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("default_share_message") val defaultShareMessage: String? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("save_as_default_share_message") val saveAsDefaultShareMessage: Boolean? = null,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    @SerialName("save_as_default_welcome") val saveAsDefaultWelcome: Boolean? = null,
)

@Serializable
data class ListingFeatureFieldDto(
    val key: String = "",
    val label: String = "",
    val value: String = "",
    @SerialName("group_id") val groupId: String = "",
    @SerialName("group_title") val groupTitle: String = "",
    val input: String = "text",
    val choices: List<String> = emptyList(),
    val state: String = "unknown",
)

@Serializable
data class AdvertiserAnalysisFeedbackDto(
    val submitted: String? = null,
    @SerialName("user_correction") val userCorrection: String = "",
)

@Serializable
data class AdvertiserAnalysisDto(
    val classification: String = "",
    @SerialName("classification_label") val classificationLabel: String = "",
    @SerialName("classification_label_qualified") val classificationLabelQualified: String = "",
    val confidence: String = "",
    @SerialName("confidence_label") val confidenceLabel: String = "",
    @SerialName("confidence_short") val confidenceShort: String = "",
    @SerialName("badge_label") val badgeLabel: String = "",
    @SerialName("ai_model_label") val aiModelLabel: String = "",
    val critical: Boolean = false,
    @SerialName("primary_reason_label") val primaryReasonLabel: String = "",
    val summary: String = "",
    @SerialName("primary_signals") val primarySignals: List<String> = emptyList(),
    @SerialName("secondary_signals") val secondarySignals: List<String> = emptyList(),
    @SerialName("owner_signals") val ownerSignals: List<String> = emptyList(),
    val reasons: List<String> = emptyList(),
    val disclaimer: String = "",
    @SerialName("detector_version") val detectorVersion: Int = 2,
    val feedback: AdvertiserAnalysisFeedbackDto? = null,
)

@Serializable
data class AdvertiserFeedbackRequest(
    val feedback: String,
    @SerialName("user_correction") val userCorrection: String = "",
)

@Serializable
data class AdvertiserFeedbackResponseDto(
    val feedback: String = "",
    @SerialName("user_correction") val userCorrection: String = "",
)

@Serializable
data class ListingDetailDto(
    val token: String,
    val title: String? = null,
    val description: String? = null,
    val price: Long? = null,
    val deposit: Long? = null,
    val rent: Long? = null,
    val area: Int? = null,
    val rooms: Int? = null,
    val district: String? = null,
    val city: String? = null,
    val address: String? = null,
    val neighborhood: String? = null,
    val region: String? = null,
    val street: String? = null,
    @SerialName("location_summary") val locationSummary: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val images: List<String> = emptyList(),
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("share_link") val shareLink: String? = null,
    val link: String? = null,
    @SerialName("advertiser_type") val advertiserType: String? = null,
    @SerialName("advertiser_signal") val advertiserSignal: String? = null,
    @SerialName("advertiser_signal_label") val advertiserSignalLabel: String? = null,
    @SerialName("advertiser_analysis") val advertiserAnalysis: AdvertiserAnalysisDto? = null,
    @SerialName("business_type") val businessType: String? = null,
    @SerialName("year_built") val yearBuilt: String? = null,
    val floor: String? = null,
    @SerialName("total_floors") val totalFloors: String? = null,
    @SerialName("price_per_sqm") val pricePerSqm: Long? = null,
    @SerialName("scraped_at") val scrapedAt: String? = null,
    @SerialName("dataset_id") val datasetId: String? = null,
    @SerialName("is_expired") val isExpired: Boolean = false,
    @SerialName("is_vacant") val isVacant: Boolean = false,
    @SerialName("owner_phone") val ownerPhone: String? = null,
    @SerialName("owner_name") val ownerName: String? = null,
    @SerialName("tenant_phone") val tenantPhone: String? = null,
    @SerialName("tenant_name") val tenantName: String? = null,
    @SerialName("vacancy_date") val vacancyDate: String? = null,
    @SerialName("unit_status") val unitStatus: String? = null,
    @SerialName("has_parking") val hasParking: Boolean? = null,
    @SerialName("has_storage") val hasStorage: Boolean? = null,
    @SerialName("has_elevator") val hasElevator: Boolean? = null,
    @SerialName("has_balcony") val hasBalcony: Boolean? = null,
    @SerialName("has_lobby") val hasLobby: Boolean? = null,
    @SerialName("has_pool") val hasPool: Boolean? = null,
    @SerialName("has_roof_garden") val hasRoofGarden: Boolean? = null,
    @SerialName("has_jacuzzi") val hasJacuzzi: Boolean? = null,
    @SerialName("has_gym") val hasGym: Boolean? = null,
    @SerialName("public_share") val publicShare: ListingPublicShareDto? = null,
    @SerialName("feature_profile") val featureProfile: ListingFeatureProfileDto? = null,
    @SerialName("listing_highlights") val listingHighlights: List<String> = emptyList(),
    @SerialName("feature_fields") val featureFields: List<ListingFeatureFieldDto> = emptyList(),
    @SerialName("published_at") val publishedAt: String? = null,
    @SerialName("expires_at") val expiresAt: String? = null,
    @SerialName("transaction_type") val transactionType: String? = null,
    val meta: ListingMetaDto? = null,
    @SerialName("linked_contacts") val linkedContacts: List<ListingLinkedContactDto> = emptyList(),
    val market: ListingMarketBenchmarkDto? = null,
    @SerialName("value_score") val valueScore: Double? = null,
    @SerialName("market_tier") val marketTier: String? = null,
    val verdict: String? = null,
    @SerialName("is_added_to_personal") val isAddedToPersonal: Boolean = false,
    @SerialName("personal_property_id") val personalPropertyId: Long? = null,
    val retention: ListingRetentionDto? = null,
    @SerialName("source_health") val sourceHealth: ListingSourceHealthDto? = null,
)

@Serializable
data class ListingMarketBenchmarkDto(
    @SerialName("value_score") val valueScore: Double? = null,
    @SerialName("market_tier") val marketTier: String? = null,
    @SerialName("short_verdict") val shortVerdict: String = "",
    val verdict: String = "",
    val label: String = "",
    val metric: String = "",
    @SerialName("listing_metric") val listingMetric: Double? = null,
    @SerialName("listing_metric_fmt") val listingMetricFmt: String = "",
    @SerialName("market_median") val marketMedian: Double? = null,
    @SerialName("market_median_fmt") val marketMedianFmt: String = "",
    @SerialName("diff_pct") val diffPct: Double? = null,
    @SerialName("diff_amount") val diffAmount: Double? = null,
    @SerialName("diff_amount_fmt") val diffAmountFmt: String = "",
    @SerialName("sample_count") val sampleCount: Int = 0,
    val note: String = "",
)

@Serializable
data class ListingMetaDto(
    val note: String = "",
    val tag: String = "",
    @SerialName("is_favorite") val isFavorite: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("tag_options") val tagOptions: List<String> = emptyList(),
)

@Serializable
data class ListingLinkedContactDto(
    val id: Long,
    @SerialName("customer_id") val customerId: Long,
    @SerialName("full_name") val fullName: String = "",
    val phone: String = "",
    val role: String = "",
    @SerialName("deal_type") val dealType: String = "",
    val notes: String = "",
    val status: String = "",
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class ListingMetaUpdateRequest(
    val note: String? = null,
    val tag: String? = null,
    @SerialName("is_favorite") val isFavorite: Boolean? = null,
)

@Serializable
data class ListingUpdateRequest(
    val title: String? = null,
    val price: Long? = null,
    val deposit: Long? = null,
    val rent: Long? = null,
    val area: Double? = null,
    val rooms: String? = null,
    val floor: String? = null,
    @SerialName("total_floors") val totalFloors: String? = null,
    @SerialName("build_year") val buildYear: String? = null,
    val neighborhood: String? = null,
    val city: String? = null,
    val district: String? = null,
    val street: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @SerialName("business_type") val businessType: String? = null,
    val description: String? = null,
    val link: String? = null,
    @SerialName("is_expired") val isExpired: Boolean? = null,
    @SerialName("is_vacant") val isVacant: Boolean? = null,
    @SerialName("owner_phone") val ownerPhone: String? = null,
    @SerialName("owner_name") val ownerName: String? = null,
    @SerialName("tenant_phone") val tenantPhone: String? = null,
    @SerialName("tenant_name") val tenantName: String? = null,
    @SerialName("vacancy_date") val vacancyDate: String? = null,
    val elevator: String? = null,
    val parking: String? = null,
    val storage: String? = null,
    val balcony: String? = null,
    val lobby: String? = null,
    val pool: String? = null,
    @SerialName("roof_garden") val roofGarden: String? = null,
    val jacuzzi: String? = null,
    val gym: String? = null,
    val images: List<String>? = null,
    val features: Map<String, String>? = null,
)

@Serializable
data class ActivityCreateRequest(
    @SerialName("activity_type") val activityType: String,
    val content: String = "",
    val title: String = "",
    val token: String = "",
)

@Serializable
data class NoteCreateRequest(
    val content: String,
    val title: String = "یادداشت",
)

@Serializable
data class ReminderCreateRequest(
    val title: String,
    @SerialName("due_at") val dueAt: String,
    val note: String = "",
    val recurrence: String = "",
    @SerialName("contact_id") val contactId: Long? = null,
    val token: String = "",
    @SerialName("radar_alert_id") val radarAlertId: Long? = null,
)

@Serializable
data class ReminderPatchRequest(
    val action: String? = null,
    val title: String? = null,
    val note: String? = null,
    @SerialName("due_at") val dueAt: String? = null,
    val recurrence: String? = null,
    val days: Int? = null,
    val hours: Int? = null,
)

@Serializable
data class TodayActionRequest(
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("reminder_id") val reminderId: Long? = null,
    val action: String = "complete",
    val days: Int = 1,
    val note: String = "",
)

@Serializable
data class LinkListingRequest(
    val token: String,
    val title: String = "",
    val price: String = "",
    val area: String = "",
    val link: String = "",
    val role: String = "پیشنهادی",
)

@Serializable
data class SendListingRequest(
    val token: String,
    val title: String = "",
    val price: String = "",
    val area: String = "",
    val link: String = "",
    val role: String = "پیشنهادی",
    val note: String = "",
    @SerialName("share_message") val shareMessage: String = "",
)

@Serializable
data class ContactUpdateRequest(
    @SerialName("full_name") val fullName: String? = null,
    val phone: String? = null,
    val status: String? = null,
    @SerialName("customer_type") val customerType: String? = null,
    val priority: String? = null,
    val notes: String? = null,
    val budget: Long? = null,
    @SerialName("budget_min") val budgetMin: Long? = null,
    @SerialName("budget_max") val budgetMax: Long? = null,
    @SerialName("deposit_min") val depositMin: Long? = null,
    @SerialName("deposit_max") val depositMax: Long? = null,
    @SerialName("rent_min") val rentMin: Long? = null,
    @SerialName("rent_max") val rentMax: Long? = null,
    @SerialName("property_type") val propertyType: String? = null,
    @SerialName("property_types") val propertyTypes: List<String>? = null,
    @SerialName("min_area") val minArea: Int? = null,
    @SerialName("max_area") val maxArea: Int? = null,
    val rooms: String? = null,
    val areas: String? = null,
    val streets: String? = null,
    @SerialName("builder_buy_property_types") val builderBuyPropertyTypes: String? = null,
    @SerialName("builder_buy_budget_min") val builderBuyBudgetMin: Long? = null,
    @SerialName("builder_buy_budget_max") val builderBuyBudgetMax: Long? = null,
    @SerialName("builder_buy_areas") val builderBuyAreas: String? = null,
    @SerialName("builder_buy_min_area") val builderBuyMinArea: Int? = null,
    @SerialName("builder_buy_max_area") val builderBuyMaxArea: Int? = null,
    val city: String? = null,
    val district: String? = null,
    val email: String? = null,
    val job: String? = null,
    val gender: String? = null,
    @SerialName("company_name") val companyName: String? = null,
    @SerialName("national_id") val nationalId: String? = null,
    @SerialName("lease_deadline") val leaseDeadline: String? = null,
    @SerialName("phone_alt") val phoneAlt: String? = null,
    val source: String? = null,
    val tags: String? = null,
    @SerialName("matching_tolerance_percent") val matchingTolerancePercent: Int? = null,
    @SerialName("rooms_min") val roomsMin: Int? = null,
    @SerialName("rooms_max") val roomsMax: Int? = null,
    @SerialName("year_min") val yearMin: Int? = null,
    @SerialName("year_max") val yearMax: Int? = null,
    @SerialName("floor_min") val floorMin: Int? = null,
    @SerialName("floor_max") val floorMax: Int? = null,
    @SerialName("want_parking") val wantParking: Boolean? = null,
    @SerialName("want_storage") val wantStorage: Boolean? = null,
    @SerialName("want_elevator") val wantElevator: Boolean? = null,
    @SerialName("social_links") val socialLinks: Map<String, String>? = null,
    @SerialName("active_channels") val activeChannels: List<String>? = null,
    @SerialName("reactivation_due_jalali") val reactivationDueJalali: String? = null,
    @SerialName("clear_archive_reactivation_due") val clearArchiveReactivationDue: Boolean? = null,
)

@Serializable
data class ContactArchivePatchRequest(
    @SerialName("is_archived") val isArchived: Boolean = true,
    @SerialName("archive_reason") val archiveReason: String = "",
    @SerialName("archive_note") val archiveNote: String = "",
    @SerialName("reactivation_due_jalali") val reactivationDueJalali: String = "",
)

@Serializable
data class ContactRestorePatchRequest(
    @SerialName("is_archived") val isArchived: Boolean = false,
    @SerialName("restore_status") val restoreStatus: String = "",
)

@Serializable
data class ContactBulkArchiveRequest(
    val action: String,
    @SerialName("contact_ids") val contactIds: List<Long>,
    val reason: String = "",
    @SerialName("restore_status") val restoreStatus: String = "",
)

@Serializable
data class ContactBulkArchiveResultDto(
    val archived: Int = 0,
    val restored: Int = 0,
    val skipped: Int = 0,
    val errors: Int = 0,
    val message: String = "",
    val partial: Boolean = false,
    val complete: Boolean = false,
)

@Serializable
data class PaginatedResult<T>(
    val items: List<T>,
    val page: Int,
    val total: Int,
    val hasMore: Boolean,
    val neighborhoods: List<String> = emptyList(),
    val sort: String? = null,
    val archiveKpi: ArchiveKpiDto? = null,
    val streets: List<String>? = null,
    @SerialName("street_counts") val streetCounts: Map<String, Int> = emptyMap(),
)

@Serializable
data class SyncPushRequest(
    val operations: List<SyncOperation>,
)

@Serializable
data class SyncOperation(
    @SerialName("op_id") val opId: String,
    val entity: String,
    val action: String,
    val payload: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
)

@Serializable
data class SyncPushResultData(
    val mapped: List<SyncMappedOp> = emptyList(),
    val conflicts: List<SyncConflictOp> = emptyList(),
)

@Serializable
data class SyncMappedOp(
    @SerialName("op_id") val opId: String,
    @SerialName("server_id") val serverId: Long,
)

@Serializable
data class SyncConflictOp(
    @SerialName("op_id") val opId: String,
    val reason: String = "",
)

@Serializable
data class SyncPullData(
    @SerialName("server_time") val serverTime: String,
    val entities: List<String> = emptyList(),
    val contacts: SyncEntityBatch<ContactDto>? = null,
    val deals: SyncEntityBatch<DealDto>? = null,
    val properties: SyncEntityBatch<PropertyDto>? = null,
    val reminders: SyncEntityBatch<ReminderDto>? = null,
    val activities: SyncEntityBatch<ActivityDto>? = null,
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("next_cursor") val nextCursor: String? = null,
    @SerialName("sync_protocol") val syncProtocol: Int = 1,
)

@Serializable
data class SyncEntityBatch<T>(
    val upserted: List<T> = emptyList(),
    @SerialName("deleted_ids") val deletedIds: List<Long> = emptyList(),
)

@Serializable
data class DatasetInsightsMetaDto(
    @SerialName("row_count") val rowCount: Int = 0,
    @SerialName("clean_count") val cleanCount: Int = 0,
    @SerialName("geo_count") val geoCount: Int = 0,
    @SerialName("transaction_type") val transactionType: String = "",
    @SerialName("is_rent") val isRent: Boolean = false,
    @SerialName("filter_value_label") val filterValueLabel: String = "قیمت",
)

@Serializable
data class DatasetMarketAiRequest(val consent: Boolean)

@Serializable
data class DatasetInsightsData(
    val dataset: DatasetDto? = null,
    val meta: DatasetInsightsMetaDto = DatasetInsightsMetaDto(),
    val confidence: kotlinx.serialization.json.JsonElement? = null,
    val header: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    @SerialName("quick_snapshot")
    val quickSnapshot: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    val neighborhoods: List<kotlinx.serialization.json.JsonElement> = emptyList(),
    val opportunities: List<kotlinx.serialization.json.JsonElement> = emptyList(),
    val insights: List<kotlinx.serialization.json.JsonElement> = emptyList(),
    val negotiation: List<kotlinx.serialization.json.JsonElement> = emptyList(),
    @SerialName("price_analysis") val priceAnalysis: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    @SerialName("market_depth") val marketDepth: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    @SerialName("metric_col") val metricColumn: String = "",
    @SerialName("area_segments") val areaSegments: List<kotlinx.serialization.json.JsonElement> = emptyList(),
    @SerialName("amenities_coverage") val amenitiesCoverage: kotlinx.serialization.json.JsonElement? = null,
    @SerialName("data_quality") val dataQuality: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    @SerialName("market_sentiment") val marketSentiment: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    @SerialName("outlier_details") val outlierDetails: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
)

@Serializable
data class DatasetMapMarkerDto(
    val lat: Double? = null,
    val lng: Double? = null,
    val token: String? = null,
    val title: String? = null,
    val price: Long? = null,
    @SerialName("price_label") val priceLabel: String? = null,
    @SerialName("deposit_label") val depositLabel: String? = null,
    @SerialName("rent_label") val rentLabel: String? = null,
    val area: Double? = null,
    @SerialName("area_label") val areaLabel: String? = null,
    val rooms: String? = null,
    @SerialName("pps_label") val ppsLabel: String? = null,
    val neighborhood: String? = null,
    val city: String? = null,
    val district: String? = null,
    val street: String? = null,
    val thumb: String? = null,
    @SerialName("is_consultant") val isConsultant: Boolean = false,
    @SerialName("is_disguised") val isDisguised: Boolean = false,
    @SerialName("seller_type") val sellerType: String? = null,
    @SerialName("advertiser_signal") val advertiserSignal: String? = null,
    @SerialName("market_tier") val marketTier: String? = null,
    val verdict: String? = null,
    @SerialName("value_score") val valueScore: Double? = null,
    @SerialName("filter_value") @Serializable(with = MapMoneyLongSerializer::class) val filterValue: Long? = null,
    @SerialName("location_label") val locationLabel: String? = null,
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("deal_mode") val dealMode: String? = null,
    @SerialName("transaction_status") val transactionStatus: String? = null,
    @SerialName("dataset_id") val datasetId: String? = null,
    @SerialName("dataset_name") val datasetName: String? = null,
    val color: String? = null,
    val quartile: Int? = null,
)

@Serializable
data class DatasetMapData(
    val dataset: DatasetDto? = null,
    val markers: List<DatasetMapMarkerDto> = emptyList(),
    @SerialName("geo_count") val geoCount: Int = 0,
    @SerialName("markers_shown") val markersShown: Int = 0,
    @SerialName("consultant_count") val consultantCount: Int = 0,
    @SerialName("personal_count") val personalCount: Int = 0,
    val config: DatasetMapConfigDto? = null,
)

@Serializable
data class DatasetMapConfigDto(
    @SerialName("dataset_name") val datasetName: String? = null,
    @SerialName("dataset_city") val datasetCity: String? = null,
    @SerialName("is_rent") val isRent: Boolean = false,
    @SerialName("filter_value_label") val filterValueLabel: String? = null,
)

@Serializable
data class PropertyContactMatchItemDto(
    @SerialName("customer_id") val customerId: Long,
    val score: Int = 0,
    @SerialName("full_name") val fullName: String? = null,
    val name: String? = null,
    val phone: String? = null,
    @SerialName("customer_type") val customerType: String? = null,
    val reasons: List<String> = emptyList(),
    val areas: String? = null,
    @SerialName("budget_label") val budgetLabel: String? = null,
    @SerialName("property_type") val propertyType: String? = null,
    @SerialName("intent_label") val intentLabel: String? = null,
    val status: String? = null,
    @SerialName("active_channels") val activeChannels: List<String> = emptyList(),
    @SerialName("social_links") val socialLinks: Map<String, String> = emptyMap(),
) {
    fun displayName(): String = fullName?.takeIf { it.isNotBlank() }
        ?: name?.takeIf { it.isNotBlank() }
        ?: "بدون نام"
}

@Serializable
data class PropertyContactMatchesData(
    val eligible: Boolean = false,
    val forbidden: Boolean = false,
    val message: String? = null,
    val matches: List<PropertyContactMatchItemDto> = emptyList(),
    @SerialName("total_count") val totalCount: Int = 0,
    @SerialName("match_page") val matchPage: Int = 1,
    @SerialName("match_page_size") val matchPageSize: Int = 0,
    @SerialName("has_more") val hasMore: Boolean = false,
)

@Serializable
data class PropertySuggestContactsRequest(
    @SerialName("customer_ids") val customerIds: List<Long>,
    val note: String? = null,
)

@Serializable
data class MessageTemplateDto(
    val id: Long,
    val title: String = "",
    val body: String = "",
    val category: String = "",
)

@Serializable
data class SavedFilterDto(
    val id: Long,
    val name: String = "",
    val scope: String = "",
    val entity: String = "",
    val params: Map<String, String> = emptyMap(),
    val payload: Map<String, String> = emptyMap(),
    @SerialName("is_pinned") val isPinned: Boolean = false,
    @SerialName("param_count") val paramCount: Int = 0,
    @SerialName("new_count") val newCount: Int = 0,
    @SerialName("updated_at") val updatedAt: String? = null,
) {
    val resolvedScope: String get() = scope.ifBlank { entity }
    val resolvedParams: Map<String, String>
        get() = params.ifEmpty { payload }
}

@Serializable
data class SavedFilterCreateRequest(
    val name: String,
    val scope: String,
    val params: Map<String, String>,
    @SerialName("is_pinned") val isPinned: Boolean = false,
)

@Serializable
data class SupportTicketStatsDto(
    val total: Int = 0,
    val open: Int = 0,
    @SerialName("waiting_user") val waitingUser: Int = 0,
    val closed: Int = 0,
    @SerialName("unread_replies") val unreadReplies: Int = 0,
)

@Serializable
data class SupportTicketsPage(
    val tickets: List<SupportTicketDto> = emptyList(),
    val stats: SupportTicketStatsDto = SupportTicketStatsDto(),
    val total: Int = 0,
)

@Serializable
data class SupportTicketDto(
    val id: Long,
    @SerialName("ticket_number") val ticketNumber: String = "",
    val subject: String = "",
    val status: String = "",
    val priority: String = "",
    val category: String = "",
    @SerialName("user_has_unread") val userHasUnread: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("last_message_at") val lastMessageAt: String? = null,
    @SerialName("closed_at") val closedAt: String? = null,
    val description: String = "",
    val messages: List<SupportTicketMessageDto> = emptyList(),
)

@Serializable
data class SupportTicketMessageDto(
    val id: Long,
    val body: String = "",
    @SerialName("is_staff_reply") val isStaffReply: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("author_name") val authorName: String = "",
    val attachments: List<SupportTicketAttachmentDto> = emptyList(),
)

@Serializable
data class SupportTicketAttachmentDto(
    val id: Long,
    @SerialName("original_filename") val originalFilename: String = "",
    @SerialName("file_size") val fileSize: Long = 0,
    val url: String = "",
)

@Serializable
data class SupportTicketCreateRequest(
    val subject: String,
    val body: String,
    val category: String = "other",
    val priority: String = "normal",
)

@Serializable
data class SupportTicketReplyResult(
    val ticket: SupportTicketDto? = null,
    val message: SupportTicketMessageDto? = null,
)

@Serializable
data class AiQuotaData(
    val remaining: Int = 0,
    val limit: Int = 0,
    @SerialName("plan_label") val planLabel: String? = null,
    val enabled: Boolean = true,
    @SerialName("has_license") val hasLicense: Boolean = false,
    @SerialName("is_unlimited") val isUnlimited: Boolean = false,
    @SerialName("upgrade_url") val upgradeUrl: String? = null,
)

@Serializable
enum class AiShareCopyMode {
    @SerialName("welcome") WELCOME,
    @SerialName("message") MESSAGE,
    @SerialName("radar_share") RADAR_SHARE,
}

@Serializable
data class AiShareCopyRequest(
    val mode: AiShareCopyMode,
    @SerialName("current_text") val currentText: String = "",
)

@Serializable
data class AiShareCopyResult(
    val mode: AiShareCopyMode,
    val text: String,
)

@Serializable
data class AiDraftMessageRequest(
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("listing_token") val listingToken: String? = null,
    val tone: String = "رسمی",
    val intent: String? = null,
    val notes: String? = null,
)

@Serializable
data class AiSummarizeListingRequest(
    @SerialName("listing_token") val listingToken: String,
)

@Serializable
data class AiSummarizePropertyRequest(
    @SerialName("property_id") val propertyId: Long,
)

@Serializable
data class AiAccessibilitySnapshotDto(
    val score: Int? = null,
    @SerialName("grade_label") val gradeLabel: String = "",
    @SerialName("radius_label") val radiusLabel: String = "",
    @SerialName("precision_note") val precisionNote: String = "",
    @SerialName("fetched_at_label") val fetchedAtLabel: String = "",
    val nearest: List<String> = emptyList(),
    @SerialName("top_groups") val topGroups: List<String> = emptyList(),
)

@Serializable
data class AiSummaryDetail(
    val accessibility: AiAccessibilitySnapshotDto? = null,
    val summary: String = "",
    val highlights: List<String> = emptyList(),
    @SerialName("negotiation_tip") val negotiationTip: String = "",
)

@Serializable
data class AiTextResult(
    val text: String = "",
    @SerialName("quota_remaining") val quotaRemaining: Int? = null,
    @SerialName("is_fallback") val isFallback: Boolean = false,
    val source: String? = null,
    val provider: String? = null,
    val model: String? = null,
    @SerialName("model_label") val modelLabel: String? = null,
    @SerialName("summary") val summaryDetail: AiSummaryDetail? = null,
)

@Serializable
data class CloudExtractionCreateRequest(
    @SerialName("city_id") val cityId: String,
    val category: String,
    @SerialName("district_ids") val districtIds: List<String> = emptyList(),
    @SerialName("max_items") val maxItems: Int = 200,
    @SerialName("advertiser_filter") val advertiserFilter: String = "all",
    @SerialName("search_query") val searchQuery: String? = null,
    @SerialName("city_name") val cityName: String? = null,
    @SerialName("category_label") val categoryLabel: String? = null,
    @SerialName("district_names") val districtNames: List<String> = emptyList(),
)

@Serializable
data class CloudExtractionJobDto(
    val id: Long,
    val status: String = "queued",
    @SerialName("max_items") val maxItems: Int = 0,
    @SerialName("ingested_count") val ingestedCount: Int = 0,
    @SerialName("dataset_id") val datasetId: String? = null,
    val error: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("finished_at") val finishedAt: String? = null,
    val filters: Map<String, kotlinx.serialization.json.JsonElement> = emptyMap(),
)

@Serializable
data class AppVersionData(
    @SerialName("package_id") val packageId: String = "ir.divarfiling.mobile",
    @SerialName("version_name") val versionName: String = "",
    @SerialName("version_code") val versionCode: Int = 0,
    @SerialName("min_supported_version_code") val minSupportedVersionCode: Int = 0,
    @SerialName("force_update") val forceUpdate: Boolean = false,
    val available: Boolean = false,
    @SerialName("update_available") val updateAvailable: Boolean = false,
    @SerialName("apk_url") val apkUrl: String = "",
    @SerialName("apk_filename") val apkFilename: String = "",
    @SerialName("apk_size_bytes") val apkSizeBytes: Long = 0,
    @SerialName("apk_size_label") val apkSizeLabel: String = "",
    @SerialName("apk_sha256") val apkSha256: String = "",
    @SerialName("release_notes") val releaseNotes: String = "",
    @SerialName("min_android") val minAndroid: String = "",
    @SerialName("store_url") val storeUrl: String = "",
    @SerialName("website_url") val websiteUrl: String = "",
)

@Serializable
data class TeamUnreadDto(
    val messages: Int = 0,
    val notifications: Int = 0,
    val announcements: Int = 0,
    val total: Int = 0,
)

@Serializable
data class TeamAgencyDto(
    val id: Long = 0,
    val name: String = "",
    val slug: String = "",
    @SerialName("logo_url") val logoUrl: String = "",
)

@Serializable
data class TeamMembershipDto(
    val id: Long = 0,
    val role: String = "",
    @SerialName("role_label") val roleLabel: String = "",
    val title: String = "",
)

@Serializable
data class TeamPermissionsDto(
    @SerialName("can_manage") val canManage: Boolean = false,
    @SerialName("can_operate_inbox") val canOperateInbox: Boolean = false,
    @SerialName("can_broadcast") val canBroadcast: Boolean = false,
    @SerialName("messages_enabled") val messagesEnabled: Boolean = false,
    @SerialName("announcements_enabled") val announcementsEnabled: Boolean = false,
    @SerialName("can_manage_agency") val canManageAgency: Boolean = false,
    @SerialName("can_invite") val canInvite: Boolean = false,
    @SerialName("can_manage_seats") val canManageSeats: Boolean = false,
)

@Serializable
data class TeamOverviewDto(
    @SerialName("has_agency") val hasAgency: Boolean = false,
    val agency: TeamAgencyDto? = null,
    val membership: TeamMembershipDto? = null,
    val permissions: TeamPermissionsDto = TeamPermissionsDto(),
    val unread: TeamUnreadDto = TeamUnreadDto(),
    @SerialName("members_count") val membersCount: Int = 0,
    @SerialName("inbox_leads_count") val inboxLeadsCount: Int = 0,
)

@Serializable
data class TeamMemberDto(
    val id: Long,
    @SerialName("user_id") val userId: Long = 0,
    val name: String = "",
    val phone: String = "",
    val role: String = "",
    @SerialName("role_label") val roleLabel: String = "",
    val title: String = "",
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class TeamMembersPayload(
    val members: List<TeamMemberDto> = emptyList(),
    val count: Int = 0,
)

@Serializable
data class TeamMessageAttachmentDto(
    val id: Long = 0,
    val name: String = "",
    val size: Long = 0,
    @SerialName("content_type") val contentType: String = "",
    val url: String = "",
)

@Serializable
data class TeamChatMessageDto(
    val id: Long,
    val body: String = "",
    @SerialName("sender_id") val senderId: Long? = null,
    @SerialName("sender_name") val senderName: String = "",
    @SerialName("is_mine") val isMine: Boolean = false,
    @SerialName("can_delete") val canDelete: Boolean = false,
    @SerialName("created_at") val createdAt: String = "",
    val attachments: List<TeamMessageAttachmentDto> = emptyList(),
)

@Serializable
data class TeamThreadDto(
    val id: Long,
    val kind: String = "direct",
    val subject: String = "",
    @SerialName("participants_label") val participantsLabel: String = "",
    @SerialName("is_starred") val isStarred: Boolean = false,
    @SerialName("is_archived") val isArchived: Boolean = false,
    @SerialName("unread_count") val unreadCount: Int = 0,
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("last_message") val lastMessage: TeamChatMessageDto? = null,
)

@Serializable
data class TeamThreadsPayload(
    val threads: List<TeamThreadDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val folder: String = "inbox",
)

@Serializable
data class TeamThreadDetailDto(
    val thread: TeamThreadDto? = null,
    val messages: List<TeamChatMessageDto> = emptyList(),
)

@Serializable
data class TeamSendMessageRequest(
    val kind: String = "direct",
    val body: String = "",
    val subject: String? = null,
    @SerialName("recipient_member_id") val recipientMemberId: Long? = null,
    @SerialName("target_roles") val targetRoles: List<String> = emptyList(),
)

@Serializable
data class TeamReplyRequest(
    val body: String,
)

@Serializable
data class TeamThreadStateRequest(
    @SerialName("is_starred") val isStarred: Boolean? = null,
    @SerialName("is_archived") val isArchived: Boolean? = null,
)

@Serializable
data class TeamAnnouncementDto(
    val id: Long,
    val title: String = "",
    val body: String = "",
    @SerialName("body_preview") val bodyPreview: String = "",
    val importance: String = "normal",
    @SerialName("is_pinned") val isPinned: Boolean = false,
    @SerialName("is_read") val isRead: Boolean = false,
    val status: String = "active",
    @SerialName("published_at") val publishedAt: String = "",
    @SerialName("created_by") val createdBy: String = "",
    @SerialName("attachment_url") val attachmentUrl: String = "",
)

@Serializable
data class TeamAnnouncementsPayload(
    val announcements: List<TeamAnnouncementDto> = emptyList(),
    val total: Int = 0,
    val unread: Int = 0,
)

@Serializable
data class TeamAnnouncementDetailPayload(
    val announcement: TeamAnnouncementDto? = null,
)

@Serializable
data class TeamPanelNotificationDto(
    val id: Long,
    val kind: String = "",
    val title: String = "",
    val body: String = "",
    val link: String = "",
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
data class TeamPanelNotificationsPayload(
    val notifications: List<TeamPanelNotificationDto> = emptyList(),
    val unread: Int = 0,
)

@Serializable
data class TeamLeadDto(
    val id: Long,
    val name: String = "",
    val phone: String = "",
    val source: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("need_summary") val needSummary: String = "",
    @SerialName("assigned_to") val assignedTo: Long? = null,
    val status: String = "",
)

@Serializable
data class AgencyKpisDto(
    @SerialName("active_members") val activeMembers: Int = 0,
    @SerialName("unassigned_leads") val unassignedLeads: Int = 0,
    @SerialName("team_followups_today") val teamFollowupsToday: Int = 0,
    @SerialName("active_deals") val activeDeals: Int = 0,
)

@Serializable
data class AgencySeatsSummaryDto(
    val total: Int = 0,
    val assigned: Int = 0,
    val available: Int = 0,
    val purchased: Int = 0,
    @SerialName("expires_at") val expiresAt: String = "",
    val status: String = "",
)

@Serializable
data class AgencyAttentionDto(
    val kind: String = "",
    val title: String = "",
    val subtitle: String = "",
    val count: Int = 0,
    val level: String = "",
)

@Serializable
data class AgencyHomeDto(
    @SerialName("has_agency") val hasAgency: Boolean = false,
    val agency: TeamAgencyDto? = null,
    val membership: TeamMembershipDto? = null,
    val permissions: TeamPermissionsDto = TeamPermissionsDto(),
    val unread: TeamUnreadDto = TeamUnreadDto(),
    @SerialName("members_count") val membersCount: Int = 0,
    @SerialName("inbox_leads_count") val inboxLeadsCount: Int = 0,
    val kpis: AgencyKpisDto = AgencyKpisDto(),
    val attention: List<AgencyAttentionDto> = emptyList(),
    val seats: AgencySeatsSummaryDto? = null,
    val capabilities: AgencySpaceCapabilitiesDto = AgencySpaceCapabilitiesDto(),
    @SerialName("space_kpis") val spaceKpis: AgencySpaceHeaderKpisDto? = null,
    @SerialName("team_activity") val teamActivity: List<AgencyActivityDto> = emptyList(),
)

@Serializable
data class AgencyAdvisorDto(
    val id: Long,
    @SerialName("user_id") val userId: Long = 0,
    val name: String = "",
    val phone: String = "",
    val role: String = "",
    @SerialName("role_label") val roleLabel: String = "",
    val title: String = "",
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("has_seat") val hasSeat: Boolean = false,
    @SerialName("license_id") val licenseId: Long? = null,
    val sequence: Int? = null,
    val plan: String = "",
    /** وضعیت لایسنس صندلی از API (مثلاً active) — فقط وقتی صندلی تخصیص‌یافته */
    val status: String = "",
    @SerialName("expires_at") val expiresAt: String = "",
    @SerialName("active_leads") val activeLeads: Int = 0,
    @SerialName("active_deals") val activeDeals: Int = 0,
    @SerialName("membership_status") val membershipStatus: String = "",
)

@Serializable
data class AgencyInvitationDto(
    val id: Long,
    val phone: String = "",
    val role: String = "",
    @SerialName("role_label") val roleLabel: String = "",
    val status: String = "",
    @SerialName("expires_at") val expiresAt: String = "",
    @SerialName("created_at") val createdAt: String = "",
)

@Serializable
data class AgencyAdvisorsPayload(
    val advisors: List<AgencyAdvisorDto> = emptyList(),
    val invitations: List<AgencyInvitationDto> = emptyList(),
    val count: Int = 0,
)

@Serializable
data class AgencyMemberPerformanceDto(
    val contacts: Int = 0,
    val calls: Int = 0,
    val visits: Int = 0,
    @SerialName("active_deals") val activeDeals: Int = 0,
    @SerialName("deals_closed") val dealsClosed: Int = 0,
    @SerialName("score_pct") val scorePct: Int = 0,
    val rank: Int? = null,
)

@Serializable
data class AgencyAdvisorDetailPayload(
    val member: TeamMemberDto,
    @SerialName("membership_status") val membershipStatus: String = "",
    val email: String = "",
    val seat: AgencyAdvisorSeatDto = AgencyAdvisorSeatDto(),
    val performance: AgencyMemberPerformanceDto = AgencyMemberPerformanceDto(),
    val stats: AgencyAdvisorStatsDto = AgencyAdvisorStatsDto(),
    val goals: List<AgencyTeamGoalDto> = emptyList(),
    @SerialName("assignable_roles") val assignableRoles: List<AgencyAssignableRoleDto> = emptyList(),
    @SerialName("recent_activity") val recentActivity: List<AgencyActivityDto> = emptyList(),
    val permissions: AgencyAdvisorPermissionsDto = AgencyAdvisorPermissionsDto(),
    @SerialName("section_counts") val sectionCounts: AgencyAdvisorSectionCountsDto = AgencyAdvisorSectionCountsDto(),
    @SerialName("can_view_workspace") val canViewWorkspace: Boolean = false,
)

@Serializable
data class AgencyAdvisorSectionCountsDto(
    val contacts: Int = 0,
    val properties: Int = 0,
    val datasets: Int = 0,
    val deals: Int = 0,
    val contracts: Int = 0,
)

@Serializable
data class AgencyAdvisorPeriodMetricDto(
    val total: Int = 0,
    val period: Int = 0,
    @SerialName("delta_pct") val deltaPct: Double? = null,
)

@Serializable
data class AgencyAdvisorOverviewDto(
    @SerialName("period_days") val periodDays: Int = 30,
    val contacts: AgencyAdvisorPeriodMetricDto = AgencyAdvisorPeriodMetricDto(),
    val properties: AgencyAdvisorPeriodMetricDto = AgencyAdvisorPeriodMetricDto(),
    val datasets: AgencyAdvisorPeriodMetricDto = AgencyAdvisorPeriodMetricDto(),
    @SerialName("deals_active") val dealsActive: Int = 0,
    @SerialName("deals_closed") val dealsClosed: Int = 0,
    val contracts: Int = 0,
    @SerialName("open_tasks") val openTasks: Int = 0,
    @SerialName("last_activity") val lastActivity: String = "",
    @SerialName("last_activity_display") val lastActivityDisplay: String = "",
)

@Serializable
data class AgencyAdvisorWorkspacePayload(
    val tab: String = "",
    @SerialName("member_id") val memberId: Long = 0,
    @SerialName("period_days") val periodDays: Int = 30,
    val overview: AgencyAdvisorOverviewDto? = null,
    val counts: AgencyAdvisorSectionCountsDto? = null,
    val items: List<AgencyAdvisorWorkspaceItemDto> = emptyList(),
    val datasets: List<AgencyAdvisorWorkspaceDatasetDto> = emptyList(),
    val listings: List<AgencyAdvisorWorkspaceListingDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    @SerialName("num_pages") val numPages: Int = 1,
    @SerialName("dataset_id") val datasetId: String = "",
)

@Serializable
data class AgencyAdvisorWorkspaceItemDto(
    val id: Long = 0,
    val name: String = "",
    val phone: String = "",
    val status: String = "",
    val title: String = "",
    val region: String = "",
    @SerialName("transaction_status") val transactionStatus: String = "",
    @SerialName("deal_mode") val dealMode: String = "",
    @SerialName("property_type") val propertyType: String = "",
    val stage: String = "",
    @SerialName("customer_name") val customerName: String = "",
    @SerialName("property_title") val propertyTitle: String = "",
    @SerialName("internal_number") val internalNumber: String = "",
    @SerialName("deal_title") val dealTitle: String = "",
    @SerialName("next_follow_up_display") val nextFollowUpDisplay: String = "",
    @SerialName("created_at_display") val createdAtDisplay: String = "",
    @SerialName("updated_at_display") val updatedAtDisplay: String = "",
    val label: String = "",
    val detail: String = "",
    val type: String = "",
)

@Serializable
data class AgencyAdvisorWorkspaceDatasetDto(
    val id: String = "",
    val name: String = "",
    @SerialName("listing_count") val listingCount: Int = 0,
    @SerialName("updated_at_display") val updatedAtDisplay: String = "",
)

@Serializable
data class AgencyAdvisorWorkspaceListingDto(
    val id: Long = 0,
    val token: String = "",
    val title: String = "",
    val district: String = "",
    @SerialName("price_label") val priceLabel: String = "",
    @SerialName("created_at_display") val createdAtDisplay: String = "",
    @SerialName("dataset_id") val datasetId: String = "",
    @SerialName("dataset_name") val datasetName: String = "",
)

@Serializable
data class AgencyAdvisorStatsDto(
    @SerialName("active_leads") val activeLeads: Int = 0,
    @SerialName("active_deals") val activeDeals: Int = 0,
)

@Serializable
data class AgencyAssignableRoleDto(
    val value: String = "",
    val label: String = "",
)

@Serializable
data class AgencyActivityFeedPayload(
    val events: List<AgencyActivityDto> = emptyList(),
    val advisors: List<TeamMemberDto> = emptyList(),
    @SerialName("can_filter_advisor") val canFilterAdvisor: Boolean = false,
    @SerialName("event_type") val eventType: String = "",
    @SerialName("event_types") val eventTypes: List<String> = emptyList(),
    @SerialName("event_type_options") val eventTypeOptions: List<AgencyEventTypeOptionDto> = emptyList(),
)

@Serializable
data class AgencyInvitePreviewPayload(
    val valid: Boolean = false,
    @SerialName("can_accept") val canAccept: Boolean = false,
    val error: String = "",
    val invitation: AgencyInvitePreviewInvitationDto = AgencyInvitePreviewInvitationDto(),
    val agency: AgencyInvitePreviewAgencyDto = AgencyInvitePreviewAgencyDto(),
    @SerialName("inviter_name") val inviterName: String = "",
    @SerialName("consent_version") val consentVersion: String = "",
    @SerialName("user_authenticated") val userAuthenticated: Boolean = false,
    @SerialName("user_phone_matches") val userPhoneMatches: Boolean = false,
)

@Serializable
data class AgencyInvitePreviewInvitationDto(
    val id: Long = 0,
    val status: String = "",
    val role: String = "",
    @SerialName("role_label") val roleLabel: String = "",
    @SerialName("masked_phone") val maskedPhone: String = "",
    @SerialName("expires_at") val expiresAt: String = "",
)

@Serializable
data class AgencyInvitePreviewAgencyDto(
    val id: Long = 0,
    val name: String = "",
)

@Serializable
data class AgencyInviteRespondRequest(
    val token: String,
    val action: String,
    @SerialName("consent_acknowledged") val consentAcknowledged: Boolean = false,
)

@Serializable
data class AgencyInviteRespondPayload(
    val action: String = "",
    @SerialName("agency_id") val agencyId: Long = 0,
    @SerialName("member_id") val memberId: Long? = null,
)

@Serializable
data class AgencySettingsPayload(
    val name: String = "",
    val slug: String = "",
    @SerialName("lead_routing_policy") val leadRoutingPolicy: String = "",
    @SerialName("lead_routing_options") val leadRoutingOptions: List<AgencyLeadRoutingOptionDto> = emptyList(),
    val permissions: AgencySettingsPermissionsDto = AgencySettingsPermissionsDto(),
)

@Serializable
data class AgencyLeadRoutingOptionDto(
    val value: String = "",
    val label: String = "",
)

@Serializable
data class AgencySettingsPermissionsDto(
    @SerialName("can_edit") val canEdit: Boolean = false,
)

@Serializable
data class AgencySettingsPatchRequest(
    val name: String? = null,
    @SerialName("lead_routing_policy") val leadRoutingPolicy: String? = null,
)

@Serializable
data class AgencyAuditPayload(
    val timeline: AgencyAuditTimelineDto = AgencyAuditTimelineDto(),
)

@Serializable
data class AgencyAuditTimelineDto(
    val groups: List<AgencyAuditGroupDto> = emptyList(),
)

@Serializable
data class AgencyAuditGroupDto(
    val label: String = "",
    val entries: List<AgencyAuditEntryDto> = emptyList(),
)

@Serializable
data class AgencyAuditEntryDto(
    val id: Long = 0,
    val title: String = "",
    val summary: String = "",
    @SerialName("actor_name") val actorName: String = "",
    @SerialName("time_label") val timeLabel: String = "",
)

@Serializable
data class AgencySpaceBulkModerateRequest(
    val action: String,
    @SerialName("item_ids") val itemIds: List<Long>,
    val reason: String = "",
)

@Serializable
data class AgencySpaceBulkModeratePayload(
    val action: String = "",
    val results: List<AgencySpaceBulkModerateResultDto> = emptyList(),
    val succeeded: Int = 0,
    val failed: Int = 0,
)

@Serializable
data class AgencySpaceBulkModerateResultDto(
    @SerialName("item_id") val itemId: Long = 0,
    val ok: Boolean = false,
    val status: String = "",
    val error: String = "",
)

@Serializable
data class AgencyAdvisorSeatDto(
    @SerialName("has_seat") val hasSeat: Boolean = false,
    @SerialName("license_id") val licenseId: Long? = null,
    val sequence: Int? = null,
    val plan: String = "",
    val status: String = "",
    @SerialName("expires_at") val expiresAt: String = "",
)

@Serializable
data class AgencyAdvisorPermissionsDto(
    @SerialName("can_manage_member") val canManageMember: Boolean = false,
    @SerialName("can_manage_seat") val canManageSeat: Boolean = false,
    @SerialName("can_set_role") val canSetRole: Boolean = false,
    @SerialName("can_transfer_leads") val canTransferLeads: Boolean = false,
)

@Serializable
data class AgencyActivityDto(
    val id: Long,
    @SerialName("event_type") val eventType: String = "",
    @SerialName("event_label") val eventLabel: String = "",
    val title: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("actor_name") val actorName: String = "",
)

@Serializable
data class AgencyEventTypeOptionDto(
    val value: String = "",
    val label: String = "",
)

@Serializable
data class AgencySeatsPayload(
    val seats: AgencySeatsSummaryDto? = null,
    val members: List<AgencyAdvisorDto> = emptyList(),
    @SerialName("available_licenses") val availableLicenses: List<AgencyAvailableLicenseDto> = emptyList(),
)

@Serializable
data class AgencyAvailableLicenseDto(
    val id: Long,
    val sequence: Int = 0,
    val plan: String = "",
)

@Serializable
data class AgencyPerformanceMemberDto(
    @SerialName("member_id") val memberId: Long? = null,
    @SerialName("user_id") val userId: Long? = null,
    val name: String = "",
    val role: String = "",
    val contacts: Int = 0,
    val calls: Int = 0,
    val visits: Int = 0,
    @SerialName("active_deals") val activeDeals: Int = 0,
    @SerialName("deals_closed") val dealsClosed: Int = 0,
    @SerialName("score_pct") val scorePct: Int = 0,
    val rank: Int? = null,
)

@Serializable
data class AgencyPerformancePayload(
    val days: Int = 7,
    val totals: Map<String, Int> = emptyMap(),
    val members: List<AgencyPerformanceMemberDto> = emptyList(),
    val goals: List<AgencyTeamGoalDto> = emptyList(),
)

@Serializable
data class AgencyTeamGoalDto(
    @SerialName("member_name") val memberName: String = "",
    val metric: String = "",
    val target: Int = 0,
    val actual: Int = 0,
    val pct: Int = 0,
    @SerialName("period_label") val periodLabel: String = "",
)

@Serializable
data class AgencyAdvisorActionRequest(
    val action: String,
    val role: String? = null,
)

@Serializable
data class AgencyInviteRequest(
    val phone: String,
    val role: String = "advisor",
)

@Serializable
data class AgencyInvitationActionRequest(
    val action: String,
)

@Serializable
data class AgencySeatMutationRequest(
    val action: String = "assign",
    @SerialName("license_id") val licenseId: Long,
    @SerialName("member_user_id") val memberUserId: Long? = null,
)

@Serializable
data class TeamLeadAssignRequest(
    @SerialName("member_id") val memberId: Long,
)

@Serializable
data class TeamLeadTransferRequest(
    @SerialName("member_id") val memberId: Long,
    val note: String? = null,
)

@Serializable
data class TeamLeadsPayload(
    val leads: List<TeamLeadDto> = emptyList(),
    val count: Int = 0,
)

@Serializable
data class TeamCreateLeadRequest(
    val action: String,
    val name: String,
    val phone: String,
    val source: String,
    val notes: String,
)

@Serializable
data class TeamAssignLeadsRequest(
    @SerialName("member_id") val memberId: Long,
    @SerialName("customer_ids") val customerIds: List<Long>,
)

@Serializable
data class ContactTeamAssignRequest(
    @SerialName("member_id") val memberId: Long,
)

@Serializable
data class ContactTeamTransferRequest(
    @SerialName("member_id") val memberId: Long,
    val note: String? = null,
)

@Serializable
data class TeamCreateAnnouncementRequest(
    val title: String,
    val body: String,
    val importance: String = "normal",
    @SerialName("is_pinned") val isPinned: Boolean = false,
    @SerialName("target_roles") val targetRoles: List<String> = emptyList(),
)

data class TeamActionRequest(
    val action: String = "read",
    @SerialName("notification_id") val notificationId: Long? = null,
)

@Serializable
data class ContractNextActionDto(
    val label: String = "",
    val action: String = "",
    @SerialName("web_path") val webPath: String = "",
    @SerialName("native_target") val nativeTarget: String = "",
    @SerialName("handover_id") val handoverId: Long? = null,
)

@Serializable
data class ContractListItemDto(
    val id: Long,
    val title: String = "",
    @SerialName("contract_type") val contractType: String = "",
    @SerialName("contract_type_label") val contractTypeLabel: String = "",
    @SerialName("internal_number") val internalNumber: String = "",
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    val parties: List<String> = emptyList(),
    @SerialName("primary_party") val primaryParty: String = "",
    @SerialName("signature_status") val signatureStatus: String = "",
    @SerialName("handover_status") val handoverStatus: String = "",
    @SerialName("deal_id") val dealId: Long? = null,
    @SerialName("deal_title") val dealTitle: String = "",
    @SerialName("property_title") val propertyTitle: String = "",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("current_version_number") val currentVersionNumber: Int = 0,
    @SerialName("wizard_step") val wizardStep: String = "",
    val cta: String = "",
    @SerialName("workspace_paths") val workspacePaths: DealContractWorkspacePathsDto = DealContractWorkspacePathsDto(),
    @SerialName("next_action") val nextAction: ContractNextActionDto = ContractNextActionDto(),
)

@Serializable
data class ContractListStatsDto(
    val all: Int = 0,
    val draft: Int = 0,
    @SerialName("needs_action") val needsAction: Int = 0,
    @SerialName("awaiting_acceptance") val awaitingAcceptance: Int = 0,
    val finalized: Int = 0,
)

@Serializable
data class ContractsListData(
    val items: List<ContractListItemDto> = emptyList(),
    val stats: ContractListStatsDto = ContractListStatsDto(),
)

@Serializable
data class AgencyContractListItemDto(
    val id: Long,
    val title: String = "",
    @SerialName("contract_type") val contractType: String = "",
    @SerialName("contract_type_label") val contractTypeLabel: String = "",
    @SerialName("internal_number") val internalNumber: String = "",
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    val parties: List<String> = emptyList(),
    @SerialName("primary_party") val primaryParty: String = "",
    @SerialName("signature_status") val signatureStatus: String = "",
    @SerialName("handover_status") val handoverStatus: String = "",
    @SerialName("deal_id") val dealId: Long? = null,
    @SerialName("deal_title") val dealTitle: String = "",
    @SerialName("property_title") val propertyTitle: String = "",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("current_version_number") val currentVersionNumber: Int = 0,
    @SerialName("wizard_step") val wizardStep: String = "",
    val cta: String = "",
    @SerialName("workspace_paths") val workspacePaths: DealContractWorkspacePathsDto = DealContractWorkspacePathsDto(),
    @SerialName("next_action") val nextAction: ContractNextActionDto = ContractNextActionDto(),
    @SerialName("advisor_member_id") val advisorMemberId: Long? = null,
    @SerialName("advisor_name") val advisorName: String = "",
)

@Serializable
data class AgencyContractsListPayload(
    val items: List<AgencyContractListItemDto> = emptyList(),
    val stats: ContractListStatsDto = ContractListStatsDto(),
    val advisors: List<TeamMemberDto> = emptyList(),
    @SerialName("can_filter_advisor") val canFilterAdvisor: Boolean = false,
)

@Serializable
data class ContractCreateRequest(
    @SerialName("contract_type") val contractType: String,
    @SerialName("deal_id") val dealId: Long? = null,
)

@Serializable
data class ContractSignatureRowDto(
    val kind: String = "",
    val role: String = "",
    @SerialName("role_label") val roleLabel: String = "",
    val name: String = "",
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    val accepted: Boolean = false,
    @SerialName("invitation_id") val invitationId: Long? = null,
    @SerialName("can_resend") val canResend: Boolean = false,
)

@Serializable
data class ContractClauseSummaryDto(
    val title: String = "",
)

@Serializable
data class ContractHandoverSummaryDto(
    val exists: Boolean = false,
    val id: Long? = null,
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    @SerialName("handover_type_label") val handoverTypeLabel: String = "",
    @SerialName("handover_date") val handoverDate: String? = null,
    val summary: String = "",
    @SerialName("next_action") val nextAction: ContractNextActionDto? = null,
)

@Serializable
data class ContractAttachmentsMetaDto(
    @SerialName("max_size_bytes") val maxSizeBytes: Long = 0,
    @SerialName("allowed_extensions") val allowedExtensions: List<String> = emptyList(),
)

@Serializable
data class ContractDetailDto(
    val id: Long = 0,
    val title: String = "",
    @SerialName("contract_type") val contractType: String = "",
    @SerialName("contract_type_label") val contractTypeLabel: String = "",
    @SerialName("internal_number") val internalNumber: String = "",
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    @SerialName("deal_id") val dealId: Long? = null,
    @SerialName("deal_title") val dealTitle: String = "",
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("next_action") val nextAction: ContractNextActionDto = ContractNextActionDto(),
    @SerialName("workspace_paths") val workspacePaths: DealContractWorkspacePathsDto = DealContractWorkspacePathsDto(),
    val summary: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    @SerialName("parties_detail") val partiesDetail: kotlinx.serialization.json.JsonElement? = null,
    val property: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    val financial: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    val clauses: List<ContractClauseSummaryDto> = emptyList(),
    @SerialName("clauses_edit_path") val clausesEditPath: String = "",
    val signatures: List<ContractSignatureRowDto> = emptyList(),
    val handover: ContractHandoverSummaryDto = ContractHandoverSummaryDto(),
    @SerialName("attachments_meta") val attachmentsMeta: ContractAttachmentsMetaDto = ContractAttachmentsMetaDto(),
    @SerialName("can_edit_clauses") val canEditClauses: Boolean = false,
    @SerialName("can_cancel") val canCancel: Boolean = false,
    @SerialName("can_copy") val canCopy: Boolean = false,
    @SerialName("can_new_version") val canNewVersion: Boolean = false,
    @SerialName("current_version_number") val currentVersionNumber: Int = 0,
    val versions: List<ContractVersionSummaryDto> = emptyList(),
)

@Serializable
data class ContractVersionSummaryDto(
    val id: Long = 0,
    @SerialName("version_number") val versionNumber: Int = 0,
    @SerialName("is_current") val isCurrent: Boolean = false,
    @SerialName("is_locked") val isLocked: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("status_label") val statusLabel: String = "",
)

@Serializable
data class ContractTimelineItemDto(
    val id: Long,
    @SerialName("event_type") val eventType: String = "",
    val label: String = "",
    val detail: String = "",
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class ContractAttachmentDto(
    val id: Long,
    val title: String = "",
    @SerialName("attachment_type") val attachmentType: String = "",
    @SerialName("mime_type") val mimeType: String = "",
    @SerialName("file_size") val fileSize: Long = 0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("can_delete") val canDelete: Boolean = false,
)

@Serializable
data class ContractAttachmentsData(
    val items: List<ContractAttachmentDto> = emptyList(),
)

@Serializable
data class ContractTimelineData(
    val items: List<ContractTimelineItemDto> = emptyList(),
)

@Serializable
data class ContractWizardStepDto(
    val key: String = "",
    val label: String = "",
)

@Serializable
data class ContractWizardGetDto(
    @SerialName("contract_id") val contractId: Long = 0,
    @SerialName("contract_type") val contractType: String = "",
    @SerialName("contract_type_label") val contractTypeLabel: String = "",
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    @SerialName("internal_number") val internalNumber: String = "",
    @SerialName("wizard_step") val wizardStep: String = "",
    @SerialName("current_step") val currentStep: String = "",
    @SerialName("step_index") val stepIndex: Int = 0,
    @SerialName("step_total") val stepTotal: Int = 0,
    @SerialName("display_steps") val displaySteps: List<ContractWizardStepDto> = emptyList(),
    @SerialName("wizard_data") val wizardData: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    @SerialName("can_edit") val canEdit: Boolean = false,
    @SerialName("picker_enabled") val pickerEnabled: Boolean = true,
    @SerialName("validation_errors") val validationErrors: List<String> = emptyList(),
    @SerialName("validation_count") val validationCount: Int = 0,
    val choices: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    @SerialName("clause_ui") val clauseUi: kotlinx.serialization.json.JsonObject? = null,
    @SerialName("workspace_paths") val workspacePaths: DealContractWorkspacePathsDto = DealContractWorkspacePathsDto(),
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("review_context") val reviewContext: kotlinx.serialization.json.JsonObject? = null,
    @SerialName("pdf_available") val pdfAvailable: Boolean = false,
)

@Serializable
data class ContractWizardPatchRequest(
    val step: String,
    val data: kotlinx.serialization.json.JsonElement,
    @SerialName("if_match_updated_at") val ifMatchUpdatedAt: String? = null,
)

@Serializable
data class ContractWizardCustomerDetailData(
    val party: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
)

@Serializable
data class ContractWizardPropertyDetailData(
    val property: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
)

@Serializable
data class ContractActionRequest(
    val action: String,
    val reason: String = "",
    @SerialName("invitation_id") val invitationId: Long? = null,
)

@Serializable
data class HandoverWizardPatchRequest(
    val step: String,
    val data: kotlinx.serialization.json.JsonElement,
    val publish: Boolean = false,
)

@Serializable
data class HandoverCreateData(
    @SerialName("handover_id") val handoverId: Long = 0,
    @SerialName("contract_id") val contractId: Long = 0,
)

@Serializable
data class ContractActionResultDto(
    @SerialName("contract_id") val contractId: Long = 0,
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    @SerialName("can_edit") val canEdit: Boolean = false,
    @SerialName("validation_errors") val validationErrors: List<String> = emptyList(),
)

@Serializable
data class ContractWizardPatchDto(
    @SerialName("contract_id") val contractId: Long = 0,
    @SerialName("wizard_step") val wizardStep: String = "",
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("wizard_data") val wizardData: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    @SerialName("validation_errors") val validationErrors: List<String> = emptyList(),
    @SerialName("validation_count") val validationCount: Int = 0,
)

@Serializable
data class ContractWizardPickerItemDto(
    val id: Long = 0,
    val name: String = "",
    val title: String = "",
    val phone: String? = null,
    @SerialName("phone_masked") val phoneMasked: String? = null,
    val meta: String = "",
    val subtitle: String = "",
    val location: String = "",
    @SerialName("price_hint") val priceHint: String = "",
) {
    fun displayTitle(): String = name.ifBlank { title }
    fun displaySubtitle(): String = subtitle.ifBlank {
        listOfNotNull(
            meta.takeIf { it.isNotBlank() },
            location.takeIf { it.isNotBlank() },
            priceHint.takeIf { it.isNotBlank() },
            phoneMasked ?: phone,
        ).joinToString(" · ")
    }
}

@Serializable
data class ContractWizardPickerPageDto(
    val results: List<ContractWizardPickerItemDto> = emptyList(),
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("next_offset") val nextOffset: Int = 0,
)

@Serializable
data class GlobalSearchDestinationDto(
    val kind: String = "",
    @SerialName("contact_id") val contactId: Long? = null,
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("deal_id") val dealId: Long? = null,
    val token: String? = null,
    @SerialName("dataset_id") val datasetId: String? = null,
    val id: String? = null,
)

@Serializable
data class GlobalSearchItemDto(
    val type: String = "",
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val meta: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    val destination: GlobalSearchDestinationDto = GlobalSearchDestinationDto(),
)

@Serializable
data class GlobalSearchGroupDto(
    val key: String = "",
    val label: String = "",
    val items: List<GlobalSearchItemDto> = emptyList(),
)

@Serializable
data class GlobalSearchData(
    val query: String = "",
    val groups: List<GlobalSearchGroupDto> = emptyList(),
    @SerialName("min_query_length") val minQueryLength: Int = 2,
)

@Serializable
data class CrmPropertyMapData(
    val markers: List<DatasetMapMarkerDto> = emptyList(),
    @SerialName("geo_count") val geoCount: Int = 0,
    @SerialName("markers_shown") val markersShown: Int = 0,
    @SerialName("markers_truncated") val markersTruncated: Boolean = false,
    val config: DatasetMapConfigDto? = null,
)

@Serializable
data class PropertyTeamShareRowDto(
    val id: Long,
    @SerialName("user_id") val userId: Long? = null,
    val name: String = "",
    @SerialName("share_mode") val shareMode: String = "",
    @SerialName("share_mode_label") val shareModeLabel: String = "",
    val note: String = "",
)

@Serializable
data class PropertyTeamShareModeDto(
    val value: String = "",
    val label: String = "",
)

@Serializable
data class PropertyTeamSharesData(
    @SerialName("property_id") val propertyId: Long = 0,
    @SerialName("is_owner") val isOwner: Boolean = false,
    @SerialName("can_share") val canShare: Boolean = false,
    val shares: List<PropertyTeamShareRowDto> = emptyList(),
    @SerialName("share_modes") val shareModes: List<PropertyTeamShareModeDto> = emptyList(),
    val members: List<TeamMemberDto> = emptyList(),
)

@Serializable
data class PropertyTeamShareGrantRequest(
    @SerialName("member_id") val memberId: Long,
    @SerialName("share_mode") val shareMode: String = "confidential",
)

@Serializable
data class ListingBenchmarkData(
    val status: String = "",
    val message: String = "",
    @SerialName("listing_token") val listingToken: String = "",
    val summary: ListingMarketBenchmarkDto? = null,
    val benchmark: kotlinx.serialization.json.JsonObject = kotlinx.serialization.json.JsonObject(emptyMap()),
    @SerialName("sample_count") val sampleCount: Int = 0,
)

@Serializable
data class FilingListingsMapData(
    val markers: List<DatasetMapMarkerDto> = emptyList(),
    @SerialName("geo_count") val geoCount: Int = 0,
    @SerialName("markers_shown") val markersShown: Int = 0,
    @SerialName("markers_truncated") val markersTruncated: Boolean = false,
    val config: DatasetMapConfigDto? = null,
)

@Serializable
data class AgencySpaceCapabilitiesDto(
    @SerialName("agency_space_enabled") val agencySpaceEnabled: Boolean = false,
    @SerialName("can_access_agency_space") val canAccessAgencySpace: Boolean = false,
    @SerialName("can_publish_agency_space") val canPublishAgencySpace: Boolean = false,
    @SerialName("can_view_space_analytics") val canViewSpaceAnalytics: Boolean = false,
    @SerialName("can_moderate_agency_space") val canModerateAgencySpace: Boolean = false,
)

@Serializable
data class AgencySpaceHeaderKpisDto(
    @SerialName("active_properties") val activeProperties: Int = 0,
    @SerialName("active_contacts") val activeContacts: Int = 0,
    @SerialName("active_publishers") val activePublishers: Int = 0,
    @SerialName("total_copies") val totalCopies: Int = 0,
)

@Serializable
data class AgencySpaceAnalyticsDto(
    @SerialName("active_properties") val activeProperties: Int = 0,
    @SerialName("active_contacts") val activeContacts: Int = 0,
    @SerialName("active_publishers") val activePublishers: Int = 0,
    @SerialName("total_copies") val totalCopies: Int = 0,
    @SerialName("copies_last_7_days") val copiesLast7Days: Int = 0,
    @SerialName("publications_last_7_days") val publicationsLast7Days: Int = 0,
)

@Serializable
data class AgencySpaceAnalyticsPayload(
    val analytics: AgencySpaceAnalyticsDto = AgencySpaceAnalyticsDto(),
)

@Serializable
data class AgencySpacePublisherDto(
    val id: Long = 0,
    val name: String = "",
    val role: String = "",
    @SerialName("role_label") val roleLabel: String = "",
)

@Serializable
data class AgencySpaceLabelValueDto(
    val label: String = "",
    val value: String = "",
)

@Serializable
data class AgencySpaceAmenityFlagDto(
    val label: String = "",
    val icon: String = "",
)

@Serializable
data class AgencySpacePropertyPreviewDto(
    val id: Long = 0,
    val title: String = "",
    @SerialName("thumbnail_url") val thumbnailUrl: String = "",
    val images: List<String> = emptyList(),
    @SerialName("price_label") val priceLabel: String = "",
    @SerialName("area_label") val areaLabel: String = "",
    val region: String = "",
    @SerialName("property_type") val propertyType: String = "",
    @SerialName("deal_mode") val dealMode: String = "",
    @SerialName("transaction_status") val transactionStatus: String = "",
    val rooms: String = "",
    val floor: Int? = null,
    @SerialName("total_floors") val totalFloors: Int? = null,
    @SerialName("build_year") val buildYear: Int? = null,
    val city: String = "",
    val district: String = "",
    val neighborhood: String = "",
    @SerialName("price_per_meter_label") val pricePerMeterLabel: String = "",
    @SerialName("land_area_label") val landAreaLabel: String = "",
    val address: String = "",
    val street: String = "",
    @SerialName("postal_code") val postalCode: String = "",
    @SerialName("frontage_width") val frontageWidth: JsonElement? = null,
    @SerialName("business_type") val businessType: String = "",
    @SerialName("source_platform") val sourcePlatform: String = "",
    @SerialName("publish_status") val publishStatus: String = "",
    val link: String = "",
    val phone: String = "",
    @SerialName("tenant_phone") val tenantPhone: String = "",
    @SerialName("owner_name") val ownerName: String = "",
    val notes: String = "",
    val amenities: String = "",
    @SerialName("price_rows") val priceRows: List<AgencySpaceLabelValueDto> = emptyList(),
    @SerialName("amenity_flags") val amenityFlags: List<AgencySpaceAmenityFlagDto> = emptyList(),
    @SerialName("feature_data_rows") val featureDataRows: List<AgencySpaceLabelValueDto> = emptyList(),
    @SerialName("has_map") val hasMap: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

@Serializable
data class AgencySpaceCustomerPreviewDto(
    val id: Long = 0,
    val name: String = "",
    @SerialName("customer_type") val customerType: String = "",
    @SerialName("need_summary") val needSummary: String = "",
    @SerialName("budget_label") val budgetLabel: String = "",
    @SerialName("rent_deposit_label") val rentDepositLabel: String = "",
    @SerialName("finance_label") val financeLabel: String = "",
    val region: String = "",
    val status: String = "",
    val priority: String = "",
    val source: String = "",
    @SerialName("contact_share_level_label") val contactShareLevelLabel: String = "",
    @SerialName("property_type") val propertyType: String = "",
    @SerialName("area_label") val areaLabel: String = "",
    @SerialName("rooms_label") val roomsLabel: String = "",
    @SerialName("areas_display") val areasDisplay: String = "",
    @SerialName("amenity_tags") val amenityTags: List<String> = emptyList(),
    @SerialName("budget_rows") val budgetRows: List<AgencySpaceLabelValueDto> = emptyList(),
    @SerialName("avatar_url") val avatarUrl: String = "",
    @SerialName("avatar_key") val avatarKey: String = "",
    val phone: String = "",
    @SerialName("phone_alt") val phoneAlt: String = "",
    val email: String = "",
    val notes: String = "",
    @SerialName("has_phone") val hasPhone: Boolean = false,
)

@Serializable
data class AgencySpaceItemDto(
    val id: Long,
    val availability: AgencyPropertyAvailabilityDto? = null,
    @SerialName("can_request_collaboration") val canRequestCollaboration: Boolean = false,
    @SerialName("source_kind") val sourceKind: String = "",
    val visibility: String = "",
    @SerialName("visibility_label") val visibilityLabel: String = "",
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    val note: String = "",
    @SerialName("published_at") val publishedAt: String = "",
    @SerialName("published_at_display") val publishedAtDisplay: String = "",
    @SerialName("updated_at_display") val updatedAtDisplay: String = "",
    @SerialName("archived_at_display") val archivedAtDisplay: String = "",
    @SerialName("archived_reason_label") val archivedReasonLabel: String = "",
    val publisher: AgencySpacePublisherDto = AgencySpacePublisherDto(),
    @SerialName("is_publisher") val isPublisher: Boolean = false,
    @SerialName("can_edit") val canEdit: Boolean = false,
    @SerialName("can_unpublish") val canUnpublish: Boolean = false,
    @SerialName("can_copy") val canCopy: Boolean = false,
    @SerialName("can_moderate") val canModerate: Boolean = false,
    @SerialName("can_restore") val canRestore: Boolean = false,
    @SerialName("already_copied") val alreadyCopied: Boolean = false,
    @SerialName("copy_target_id") val copyTargetId: Long? = null,
    @SerialName("copy_created_at_display") val copyCreatedAtDisplay: String = "",
    @SerialName("copy_count") val copyCount: Int? = null,
    @SerialName("owns_source_in_crm") val ownsSourceInCrm: Boolean = false,
    @SerialName("audience_member_ids") val audienceMemberIds: List<Long> = emptyList(),
    @SerialName("audience_count") val audienceCount: Int? = null,
    @SerialName("contact_share_level") val contactShareLevel: String = "",
    @SerialName("contact_share_level_label") val contactShareLevelLabel: String = "",
    @SerialName("edit_team_members") val editTeamMembers: List<AgencySpaceTeamMemberDto> = emptyList(),
    val property: AgencySpacePropertyPreviewDto? = null,
    val customer: AgencySpaceCustomerPreviewDto? = null,
)

@Serializable
data class AgencySpaceListPayload(
    val items: List<AgencySpaceItemDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    @SerialName("num_pages") val numPages: Int = 1,
)

@Serializable
data class AgencySpaceItemDetailPayload(
    val item: AgencySpaceItemDto,
)

@Serializable
data class AgencySpaceCopyResultDto(
    val kind: String = "",
    @SerialName("target_id") val targetId: Long = 0,
    @SerialName("target_url") val targetUrl: String = "",
    @SerialName("already_copied") val alreadyCopied: Boolean = false,
)

@Serializable
data class AgencySpaceItemMetaDto(
    val id: Long = 0,
    @SerialName("source_kind") val sourceKind: String = "",
    val visibility: String = "",
    @SerialName("visibility_label") val visibilityLabel: String = "",
    val status: String = "",
)

@Serializable
data class AgencySpaceTeamMemberDto(
    val id: Long = 0,
    @SerialName("user_id") val userId: Long = 0,
    val name: String = "",
    val role: String = "",
)

@Serializable
data class AgencyDuplicateCandidateDto(
    @SerialName("item_id") val itemId: Long,
    val title: String = "",
    val publisher: String = "",
    val score: Int = 0,
    val reasons: List<String> = emptyList(),
    val exact: Boolean = false,
)

@Serializable
data class AgencySpaceSourceContextDto(
    @SerialName("agency_space_enabled") val agencySpaceEnabled: Boolean = false,
    @SerialName("can_access_agency_space") val canAccessAgencySpace: Boolean = false,
    @SerialName("can_publish_agency_space") val canPublishAgencySpace: Boolean = false,
    @SerialName("can_view_space_analytics") val canViewSpaceAnalytics: Boolean = false,
    @SerialName("can_moderate_agency_space") val canModerateAgencySpace: Boolean = false,
    @SerialName("source_kind") val sourceKind: String = "",
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("customer_id") val customerId: Long? = null,
    @SerialName("can_publish") val canPublish: Boolean = false,
    @SerialName("active_item_id") val activeItemId: Long? = null,
    @SerialName("active_item") val activeItem: AgencySpaceItemMetaDto? = null,
    @SerialName("duplicate_candidates") val duplicateCandidates: List<AgencyDuplicateCandidateDto> = emptyList(),
    @SerialName("team_members") val teamMembers: List<AgencySpaceTeamMemberDto> = emptyList(),
)

@Serializable
data class AgencySpaceProvenanceDto(
    val label: String = "",
    @SerialName("publisher_name") val publisherName: String = "",
    @SerialName("copied_at") val copiedAt: String = "",
    @SerialName("space_item_id") val spaceItemId: Long? = null,
)

@Serializable
data class AgencySpacePublishRequest(
    @SerialName("property_id") val propertyId: Long? = null,
    @SerialName("customer_id") val customerId: Long? = null,
    val visibility: String = "agency_public",
    @SerialName("contact_share_level") val contactShareLevel: String = "summary",
    @SerialName("member_ids") val memberIds: List<Long> = emptyList(),
    val note: String = "",
)

@Serializable
data class AgencySpaceUpdateRequest(
    val visibility: String? = null,
    @SerialName("contact_share_level") val contactShareLevel: String? = null,
    @SerialName("member_ids") val memberIds: List<Long>? = null,
    val note: String? = null,
)

@Serializable
data class AgencySpaceModerateRequest(
    val action: String,
    val reason: String = "",
)

@Serializable
data class AiCapabilitiesMessages(
    @SerialName("no_license") val noLicense: String = "",
    @SerialName("quota_exhausted") val quotaExhausted: String = "",
    @SerialName("ai_disabled") val aiDisabled: String = "",
)

@Serializable
data class AiFeatureQuota(
    val remaining: Int = 0,
    @SerialName("feature_remaining") val featureRemaining: Int? = null,
    @SerialName("daily_remaining") val dailyRemaining: Int? = null,
    val limit: Int = 0,
    @SerialName("feature_limit") val featureLimit: Int? = null,
    @SerialName("daily_limit") val dailyLimit: Int? = null,
    val enabled: Boolean = true,
    @SerialName("feature") val feature: String? = null,
    @SerialName("is_unlimited") val isUnlimited: Boolean = false,
) {
    fun effectiveRemaining(): Int = featureRemaining ?: dailyRemaining ?: remaining

    fun effectiveLimit(): Int = featureLimit ?: dailyLimit ?: limit

    /** Null = unknown (must not treat as exhausted). */
    fun resolvedRemaining(): Int? {
        if (isUnlimited) return null
        featureRemaining?.let { return it }
        dailyRemaining?.let { return it }
        if (remaining > 0) return remaining
        val lim = effectiveLimit()
        if (lim > 0 && (featureRemaining != null || dailyRemaining != null)) {
            return featureRemaining ?: dailyRemaining ?: remaining
        }
        return null
    }
}

@Serializable
data class AiToneOptionDto(
    val id: String = "",
    val label: String = "",
)

@Serializable
data class SmartCommandExampleDto(
    val label: String = "",
    val text: String = "",
) {
    fun commandText(): String = text.trim().ifBlank { label.trim() }

    fun chipLabel(): String = label.trim().ifBlank { text.trim().take(48) }
}

@Serializable
data class SmartCommandProfileDto(
    val context: String = "",
    @SerialName("allowed_intent") val allowedIntent: String = "",
    val title: String = "",
    val subtitle: String = "",
    val placeholder: String = "",
    @SerialName("wrong_intent_message") val wrongIntentMessage: String = "",
    @SerialName("enable_contact_resolve") val enableContactResolve: Boolean = false,
    @Serializable(with = SmartCommandExamplesSerializer::class)
    val examples: List<SmartCommandExampleDto> = emptyList(),
)

@Serializable
data class SmartCommandProfilesDto(
    val today: SmartCommandProfileDto = SmartCommandProfileDto(),
    val contacts: SmartCommandProfileDto = SmartCommandProfileDto(),
    val properties: SmartCommandProfileDto = SmartCommandProfileDto(),
)

@Serializable
data class AiCapabilitiesData(
    @SerialName("ai_enabled") val aiEnabled: Boolean = false,
    @SerialName("has_license") val hasLicense: Boolean = false,
    @SerialName("is_unlimited") val isUnlimited: Boolean = false,
    @SerialName("can_use_smart_command") val canUseSmartCommand: Boolean = false,
    @SerialName("can_use_crm_message") val canUseCrmMessage: Boolean = false,
    @SerialName("can_use_listing_summary") val canUseListingSummary: Boolean = false,
    val messages: AiCapabilitiesMessages = AiCapabilitiesMessages(),
    val quota: AiFeatureQuota? = null,
    @SerialName("nl_command") val nlCommand: AiFeatureQuota? = null,
    @SerialName("crm_message") val crmMessage: AiFeatureQuota? = null,
    @SerialName("crm_message_tones") val crmMessageTones: List<AiToneOptionDto> = emptyList(),
    @SerialName("smart_command_profiles") val smartCommandProfiles: SmartCommandProfilesDto = SmartCommandProfilesDto(),
)

@Serializable
data class NlCommandParseRequest(
    val text: String,
    val locale: String = "fa-IR",
    val timezone: String = "Asia/Tehran",
    @SerialName("command_id") val commandId: String? = null,
    @SerialName("resume_correction") val resumeCorrection: Boolean = false,
)

@Serializable
data class NlCommandConfirmRequest(
    @SerialName("command_id") val commandId: String,
)

@Serializable
data class NlCommandResolveContactRequest(
    @SerialName("command_id") val commandId: String,
    @SerialName("contact_id") val contactId: Long,
)

@Serializable
data class NlContactCandidateDto(
    val id: Long,
    val name: String = "",
    val phone: String = "",
)

@Serializable
data class NlCommandParseResult(
    @SerialName("command_id") val commandId: String? = null,
    val intent: String = "unknown",
    val preview: kotlinx.serialization.json.JsonObject? = null,
    @SerialName("missing_fields") val missingFields: List<String> = emptyList(),
    @SerialName("ambiguous_fields") val ambiguousFields: List<String> = emptyList(),
    @SerialName("can_confirm") val canConfirm: Boolean = false,
    val message: String? = null,
    val hint: String? = null,
    @SerialName("contact_candidates") val contactCandidates: List<NlContactCandidateDto> = emptyList(),
    @SerialName("contact_not_found") val contactNotFound: Boolean = false,
)

@Serializable
data class NlCommandConfirmResult(
    @SerialName("entity_type") val entityType: String? = null,
    @SerialName("entity_id") val entityId: Long? = null,
    val message: String? = null,
    val duplicate: Boolean = false,
)

@Serializable
data class NlCommandResolveResult(
    @SerialName("command_id") val commandId: String? = null,
    val preview: kotlinx.serialization.json.JsonObject? = null,
    @SerialName("missing_fields") val missingFields: List<String> = emptyList(),
    @SerialName("ambiguous_fields") val ambiguousFields: List<String> = emptyList(),
    @SerialName("can_confirm") val canConfirm: Boolean = false,
)

@Serializable
data class DivarSessionStatusDto(
    @SerialName("has_session") val hasSession: Boolean = false,
    @SerialName("show_connected_badge") val showConnectedBadge: Boolean = false,
    @SerialName("button_state") val buttonState: String = "connect",
    @SerialName("divar_phone_masked") val divarPhoneMasked: String? = null,
    @SerialName("hip_status") val hipStatus: String? = null,
    @SerialName("captcha_post_url") val captchaPostUrl: String? = null,
    @SerialName("connection_limited") val connectionLimited: Boolean = false,
    @SerialName("last_health_check_at") val lastHealthCheckAt: String? = null,
    @SerialName("reconnect_phone") val reconnectPhone: String? = null,
    @SerialName("status_source") val statusSource: String? = null,
    @SerialName("personal_only") val personalOnly: Boolean? = null,
    @SerialName("auth_evidence") val authEvidence: String? = null,
    @SerialName("provider_restriction_recorded") val providerRestrictionRecorded: Boolean? = null,
    @SerialName("contact_access_verified_now") val contactAccessVerifiedNow: Boolean = false,
)

@Serializable
data class DivarContactStatusDto(
    val enabled: Boolean = false,
    @SerialName("default_phone") val defaultPhone: String = "",
    val status: DivarSessionStatusDto = DivarSessionStatusDto(),
    @SerialName("captcha_fallback_url") val captchaFallbackUrl: String = "",
    @SerialName("listing_outcome") val listingOutcome: String = "",
)

@Serializable
data class DivarSessionProbeDto(val outcome: String = "", @SerialName("checked_at") val checkedAt: String? = null)

@Serializable
data class DivarSessionReviewDto(
    val ok: Boolean = true,
    val probe: DivarSessionProbeDto = DivarSessionProbeDto(),
    val status: DivarSessionStatusDto = DivarSessionStatusDto(),
)

@Serializable
data class DivarOtpSendRequest(
    val phone: String,
)

@Serializable
data class DivarOtpSendResult(
    val ok: Boolean = true,
    val phone: String = "",
    @SerialName("otp_ttl_seconds") val otpTtlSeconds: Int = 120,
)

@Serializable
data class DivarOtpVerifyRequest(
    val phone: String,
    val otp: String,
)

@Serializable
data class DivarOtpVerifyResult(
    val ok: Boolean = true,
    val phone: String = "",
    val status: DivarSessionStatusDto = DivarSessionStatusDto(),
)

@Serializable
data class DivarDisconnectResult(
    val ok: Boolean = true,
    val disconnected: Int = 0,
    val status: DivarSessionStatusDto = DivarSessionStatusDto(),
)

@Serializable
data class DivarFetchPhoneResult(
    val ok: Boolean = false,
    val phone: String? = null,
    @SerialName("owner_name_hint") val ownerNameHint: String? = null,
    val code: String? = null,
    @SerialName("post_url") val postUrl: String? = null,
    val status: DivarSessionStatusDto? = null,
    val error: String? = null,
    @SerialName("listing_outcome") val listingOutcome: String? = null,
)


@Serializable
data class AgencyCabinetDto(
    val id: Long,
    val name: String = "",
    val description: String = "",
    val color: String = "#6366f1",
    val icon: String = "fa-folder",
    @SerialName("is_pinned") val isPinned: Boolean = false,
    @SerialName("visible_count") val visibleCount: Int = 0,
)

@Serializable
data class AgencyCabinetsPayload(
    val folders: List<AgencyCabinetDto> = emptyList(),
    @SerialName("can_manage") val canManage: Boolean = false,
)

@Serializable
data class AgencyCabinetNameRequest(val name: String, val description: String = "", val color: String = "#6366f1", val icon: String = "fa-folder", @SerialName("is_pinned") val isPinned: Boolean = false)

@Serializable
data class AgencyCabinetItemsRequest(
    val action: String,
    @SerialName("item_ids") val itemIds: List<Long>,
)

@Serializable
data class AgencyLocationOptionsPayload(val options: List<String> = emptyList(), val level: String = "")

@Serializable
data class AgencyTeamMatchDto(
    @SerialName("property_item_id") val propertyItemId: Long,
    @SerialName("contact_item_id") val contactItemId: Long,
    @SerialName("property_title") val propertyTitle: String = "",
    @SerialName("contact_title") val contactTitle: String = "",
    @SerialName("property_publisher") val propertyPublisher: String = "",
    @SerialName("contact_publisher") val contactPublisher: String = "",
    val score: Int = 0,
    val reasons: List<String> = emptyList(),
    @SerialName("match_tier") val matchTier: String = "",
)

@Serializable
data class AgencyTeamMatchesPayload(
    val matches: List<AgencyTeamMatchDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    @SerialName("num_pages") val numPages: Int = 1,
    val truncated: Boolean = false,
    val scope: String = "mine",
    @SerialName("min_score") val minScore: Int = 0,
)

@Serializable
data class AgencyUrgentChoice(
    val id: Long,
    val title: String = "",
    val region: String = "",
    val budget: String = "",
    val area: String = "",
    val rooms: String = "",
    @SerialName("property_type") val propertyType: String = "",
    val amenities: List<String> = emptyList(),
    val score: Int = 0,
)

@Serializable
data class AgencyUrgentOffer(
    val id: Long,
    @SerialName("property_item_id") val propertyItemId: Long,
    val title: String = "",
    val publisher: String = "",
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    val score: Int = 0,
)

@Serializable
data class AgencyUrgentNeed(
    val id: Long,
    val title: String = "",
    val region: String = "",
    val budget: String = "",
    val area: String = "",
    val rooms: String = "",
    @SerialName("property_type") val propertyType: String = "",
    val amenities: List<String> = emptyList(),
    val publisher: String = "",
    val urgency: Int = 2,
    @SerialName("urgency_label") val urgencyLabel: String = "",
    @SerialName("expires_display") val expiresDisplay: String = "",
    val status: String = "",
    val mine: Boolean = false,
    @SerialName("can_offer") val canOffer: Boolean = false,
    @SerialName("can_close") val canClose: Boolean = false,
    val offers: List<AgencyUrgentOffer> = emptyList(),
)

@Serializable
data class AgencyUrgentBoard(
    val needs: List<AgencyUrgentNeed> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    @SerialName("num_pages") val numPages: Int = 1,
    val scope: String = "active",
    @SerialName("can_create") val canCreate: Boolean = false,
    val customers: List<AgencyUrgentChoice> = emptyList(),
    val candidates: List<AgencyUrgentChoice> = emptyList(),
)

@Serializable
data class AgencyUrgentMutation(
    val action: String,
    @SerialName("item_id") val itemId: Long? = null,
    @SerialName("need_id") val needId: Long? = null,
    @SerialName("property_item_id") val propertyItemId: Long? = null,
    @SerialName("offer_id") val offerId: Long? = null,
    val urgency: Int? = null,
    val days: Int? = null,
)

@Serializable
data class AgencyUrgentMutationResult(val id: Long)

@Serializable
data class AgencyCollaborationRow(
    val id: Long,
    @SerialName("item_id") val itemId: Long,
    val title: String = "",
    val requester: String = "",
    val publisher: String = "",
    val message: String = "",
    val status: String = "",
    @SerialName("status_label") val statusLabel: String = "",
    val date: String = "",
    val actions: List<String> = emptyList(),
    val sent: Boolean = false,
)

@Serializable
data class AgencyCollaborationBoard(
    val rows: List<AgencyCollaborationRow> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    @SerialName("num_pages") val numPages: Int = 1,
    val scope: String = "received",
)

@Serializable
data class AgencyCollaborationMutation(
    val action: String,
    val id: Long? = null,
    @SerialName("item_id") val itemId: Long? = null,
    val message: String = "",
)

@Serializable
data class AgencyCollaborationResult(val id: Long)

@Serializable
data class AgencyPropertyActivityDto(
    val id: Long,
    val kind: String = "",
    @SerialName("kind_label") val kindLabel: String = "",
    val description: String = "",
    val actor: String = "",
    val date: String = "",
)

@Serializable
data class AgencyPropertyActivityPayload(
    val events: List<AgencyPropertyActivityDto> = emptyList(),
    val kind: String = "",
    val total: Int = 0,
    val page: Int = 1,
    @SerialName("num_pages") val numPages: Int = 1,
    @SerialName("can_record") val canRecord: Boolean = false,
)

@Serializable
data class AgencyPropertyActivityRequest(
    val kind: String,
    val description: String,
)

@Serializable
data class AgencyPropertyActivityResult(val id: Long)

@Serializable
data class AgencyPropertyAvailabilityDto(
    val status: String = "unknown",
    val label: String = "",
    @SerialName("confirmed_at") val confirmedAt: String = "",
    @SerialName("confirmed_by") val confirmedBy: String = "",
    @SerialName("review_at") val reviewAt: String = "",
    @SerialName("needs_review") val needsReview: Boolean = true,
    @SerialName("can_confirm") val canConfirm: Boolean = false,
    val note: String = "",
)

@Serializable
data class AgencyPropertyAvailabilityRequest(
    val status: String,
    @SerialName("review_days") val reviewDays: Int = 7,
    val note: String = "",
)

@Serializable
data class AgencyPropertyAvailabilityResult(val availability: AgencyPropertyAvailabilityDto)
