package ir.divarfiling.mobile.core.network

import retrofit2.http.PUT
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap
import okhttp3.MultipartBody
import okhttp3.RequestBody

interface MobileApi {
    @GET("sharing/profile")
    suspend fun shareContactProfile(): ApiEnvelope
    @PATCH("sharing/profile")
    suspend fun saveShareContactProfile(@Body body: kotlinx.serialization.json.JsonObject): ApiEnvelope
    @Multipart
    @POST("sharing/profile/images/{kind}")
    suspend fun uploadShareProfileImage(@Path("kind") kind: String, @Part image: MultipartBody.Part): ApiEnvelope
    @DELETE("sharing/profile/images/{kind}")
    suspend fun clearShareProfileImage(@Path("kind") kind: String): ApiEnvelope

    @POST("crm/properties/from-divar/preview")
    suspend fun previewDivarProperty(@Body body: ir.divarfiling.mobile.feature.crm.divarimport.DivarPreviewRequest): retrofit2.Response<ApiEnvelope>

    @POST("crm/properties/from-divar/save")
    suspend fun saveDivarProperty(@Body body: ir.divarfiling.mobile.feature.crm.divarimport.DivarSaveRequest): retrofit2.Response<ApiEnvelope>

    @GET("crm/contacts/duplicates")
    suspend fun getContactDuplicates(@Query("q") query: String? = null): ApiEnvelope

    @POST("crm/contacts/merge")
    suspend fun mergeContacts(@Body body: ContactMergeRequest): ApiEnvelope

    @retrofit2.http.Headers("Cache-Control: no-cache, no-store")
    @GET("crm/import/{kind}/template")
    suspend fun getCrmImportTemplate(@Path("kind") kind: String, @Query("schema_version") schemaVersion: Int? = null): ApiEnvelope

    @Multipart
    @POST("crm/import/{kind}")
    suspend fun importCrmFile(@Path("kind") kind: String, @Part file: MultipartBody.Part,
        @Part("confirm") confirm: RequestBody,
        @Part("source") source: RequestBody? = null,
        @Part("inspect") inspect: RequestBody? = null,
        @Part("selected_sheets") selectedSheets: RequestBody? = null): ApiEnvelope

    @GET("crm/automation")
    suspend fun getAutomationRules(): ApiEnvelope
    @POST("crm/automation")
    suspend fun createAutomationRule(@Body body: ir.divarfiling.mobile.feature.crm.automation.AutomationRuleRequest): ApiEnvelope
    @PATCH("crm/automation/{id}")
    suspend fun updateAutomationRule(@Path("id") id: Long, @Body body: ir.divarfiling.mobile.feature.crm.automation.AutomationRuleRequest): ApiEnvelope
    @PATCH("crm/automation/{id}")
    suspend fun toggleAutomationRule(@Path("id") id: Long, @Body body: Map<String, Boolean>): ApiEnvelope
    @DELETE("crm/automation/{id}")
    suspend fun deleteAutomationRule(@Path("id") id: Long): ApiEnvelope
    @GET("crm/automation/{id}/preview")
    suspend fun previewAutomationRule(@Path("id") id: Long): ApiEnvelope
    @POST("crm/automation/{id}/run")
    suspend fun runAutomationRule(@Path("id") id: Long, @Body body: ir.divarfiling.mobile.feature.crm.automation.AutomationRunRequest): ApiEnvelope

    @GET("marketplace/publisher/inbox")
    suspend fun marketplaceLeadInbox(@Query("page") page: Int, @Query("status") status: String, @Query("source") source: String, @Query("q") query: String, @Query("property_id") propertyId: Long?): ApiEnvelope
    @GET("marketplace/publisher/inbox/{kind}/{id}")
    suspend fun marketplaceLeadDetail(@Path("kind") kind: String, @Path("id") id: Long): ApiEnvelope
    @POST("marketplace/publisher/inbox/{kind}/{id}")
    suspend fun marketplaceLeadAction(@Path("kind") kind: String, @Path("id") id: Long, @Body body: MarketplaceLeadAction): ApiEnvelope
    @GET("marketplace/publisher/advisors")
    suspend fun marketplaceAdvisorChoices(): ApiEnvelope
    @GET("marketplace/publisher/matches/{id}")
    suspend fun marketplaceBuyerMatches(@Path("id") id: Long, @Query("page") page: Int): ApiEnvelope

    @GET("marketplace/storefront/manage/{kind}")
    suspend fun storefrontProfile(@Path("kind") kind: String): ApiEnvelope
    @PATCH("marketplace/storefront/manage/{kind}")
    suspend fun storefrontSave(@Path("kind") kind: String, @Body body: StorefrontPatch): ApiEnvelope
    @Multipart
    @POST("marketplace/storefront/manage/{kind}/cover")
    suspend fun storefrontCover(@Path("kind") kind: String, @Part image: MultipartBody.Part): ApiEnvelope
    @DELETE("marketplace/storefront/manage/{kind}/cover")
    suspend fun storefrontDeleteCover(@Path("kind") kind: String): ApiEnvelope
    @Multipart
    @POST("marketplace/storefront/manage/{kind}/identity")
    suspend fun storefrontIdentity(@Path("kind") kind: String, @Part image: MultipartBody.Part): ApiEnvelope
    @DELETE("marketplace/storefront/manage/{kind}/identity")
    suspend fun storefrontDeleteIdentity(@Path("kind") kind: String): ApiEnvelope
    @GET("marketplace/storefront/manage/{kind}/inbox")
    suspend fun storefrontInbox(@Path("kind") kind: String, @Query("page") page: Int, @Query("status") status: String, @Query("q") query: String): ApiEnvelope
    @PATCH("marketplace/storefront/manage/{kind}/inbox/{id}")
    suspend fun storefrontLead(@Path("kind") kind: String, @Path("id") id: Long, @Body body: StorefrontLeadPatch): ApiEnvelope

    @GET("marketplace/publisher/properties/{id}")
    suspend fun marketplaceProperty(@Path("id") id: Long): ApiEnvelope
    @GET("marketplace/publisher/dashboard")
    suspend fun marketplaceDashboard(): ApiEnvelope
    @GET("marketplace/publisher/listings")
    suspend fun marketplaceListings(@Query("page") page: Int, @Query("status") status: String, @Query("q") query: String): ApiEnvelope
    @POST("marketplace/publish/{id}")
    suspend fun marketplacePublish(@Path("id") id: Long, @Body body: MarketplaceRequest): ApiEnvelope
    @POST("marketplace/publish/{id}/manage")
    suspend fun marketplaceManage(@Path("id") id: Long, @Body body: MarketplaceRequest): ApiEnvelope
    @POST("marketplace/publish/bulk")
    suspend fun marketplaceBulk(@Body body: MarketplaceRequest): ApiEnvelope

    @POST("tools/geo/accessibility")
    suspend fun geoToolAccessibility(@Body body: GeoToolsRequest): ApiEnvelope

    @POST("tools/geo/reverse")
    suspend fun geoToolReverse(@Body body: GeoToolsRequest): ApiEnvelope

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiEnvelope

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): ApiEnvelope

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): ApiEnvelope

    @POST("auth/otp/request")
    suspend fun otpRequest(@Body body: OtpRequestBody): ApiEnvelope

    @POST("auth/otp/resend")
    suspend fun otpResend(@Body body: OtpRequestBody): ApiEnvelope

    @POST("auth/otp/verify")
    suspend fun otpVerify(@Body body: OtpVerifyBody): ApiEnvelope

    @POST("auth/register")
    suspend fun completeRegister(@Body body: PasswordCompleteRequest): ApiEnvelope

    @POST("auth/password-reset")
    suspend fun completePasswordReset(@Body body: PasswordCompleteRequest): ApiEnvelope

    @POST("export-security/verify-password")
    suspend fun exportSecurityVerifyPassword(@Body body: ExportPasswordRequest): ApiEnvelope

    @POST("export-security/verify-otp")
    suspend fun exportSecurityVerifyOtp(@Body body: ExportOtpVerifyRequest): ApiEnvelope

    @POST("export-security/resend-otp")
    suspend fun exportSecurityResendOtp(@Body body: ExportResendOtpRequest): ApiEnvelope

    @POST("auth/verify-phone/request")
    suspend fun verifyPhoneRequest(): ApiEnvelope

    @POST("auth/verify-phone/verify")
    suspend fun verifyPhoneComplete(@Body body: OtpVerifyBody): ApiEnvelope

    @POST("devices/register")
    suspend fun registerDevice(@Body body: DeviceRegisterRequest): ApiEnvelope

    @PATCH("devices/me")
    suspend fun updateDeviceFcm(@Body body: DeviceFcmPatchRequest): ApiEnvelope

    @GET("license/status")
    suspend fun licenseStatus(): ApiEnvelope

    @GET("shop/plans")
    suspend fun getShopPlans(): ApiEnvelope

    @POST("shop/checkout")
    suspend fun shopCheckout(@Body body: ShopCheckoutRequest): ApiEnvelope

    @POST("shop/discount")
    suspend fun shopDiscountPreview(@Body body: ShopDiscountPreviewRequest): ApiEnvelope

    @GET("shop/orders/{orderId}")
    suspend fun shopOrderStatus(@Path("orderId") orderId: String): ApiEnvelope

    @POST("shop/orders/{orderId}")
    suspend fun shopVerifyOrder(@Path("orderId") orderId: String): ApiEnvelope

    @GET("app/version")
    suspend fun getAppVersion(
        @Query("current_build") currentBuild: Int,
    ): ApiEnvelope

    @GET("settings/profile")
    suspend fun getProfile(): ApiEnvelope

    @PATCH("settings/profile")
    suspend fun updateProfile(@Body body: ProfileUpdateRequest): ApiEnvelope

    @Multipart
    @POST("settings/profile/avatar")
    suspend fun uploadProfileAvatar(@Part avatar: MultipartBody.Part): ApiEnvelope

    @POST("settings/profile/avatar")
    suspend fun setProfileAvatarKey(@Body body: ProfileAvatarKeyRequest): ApiEnvelope

    @DELETE("settings/profile/avatar")
    suspend fun deleteProfileAvatar(): ApiEnvelope

    @GET("settings/notifications")
    suspend fun getNotificationPrefs(): ApiEnvelope

    @PATCH("settings/notifications")
    suspend fun updateNotificationPrefs(@Body body: NotificationPrefsDto): ApiEnvelope

    @GET("dashboard")
    suspend fun getDashboard(): ApiEnvelope

    @GET("search/global")
    suspend fun globalSearch(
        @Query("q") query: String,
        @Query("limit") limit: Int? = null,
    ): ApiEnvelope

    @GET("notifications")
    suspend fun getNotifications(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): ApiEnvelope

    @GET("notifications/unread-count")
    suspend fun getUnreadNotificationCount(): ApiEnvelope

    @POST("notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: Long): ApiEnvelope

    @POST("notifications/read-all")
    suspend fun markAllNotificationsRead(): ApiEnvelope

    @POST("notifications/local-delivered")
    suspend fun reportReminderLocalDelivered(@Body body: ReminderLocalDeliveredRequest): ApiEnvelope

    @POST("crm/contacts/{id}/device-complete")
    suspend fun completeDeviceContact(@Path("id") id: Long, @Body body: kotlinx.serialization.json.JsonObject): ApiEnvelope

    @POST("crm/contacts/device-import")
    suspend fun importDeviceContacts(@Body body: kotlinx.serialization.json.JsonObject): ApiEnvelope

    @GET("crm/contacts/device-catalog")
    suspend fun getDeviceContactCatalog(@Query("page") page: Int, @Query("page_size") pageSize: Int = 200): ApiEnvelope

    @GET("crm/contacts")
    suspend fun getContacts(
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 50,
        @Query("customer_type") customerType: String? = null,
        @Query("status") status: String? = null,
        @Query("priority") priority: String? = null,
        @Query("due") due: String? = null,
        @Query("sort") sort: String? = null,
        @Query("tag") tag: String? = null,
        @Query("archive_scope") archiveScope: String? = null,
        @Query("archive_due") archiveDue: String? = null,
    ): ApiEnvelope

    @POST("crm/contacts/bulk-archive")
    suspend fun bulkArchiveContacts(@Body body: ContactBulkArchiveRequest): ApiEnvelope

    @GET("crm/neighborhoods")
    suspend fun getCrmNeighborhoods(): ApiEnvelope

    @GET("crm/contacts/{id}")
    suspend fun getContact(@Path("id") contactId: Long): ApiEnvelope

    @PATCH("crm/contacts/{id}")
    suspend fun updateContact(
        @Path("id") contactId: Long,
        @Body body: ContactUpdateRequest,
    ): ApiEnvelope

    @PATCH("crm/contacts/{id}")
    suspend fun patchContactArchive(
        @Path("id") contactId: Long,
        @Body body: ContactArchivePatchRequest,
    ): ApiEnvelope

    @PATCH("crm/contacts/{id}")
    suspend fun patchContactRestore(
        @Path("id") contactId: Long,
        @Body body: ContactRestorePatchRequest,
    ): ApiEnvelope

    @POST("crm/contacts/quick-lead")
    suspend fun quickLead(@Body body: QuickLeadRequest): ApiEnvelope

    @POST("crm/post-call/resolve")
    suspend fun postCallResolve(@Body body: PostCallResolveRequest): ApiEnvelope

    @POST("crm/contacts/{id}/activities")
    suspend fun createActivity(
        @Path("id") contactId: Long,
        @Body body: ActivityCreateRequest,
    ): ApiEnvelope

    @POST("crm/contacts/{id}/notes")
    suspend fun createNote(
        @Path("id") contactId: Long,
        @Body body: NoteCreateRequest,
    ): ApiEnvelope

    @POST("crm/contacts/{id}/reminders")
    suspend fun createReminder(
        @Path("id") contactId: Long,
        @Body body: ReminderCreateRequest,
    ): ApiEnvelope

    @GET("crm/reminders")
    suspend fun getReminders(
        @Query("due_from") dueFrom: String? = null,
        @Query("due_to") dueTo: String? = null,
        @Query("done") done: Boolean? = null,
    ): ApiEnvelope

    @POST("crm/reminders")
    suspend fun createStandaloneReminder(@Body body: ReminderCreateRequest): ApiEnvelope

    @PATCH("crm/reminders/{id}")
    suspend fun patchReminder(
        @Path("id") reminderId: Long,
        @Body body: ReminderPatchRequest,
    ): ApiEnvelope

    @DELETE("crm/reminders/{id}")
    suspend fun deleteReminder(@Path("id") reminderId: Long): ApiEnvelope

    @POST("crm/contacts/{id}/listings")
    suspend fun linkListing(
        @Path("id") contactId: Long,
        @Body body: LinkListingRequest,
    ): ApiEnvelope

    @POST("crm/contacts/{id}/send-listing")
    suspend fun sendListing(
        @Path("id") contactId: Long,
        @Body body: SendListingRequest,
    ): ApiEnvelope

    @GET("crm/radar")
    suspend fun getMatchRadar(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("status") status: String = "active",
        @Query("min_score") minScore: Int = 0,
        @Query("order") order: String = "newest",
        @Query("source") source: String = "all",
        @Query("q") query: String = "",
        @Query("property_id") propertyId: Long? = null,
    ): ApiEnvelope

    @GET("crm/contacts/{id}/matches")
    suspend fun getContactMatches(
        @Path("id") contactId: Long,
        @Query("crm_page") crmPage: Int? = null,
        @Query("divar_page") divarPage: Int? = null,
        @Query("page_size") pageSize: Int? = null,
    ): ApiEnvelope

    @POST("crm/contacts/{id}/matches/dismiss")
    suspend fun dismissContactMatch(@Path("id") contactId: Long, @Body match: PropertyMatchDto): ApiEnvelope

    @POST("crm/contacts/{id}/suggest")
    suspend fun suggestContactMatches(
        @Path("id") contactId: Long,
        @Body body: ContactSuggestRequest,
    ): ApiEnvelope

    @POST("crm/contacts/{id}/share-properties")
    suspend fun shareContactPortfolio(
        @Path("id") contactId: Long,
        @Body body: ContactPortfolioShareRequest,
    ): ApiEnvelope

    @GET("crm/contacts/{id}/documents")
    suspend fun getContactDocuments(@Path("id") contactId: Long): ApiEnvelope

    @Multipart
    @POST("crm/contacts/{id}/documents")
    suspend fun uploadContactDocument(
        @Path("id") contactId: Long,
        @Part("title") title: RequestBody,
        @Part file: MultipartBody.Part,
        @Part("doc_type") docType: RequestBody? = null,
        @Part("note") note: RequestBody? = null,
    ): ApiEnvelope

    @DELETE("crm/contacts/{id}/documents/{documentId}")
    suspend fun deleteContactDocument(
        @Path("id") contactId: Long,
        @Path("documentId") documentId: Long,
    ): ApiEnvelope

    @GET("crm/today")
    suspend fun getToday(): ApiEnvelope

    @POST("crm/today/actions")
    suspend fun todayAction(@Body body: TodayActionRequest): ApiEnvelope

    @GET("crm/deals")
    suspend fun getDeals(
        @Query("q") query: String? = null,
        @Query("stage") stage: String? = null,
        @Query("customer_id") customerId: Long? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): ApiEnvelope

    @GET("crm/deals/pipeline")
    suspend fun getDealPipeline(): ApiEnvelope

    @GET("crm/deals/stages")
    suspend fun getDealStages(): ApiEnvelope

    @POST("crm/deals/stages")
    suspend fun saveDealStages(@Body body: DealStagesSaveRequest): ApiEnvelope

    @GET("crm/deals/finance")
    suspend fun getDealFinanceDashboard(@Query("period") period: String? = null): ApiEnvelope

    @GET("crm/deals/finance/settings")
    suspend fun getDealFinanceSettings(): ApiEnvelope

    @POST("crm/deals/finance/settings")
    suspend fun saveDealFinanceSettings(@Body body: DealFinanceDefaultsDto): ApiEnvelope

    @PATCH("crm/deals/{id}/finance")
    suspend fun updateDealFinance(@Path("id") dealId: Long, @Body body: DealFinanceSaveRequest): ApiEnvelope

    @GET("crm/deals/{id}")
    suspend fun getDeal(@Path("id") dealId: Long): ApiEnvelope

    @POST("crm/deals")
    suspend fun createDeal(@Body body: DealCreateRequest): ApiEnvelope

    @PATCH("crm/deals/{id}")
    suspend fun updateDeal(@Path("id") dealId: Long, @Body body: DealUpdateRequest): ApiEnvelope

    @DELETE("crm/deals/{id}")
    suspend fun deleteDeal(@Path("id") dealId: Long): ApiEnvelope

    @POST("crm/deals/{id}/checklist")
    suspend fun toggleDealChecklist(
        @Path("id") dealId: Long,
        @Body body: DealChecklistToggleRequest,
    ): ApiEnvelope

    @POST("crm/deals/{id}/stage")
    suspend fun updateDealStage(@Path("id") dealId: Long, @Body body: DealStageRequest): ApiEnvelope

    @POST("crm/deals/{id}/follow-ups")
    suspend fun createDealFollowUp(@Path("id") dealId: Long, @Body body: DealFollowUpRequest): ApiEnvelope

    @PATCH("crm/deals/{id}/next-action")
    suspend fun updateDealNextAction(@Path("id") dealId: Long, @Body body: DealNextActionRequest): ApiEnvelope

    @POST("crm/deals/{id}/next-action/complete")
    suspend fun completeDealNextAction(@Path("id") dealId: Long, @Body body: Map<String, String> = emptyMap()): ApiEnvelope

    @GET("crm/deals/{id}/timeline")
    suspend fun getDealTimeline(
        @Path("id") dealId: Long,
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0,
    ): ApiEnvelope

    @GET("crm/deals/duplicate-check")
    suspend fun checkDuplicateDeal(
        @Query("property_id") propertyId: Long,
        @Query("customer_id") customerId: Long,
    ): ApiEnvelope

    @GET("crm/deals/{id}/journey")
    suspend fun getDealJourney(@Path("id") dealId: Long): ApiEnvelope

    @GET("crm/deals/{id}/contracts")
    suspend fun getDealContracts(@Path("id") dealId: Long): ApiEnvelope

    @POST("crm/deals/{id}/contracts")
    suspend fun createDealContract(
        @Path("id") dealId: Long,
        @Body body: DealContractCreateRequest,
    ): ApiEnvelope

    @GET("crm/deals/{id}/commission-splits")
    suspend fun getDealCommissionSplits(@Path("id") dealId: Long): ApiEnvelope

    @POST("crm/deals/{id}/commission-splits")
    suspend fun saveDealCommissionSplits(
        @Path("id") dealId: Long,
        @Body body: DealCommissionSplitSaveRequest,
    ): ApiEnvelope

    @POST("workspace/bridge")
    suspend fun createWorkspaceBridge(@Body body: WorkspaceBridgeRequest): ApiEnvelope

    @GET("contracts")
    suspend fun getContracts(
        @Query("q") query: String? = null,
        @Query("status") status: String? = null,
        @Query("type") type: String? = null,
        @Query("deal_linked") dealLinked: String? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("sort") sort: String? = null,
        @Query("needs_action") needsAction: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): ApiEnvelope

    @POST("contracts")
    suspend fun createContract(@Body body: ContractCreateRequest): ApiEnvelope

    @GET("contracts/{id}")
    suspend fun getContractDetail(@Path("id") contractId: Long): ApiEnvelope

    @GET("contracts/{id}/wizard")
    suspend fun getContractWizard(
        @Path("id") contractId: Long,
        @Query("step") step: String? = null,
    ): ApiEnvelope

    @PATCH("contracts/{id}/wizard")
    suspend fun patchContractWizard(
        @Path("id") contractId: Long,
        @Body body: ContractWizardPatchRequest,
    ): ApiEnvelope

    @GET("contracts/wizard/customers")
    suspend fun searchContractWizardCustomers(
        @Query("q") query: String? = null,
        @Query("offset") offset: Int = 0,
        @Query("limit") limit: Int = 20,
    ): ApiEnvelope

    @GET("contracts/wizard/customers/{customer_id}")
    suspend fun getContractWizardCustomer(@Path("customer_id") customerId: Long): ApiEnvelope

    @GET("contracts/wizard/properties/{property_id}")
    suspend fun getContractWizardProperty(@Path("property_id") propertyId: Long): ApiEnvelope

    @POST("contracts/{id}/actions")
    suspend fun postContractAction(
        @Path("id") contractId: Long,
        @Body body: ContractActionRequest,
    ): ApiEnvelope

    @POST("contracts/{id}/handover")
    suspend fun createContractHandover(@Path("id") contractId: Long): ApiEnvelope

    @GET("contracts/{id}/handover/{handoverId}/wizard")
    suspend fun getContractHandoverWizard(
        @Path("id") contractId: Long,
        @Path("handoverId") handoverId: Long,
        @Query("step") step: String? = null,
    ): ApiEnvelope

    @PATCH("contracts/{id}/handover/{handoverId}/wizard")
    suspend fun patchContractHandoverWizard(
        @Path("id") contractId: Long,
        @Path("handoverId") handoverId: Long,
        @Body body: HandoverWizardPatchRequest,
    ): ApiEnvelope

    @GET("contracts/wizard/properties")
    suspend fun searchContractWizardProperties(
        @Query("q") query: String? = null,
        @Query("offset") offset: Int = 0,
        @Query("limit") limit: Int = 20,
    ): ApiEnvelope

    @GET("contracts/{id}/timeline")
    suspend fun getContractTimeline(@Path("id") contractId: Long): ApiEnvelope

    @GET("contracts/{id}/attachments")
    suspend fun getContractAttachments(@Path("id") contractId: Long): ApiEnvelope

    @Multipart
    @POST("contracts/{id}/attachments")
    suspend fun uploadContractAttachment(
        @Path("id") contractId: Long,
        @Part file: MultipartBody.Part,
        @Part("title") title: okhttp3.RequestBody? = null,
        @Part("attachment_type") attachmentType: okhttp3.RequestBody? = null,
        @Part("handover_id") handoverId: okhttp3.RequestBody? = null,
    ): ApiEnvelope

    @GET("crm/properties/location-options")
    suspend fun getPropertyLocationOptions(): ApiEnvelope

    @GET("crm/properties")
    suspend fun getProperties(
        @Query("q") query: String? = null,
        @Query("deal_mode") dealMode: String? = null,
        @Query("property_type") propertyType: String? = null,
        @Query("city") city: String? = null,
        @Query("transaction_status") transactionStatus: String? = null,
        @Query("folder_id") folderId: Long? = null,
        @Query("cabinet_id") cabinetId: String? = null,
        @Query("archive_scope") archiveScope: String? = null,
        @Query("archive_due") archiveDue: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("neighborhood") neighborhood: String? = null,
        @Query("street") street: String? = null,
    ): ApiEnvelope

    @POST("crm/properties/{id}/archive")
    suspend fun archiveProperty(
        @Path("id") propertyId: Long,
        @Body body: PropertyArchiveRequest,
    ): ApiEnvelope

    @POST("crm/properties/{id}/rental-reminder")
    suspend fun savePropertyRentalReminder(
        @Path("id") propertyId: Long,
        @Body body: PropertyRentalReminderRequest,
    ): ApiEnvelope

    @POST("crm/properties/{id}/restore")
    suspend fun restoreProperty(@Path("id") propertyId: Long): ApiEnvelope

    @POST("crm/properties/bulk-archive")
    suspend fun bulkArchiveProperties(@Body body: PropertyBulkArchiveRequest): ApiEnvelope

    @GET("crm/property-folders")
    suspend fun getPropertyFolders(@Query("cabinet_id") cabinetId: String? = null): ApiEnvelope

    @POST("crm/property-folders")
    suspend fun createPropertyFolder(@Body body: PropertyFolderCreateRequest): ApiEnvelope

    @PATCH("crm/property-folders/{folderId}")
    suspend fun updatePropertyFolder(
        @Path("folderId") folderId: Long,
        @Body body: PropertyFolderUpdateRequest,
    ): ApiEnvelope

    @DELETE("crm/property-folders/{folderId}")
    suspend fun deletePropertyFolder(@Path("folderId") folderId: Long): ApiEnvelope

    @POST("crm/property-folders/reorder")
    suspend fun reorderPropertyFolders(@Body body: PropertyFolderReorderRequest): ApiEnvelope

    @POST("crm/property-folders/{folderId}/properties/{propertyId}")
    suspend fun addPropertyToFolder(
        @Path("folderId") folderId: Long,
        @Path("propertyId") propertyId: Long,
    ): ApiEnvelope

    @DELETE("crm/property-folders/{folderId}/properties/{propertyId}")
    suspend fun removePropertyFromFolder(
        @Path("folderId") folderId: Long,
        @Path("propertyId") propertyId: Long,
    ): ApiEnvelope

    @GET("crm/property-cabinets")
    suspend fun getPropertyCabinets(): ApiEnvelope

    @POST("crm/property-cabinets")
    suspend fun createPropertyCabinet(@Body body: PropertyCabinetCreateRequest): ApiEnvelope

    @PATCH("crm/property-cabinets/{cabinetId}")
    suspend fun updatePropertyCabinet(
        @Path("cabinetId") cabinetId: Long,
        @Body body: PropertyCabinetUpdateRequest,
    ): ApiEnvelope

    @DELETE("crm/property-cabinets/{cabinetId}")
    suspend fun deletePropertyCabinet(@Path("cabinetId") cabinetId: Long): ApiEnvelope

    @POST("crm/property-cabinets/reorder")
    suspend fun reorderPropertyCabinets(@Body body: PropertyCabinetReorderRequest): ApiEnvelope

    @POST("crm/property-cabinets/{cabinetId}/folders/{folderId}")
    suspend fun assignFolderToCabinet(
        @Path("cabinetId") cabinetId: Long,
        @Path("folderId") folderId: Long,
    ): ApiEnvelope

    @DELETE("crm/property-cabinets/{cabinetId}/folders/{folderId}")
    suspend fun removeFolderFromCabinet(
        @Path("cabinetId") cabinetId: Long,
        @Path("folderId") folderId: Long,
    ): ApiEnvelope

    @GET("crm/properties/{id}")
    suspend fun getProperty(@Path("id") propertyId: Long): ApiEnvelope

    @POST("crm/properties")
    suspend fun createProperty(@Body body: PropertyCreateRequest): ApiEnvelope

    @PATCH("crm/properties/{id}")
    suspend fun updateProperty(
        @Path("id") propertyId: Long,
        @Body body: PropertyUpdateRequest,
    ): ApiEnvelope

    @POST("crm/properties/{id}/status")
    suspend fun updatePropertyStatus(
        @Path("id") propertyId: Long,
        @Body body: PropertyStatusRequest,
    ): ApiEnvelope

    @POST("crm/properties/{id}/location")
    suspend fun updatePropertyLocation(
        @Path("id") propertyId: Long,
        @Body body: PropertyLocationRequest,
    ): ApiEnvelope

    @POST("crm/properties/{id}/geo-reverse")
    suspend fun retryPropertyGeoReverse(@Path("id") propertyId: Long): ApiEnvelope

    @POST("crm/properties/{id}/geo-reverse")
    suspend fun confirmPropertyGeoAddress(@Path("id") propertyId: Long, @Body body: PropertyGeoReverseConfirmRequest): ApiEnvelope

    @POST("crm/properties/{id}/nearby-pois")
    suspend fun fetchPropertyNearbyPois(
        @Path("id") propertyId: Long,
        @Body body: PropertyNearbyPoisRequest,
    ): ApiEnvelope

    @POST("crm/properties/{id}/duplicate")
    suspend fun duplicateProperty(@Path("id") propertyId: Long): ApiEnvelope

    @DELETE("crm/properties/{id}")
    suspend fun deleteProperty(@Path("id") propertyId: Long): ApiEnvelope

    @GET("crm/properties/{id}/public-share")
    suspend fun getPropertyPublicShare(@Path("id") propertyId: Long): ApiEnvelope

    @PATCH("crm/properties/{id}/public-share")
    suspend fun updatePropertyPublicShare(
        @Path("id") propertyId: Long,
        @Body body: ListingPublicShareUpdateRequest,
    ): ApiEnvelope

    @GET("crm/properties/map")
    suspend fun getCrmPropertyMap(@QueryMap params: Map<String, String>): ApiEnvelope

    @GET("crm/properties/{id}/team-shares")
    suspend fun getPropertyTeamShares(
        @Path("id") propertyId: Long,
        @Query("members") members: Int? = null,
        @Query("q") query: String? = null,
    ): ApiEnvelope

    @POST("crm/properties/{id}/team-shares")
    suspend fun grantPropertyTeamShare(
        @Path("id") propertyId: Long,
        @Body body: PropertyTeamShareGrantRequest,
    ): ApiEnvelope

    @DELETE("crm/properties/{id}/team-shares")
    suspend fun revokePropertyTeamShare(
        @Path("id") propertyId: Long,
        @Query("share_id") shareId: Long,
    ): ApiEnvelope

    @POST("crm/properties/{id}/contacts")
    suspend fun linkPropertyContact(
        @Path("id") propertyId: Long,
        @Body body: PropertyLinkContactRequest,
    ): ApiEnvelope

    @Multipart
    @POST("crm/properties/{id}/documents")
    suspend fun uploadPropertyDocument(
        @Path("id") propertyId: Long,
        @Part file: okhttp3.MultipartBody.Part,
        @Part("title") title: okhttp3.RequestBody,
        @Part("doc_type") docType: okhttp3.RequestBody,
        @Part("note") note: okhttp3.RequestBody,
    ): ApiEnvelope

    @DELETE("crm/properties/{id}/documents/{documentId}")
    suspend fun deletePropertyDocument(
        @Path("id") propertyId: Long,
        @Path("documentId") documentId: Long,
    ): ApiEnvelope

    @Multipart
    @POST("crm/properties/{id}/images/edit")
    suspend fun replacePropertyImage(
        @Path("id") propertyId: Long,
        @Part("expected_url") expectedUrl: RequestBody,
        @Part image: MultipartBody.Part,
    ): ApiEnvelope

    @Multipart
    @POST("crm/properties/{id}/images")
    suspend fun uploadPropertyImage(
        @Path("id") propertyId: Long,
        @Part image: okhttp3.MultipartBody.Part,
    ): ApiEnvelope

    @GET("crm/properties/{id}/content-studio/session")
    suspend fun getContentStudioSession(@Path("id") propertyId: Long): ApiEnvelope

    @PUT("crm/properties/{id}/content-studio/draft")
    suspend fun putContentStudioDraft(
        @Path("id") propertyId: Long,
        @Body body: ContentStudioDraftPutRequest,
    ): ApiEnvelope

    @PUT("crm/properties/{id}/content-studio/brand")
    suspend fun putContentStudioBrand(
        @Path("id") propertyId: Long,
        @Body body: Map<String, @JvmSuppressWildcards Any>,
    ): ApiEnvelope

    @POST("crm/properties/{id}/content-studio/ai/{action}")
    suspend fun postContentStudioAi(
        @Path("id") propertyId: Long,
        @Path("action") action: String,
        @Body body: Map<String, @JvmSuppressWildcards Any> = emptyMap(),
    ): ApiEnvelope

    @GET("crm/properties/{id}/content-studio/templates/{templateId}/manifest")
    suspend fun getContentStudioManifest(
        @Path("id") propertyId: Long,
        @Path("templateId") templateId: String,
        @Query("format") format: String = "story",
    ): ApiEnvelope

    @GET("filing/datasets")
    suspend fun getDatasets(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): ApiEnvelope

    @GET("filing/datasets/{id}")
    suspend fun getDataset(@Path("id") datasetId: String): ApiEnvelope

    @PATCH("filing/datasets/{id}")
    suspend fun renameDataset(
        @Path("id") datasetId: String,
        @Body body: DatasetRenameRequest,
    ): ApiEnvelope

    @POST("filing/datasets/{id}/delete-consultants")
    suspend fun deleteDatasetConsultants(@Path("id") datasetId: String): ApiEnvelope

    @POST("filing/datasets/{id}/delete-disguised-consultants")
    suspend fun deleteDatasetDisguisedConsultants(@Path("id") datasetId: String): ApiEnvelope

    @DELETE("filing/datasets/{id}")
    suspend fun deleteDataset(@Path("id") datasetId: String): ApiEnvelope

    @GET("filing/datasets/{id}/location-options")
    suspend fun getDatasetLocationOptions(@Path("id") datasetId: String): ApiEnvelope

    @GET("filing/datasets/{id}/listings")
    suspend fun getListings(
        @Path("id") datasetId: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 50,
        @Query("q") query: String? = null,
        @QueryMap filters: Map<String, String> = emptyMap(),
    ): ApiEnvelope

    @POST("filing/listings/{token}/image-failure")
    suspend fun reportListingImageFailure(@Path("token") token: String, @Body body: Map<String, String>): ApiEnvelope

    @GET("filing/listings/{token}")
    suspend fun getListingDetail(@Path("token") token: String): ApiEnvelope

    @GET("filing/listings/{token}/benchmark")
    suspend fun getListingBenchmark(@Path("token") token: String): ApiEnvelope

    @PATCH("filing/listings/{token}")
    suspend fun updateListing(
        @Path("token") token: String,
        @Body body: ListingUpdateRequest,
    ): ApiEnvelope

    @DELETE("filing/listings/{token}")
    suspend fun deleteListing(@Path("token") token: String): ApiEnvelope

    @GET("filing/listings/{token}/public-share")
    suspend fun getListingPublicShare(@Path("token") token: String): ApiEnvelope

    @PATCH("filing/listings/{token}/public-share")
    suspend fun updateListingPublicShare(
        @Path("token") token: String,
        @Body body: ListingPublicShareUpdateRequest,
    ): ApiEnvelope

    @PATCH("filing/listings/{token}/meta")
    suspend fun updateListingMeta(
        @Path("token") token: String,
        @Body body: ListingMetaUpdateRequest,
    ): ApiEnvelope

    @POST("filing/listings/{token}/favorite")
    suspend fun toggleListingFavorite(@Path("token") token: String): ApiEnvelope

    @POST("filing/listings/{token}/advertiser-feedback")
    suspend fun submitListingAdvertiserFeedback(
        @Path("token") token: String,
        @Body body: AdvertiserFeedbackRequest,
    ): ApiEnvelope

    @GET("filing/listings/{token}/divar-contact/status")
    suspend fun getDivarContactListingStatus(@Path("token") token: String): ApiEnvelope

    @GET("filing/divar-contact/status")
    suspend fun getDivarAccountStatus(): ApiEnvelope

    @POST("filing/divar-contact/review")
    suspend fun reviewDivarAccount(): ApiEnvelope

    @POST("filing/divar-contact/otp/send")
    suspend fun sendDivarContactOtp(@Body body: DivarOtpSendRequest): ApiEnvelope

    @POST("filing/divar-contact/otp/verify")
    suspend fun verifyDivarContactOtp(@Body body: DivarOtpVerifyRequest): ApiEnvelope

    @POST("filing/divar-contact/disconnect")
    suspend fun disconnectDivarContact(): ApiEnvelope

    @POST("filing/listings/{token}/divar-contact/fetch")
    suspend fun fetchDivarContactPhone(@Path("token") token: String): ApiEnvelope

    @DELETE("filing/listings/{token}/contacts/{linkId}")
    suspend fun unlinkListingContact(
        @Path("token") token: String,
        @Path("linkId") linkId: Long,
    ): ApiEnvelope

    @GET("filing/search")
    suspend fun searchListings(
        @Query("q") query: String? = null,
        @Query("dataset_id") datasetId: String? = null,
        @Query("dataset_ids") datasetIds: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 30,
        @QueryMap filters: Map<String, String> = emptyMap(),
    ): ApiEnvelope

    @GET("filing/listings/map")
    suspend fun getFilingListingsMap(@QueryMap params: Map<String, String>): ApiEnvelope

    @GET("extractions/limits")
    suspend fun extractionLimits(): ApiEnvelope

    @POST("extractions/upload")
    suspend fun uploadExtraction(@Body body: ExtractionUploadRequest): ApiEnvelope

    @GET("extractions/schedules")
    suspend fun getExtractionSchedules(): ApiEnvelope

    @POST("extractions/schedules")
    suspend fun createExtractionSchedule(@Body body: ExtractionScheduleCreateRequest): ApiEnvelope

    @GET("extractions/schedules/due")
    suspend fun getDueExtractionSchedules(): ApiEnvelope

    @GET("extractions/schedules/{id}")
    suspend fun getExtractionSchedule(@Path("id") scheduleId: Long): ApiEnvelope

    @PATCH("extractions/schedules/{id}")
    suspend fun updateExtractionSchedule(
        @Path("id") scheduleId: Long,
        @Body body: ExtractionScheduleUpdateRequest,
    ): ApiEnvelope

    @DELETE("extractions/schedules/{id}")
    suspend fun deleteExtractionSchedule(@Path("id") scheduleId: Long): ApiEnvelope

    @POST("extractions/schedules/{id}/toggle")
    suspend fun toggleExtractionSchedule(@Path("id") scheduleId: Long): ApiEnvelope

    @GET("extractions/schedules/{id}/runs")
    suspend fun getExtractionScheduleRuns(
        @Path("id") scheduleId: Long,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): ApiEnvelope

    @POST("extractions/schedules/{id}/runs/start")
    suspend fun startExtractionScheduleRun(@Path("id") scheduleId: Long): ApiEnvelope

    @POST("extractions/runs/{id}/fail")
    suspend fun failExtractionRun(
        @Path("id") runId: Long,
        @Body body: ExtractionRunFailRequest,
    ): ApiEnvelope

    @GET("filing/datasets/{id}/crm/matches/v1")
    suspend fun datasetCrmMatches(@Path("id") datasetId: String, @Query("listing") listingIds: List<Long>): ApiEnvelope

    @retrofit2.http.FormUrlEncoded
    @POST("filing/datasets/{id}/crm/{listingId}/reminder/v1")
    suspend fun datasetCrmReminder(@Path("id") datasetId: String, @Path("listingId") listingId: Long,
        @retrofit2.http.Field("minutes") minutes: Int, @retrofit2.http.Field("customer_id") customerId: Long?): ApiEnvelope

    @retrofit2.http.FormUrlEncoded
    @POST("filing/datasets/{id}/assistant/v1")
    suspend fun datasetEvidenceAssistant(@Path("id") datasetId: String,
        @retrofit2.http.FieldMap fields: Map<String,String>): ApiEnvelope

    @GET("filing/datasets/{id}/valuation/v1")
    suspend fun datasetValuationCatalog(@Path("id") datasetId: String): ApiEnvelope

    @retrofit2.http.FormUrlEncoded
    @POST("filing/datasets/{id}/valuation/v1")
    suspend fun datasetValuation(
        @Path("id") datasetId: String,
        @retrofit2.http.FieldMap subject: Map<String, String>,
    ): ApiEnvelope

    @GET("filing/datasets/{id}/intelligence/v2")
    suspend fun getDatasetIntelligenceV2(
        @Path("id") datasetId: String,
        @QueryMap filters: Map<String, String> = emptyMap(),
    ): ApiEnvelope

    @GET("filing/datasets/{id}/map/v3/bootstrap")
    suspend fun getDatasetMapBootstrapV3(@Path("id") datasetId: String): ApiEnvelope

    @GET("filing/datasets/{id}/map/v3")
    suspend fun getDatasetMapV3(
        @Path("id") datasetId: String,
        @QueryMap params: Map<String, String>,
    ): ApiEnvelope

    @GET("filing/datasets/{id}/insights")
    suspend fun getDatasetInsights(@Path("id") datasetId: String): ApiEnvelope

    @POST("filing/datasets/{id}/insights/ai")
    suspend fun datasetMarketAi(@Path("id") datasetId: String, @Body body: DatasetMarketAiRequest): ApiEnvelope

    @GET("filing/datasets/{id}/map")
    suspend fun getDatasetMap(@Path("id") datasetId: String): ApiEnvelope

    @GET("crm/properties/{id}/contact-matches")
    suspend fun getPropertyContactMatches(
        @Path("id") propertyId: Long,
        @Query("page") page: Int? = null,
        @Query("page_size") pageSize: Int? = null,
    ): ApiEnvelope

    @POST("crm/properties/{id}/suggest-contacts")
    suspend fun suggestPropertyContacts(
        @Path("id") propertyId: Long,
        @Body body: PropertySuggestContactsRequest,
    ): ApiEnvelope

    @GET("crm/templates")
    suspend fun getMessageTemplates(): ApiEnvelope

    @GET("crm/saved-filters")
    suspend fun getSavedFilters(
        @Query("entity") entity: String? = null,
        @Query("include_new_count") includeNewCount: Int? = null,
    ): ApiEnvelope

    @POST("crm/saved-filters")
    suspend fun createSavedFilter(@Body body: SavedFilterCreateRequest): ApiEnvelope

    @DELETE("crm/saved-filters/{id}")
    suspend fun deleteSavedFilter(@Path("id") filterId: Long): ApiEnvelope

    @POST("crm/saved-filters/{id}/pin")
    suspend fun pinSavedFilter(@Path("id") filterId: Long): ApiEnvelope

    @GET("support/tickets")
    suspend fun getSupportTickets(
        @Query("status") status: String? = null,
        @Query("priority") priority: String? = null,
        @Query("q") query: String? = null,
    ): ApiEnvelope

    @POST("support/tickets")
    suspend fun createSupportTicket(@Body body: SupportTicketCreateRequest): ApiEnvelope

    @GET("support/tickets/{id}")
    suspend fun getSupportTicket(@Path("id") ticketId: Long): ApiEnvelope

    @Multipart
    @POST("support/tickets/{id}/reply")
    suspend fun replySupportTicket(
        @Path("id") ticketId: Long,
        @Part("body") body: RequestBody,
        @Part attachment: MultipartBody.Part? = null,
    ): ApiEnvelope

    @POST("support/tickets/{id}/close")
    suspend fun closeSupportTicket(@Path("id") ticketId: Long): ApiEnvelope

    @POST("support/tickets/{id}/reopen")
    suspend fun reopenSupportTicket(@Path("id") ticketId: Long): ApiEnvelope

    @GET("ai/quota")
    suspend fun getAiQuota(): ApiEnvelope

    @GET("ai/capabilities")
    suspend fun getAiCapabilities(): ApiEnvelope

    @POST("ai/nl/parse")
    suspend fun nlCommandParse(@Body body: NlCommandParseRequest): ApiEnvelope

    @POST("ai/nl/confirm")
    suspend fun nlCommandConfirm(@Body body: NlCommandConfirmRequest): ApiEnvelope

    @POST("ai/nl/resolve-contact")
    suspend fun nlCommandResolveContact(@Body body: NlCommandResolveContactRequest): ApiEnvelope

    @GET("sharing/defaults")
    suspend fun getPublicShareDefaults(): ApiEnvelope

    @POST("ai/share-copy")
    suspend fun aiShareCopy(@Body body: AiShareCopyRequest): ApiEnvelope

    @POST("ai/draft-message")
    suspend fun aiDraftMessage(@Body body: AiDraftMessageRequest): ApiEnvelope

    @POST("ai/summarize-listing")
    suspend fun aiSummarizeListing(@Body body: AiSummarizeListingRequest): ApiEnvelope

    @POST("ai/summarize-property")
    suspend fun aiSummarizeProperty(@Body body: AiSummarizePropertyRequest): ApiEnvelope

    @GET("crm/team/overview")
    suspend fun getTeamOverview(): ApiEnvelope

    @GET("crm/team/members")
    suspend fun getTeamMembers(@Query("exclude_self") excludeSelf: Int? = null): ApiEnvelope

    @GET("crm/team/unread")
    suspend fun getTeamUnread(): ApiEnvelope

    @GET("crm/team/messages")
    suspend fun getTeamMessages(
        @Query("folder") folder: String? = null,
        @Query("page") page: Int? = null,
    ): ApiEnvelope

    @POST("crm/team/messages")
    suspend fun sendTeamMessage(@Body body: TeamSendMessageRequest): ApiEnvelope

    @GET("crm/team/messages/{id}")
    suspend fun getTeamThread(@Path("id") threadId: Long): ApiEnvelope

    @PATCH("crm/team/messages/{id}")
    suspend fun patchTeamThread(
        @Path("id") threadId: Long,
        @Body body: TeamThreadStateRequest,
    ): ApiEnvelope

    @POST("crm/team/messages/{id}")
    suspend fun replyTeamThread(
        @Path("id") threadId: Long,
        @Body body: TeamReplyRequest,
    ): ApiEnvelope

    @GET("crm/team/announcements")
    suspend fun getTeamAnnouncements(
        @Query("unread") unread: Int? = null,
        @Query("important") important: Int? = null,
    ): ApiEnvelope

    @POST("crm/team/announcements")
    suspend fun createTeamAnnouncement(@Body body: TeamCreateAnnouncementRequest): ApiEnvelope

    @GET("crm/team/announcements/{id}")
    suspend fun getTeamAnnouncement(@Path("id") announcementId: Long): ApiEnvelope

    @POST("crm/team/announcements/{id}")
    suspend fun markTeamAnnouncementRead(
        @Path("id") announcementId: Long,
        @Body body: TeamActionRequest = TeamActionRequest(action = "read"),
    ): ApiEnvelope

    @GET("crm/team/notifications")
    suspend fun getTeamPanelNotifications(@Query("unread") unread: Int? = null): ApiEnvelope

    @POST("crm/team/notifications")
    suspend fun markTeamPanelNotifications(@Body body: TeamActionRequest): ApiEnvelope

    @GET("crm/team/inbox")
    suspend fun getTeamLeadInbox(@Query("filter") filter: String? = null): ApiEnvelope

    @POST("crm/team/inbox")
    suspend fun createTeamLead(@Body body: TeamCreateLeadRequest): ApiEnvelope

    @POST("crm/team/inbox")
    suspend fun assignTeamLeads(@Body body: TeamAssignLeadsRequest): ApiEnvelope

    @POST("crm/team/leads/{id}/assign")
    suspend fun assignTeamLead(
        @Path("id") customerId: Long,
        @Body body: TeamLeadAssignRequest,
    ): ApiEnvelope

    @POST("crm/team/leads/{id}/transfer")
    suspend fun transferTeamLead(
        @Path("id") customerId: Long,
        @Body body: TeamLeadTransferRequest,
    ): ApiEnvelope

    @GET("agency/home")
    suspend fun getAgencyHome(): ApiEnvelope

    @GET("agency/advisors")
    suspend fun getAgencyAdvisors(
        @Query("q") query: String? = null,
        @Query("status") status: String? = null,
    ): ApiEnvelope

    @GET("agency/advisors/{id}")
    suspend fun getAgencyAdvisorDetail(@Path("id") memberId: Long): ApiEnvelope

    @GET("agency/advisors/{id}/workspace")
    suspend fun getAgencyAdvisorWorkspace(
        @Path("id") memberId: Long,
        @QueryMap params: Map<String, String>,
    ): ApiEnvelope

    @POST("agency/advisors/{id}/actions")
    suspend fun agencyAdvisorAction(
        @Path("id") memberId: Long,
        @Body body: AgencyAdvisorActionRequest,
    ): ApiEnvelope

    @POST("agency/invitations")
    suspend fun createAgencyInvitation(@Body body: AgencyInviteRequest): ApiEnvelope

    @POST("agency/invitations/{id}")
    suspend fun agencyInvitationAction(
        @Path("id") invitationId: Long,
        @Body body: AgencyInvitationActionRequest,
    ): ApiEnvelope

    @GET("agency/seats")
    suspend fun getAgencySeats(): ApiEnvelope

    @POST("agency/seats")
    suspend fun mutateAgencySeat(@Body body: AgencySeatMutationRequest): ApiEnvelope

    @GET("agency/contracts")
    suspend fun getAgencyContracts(
        @Query("q") query: String? = null,
        @Query("status") status: String? = null,
        @Query("type") type: String? = null,
        @Query("advisor") advisorMemberId: Long? = null,
        @Query("deal_linked") dealLinked: String? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("sort") sort: String? = null,
        @Query("needs_action") needsAction: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): ApiEnvelope

    @GET("agency/performance")
    suspend fun getAgencyPerformance(@Query("days") days: Int? = null): ApiEnvelope

    @GET("agency/activity")
    suspend fun getAgencyActivity(
        @Query("advisor") advisorMemberId: Long? = null,
        @Query("event_type") eventType: String? = null,
    ): ApiEnvelope

    @GET("agency/invite/preview")
    suspend fun getAgencyInvitePreview(@Query("token") token: String): ApiEnvelope

    @POST("agency/invite/respond")
    suspend fun respondAgencyInvite(@Body body: AgencyInviteRespondRequest): ApiEnvelope

    @GET("agency/settings")
    suspend fun getAgencySettings(): ApiEnvelope

    @PATCH("agency/settings")
    suspend fun patchAgencySettings(@Body body: AgencySettingsPatchRequest): ApiEnvelope

    @GET("agency/audit")
    suspend fun getAgencyAudit(@Query("limit") limit: Int? = null): ApiEnvelope

    @POST("agency/space/moderate/bulk")
    suspend fun bulkModerateAgencySpace(@Body body: AgencySpaceBulkModerateRequest): ApiEnvelope

    @GET("agency/space/locations")
    suspend fun getAgencyLocationOptions(@QueryMap params: Map<String, String>): ApiEnvelope

    @GET("agency/space/folders")
    suspend fun getAgencyCabinets(): ApiEnvelope

    @POST("agency/space/folders")
    suspend fun createAgencyCabinet(@Body body: AgencyCabinetNameRequest): ApiEnvelope

    @PATCH("agency/space/folders/{id}")
    suspend fun renameAgencyCabinet(@Path("id") id: Long, @Body body: AgencyCabinetNameRequest): ApiEnvelope

    @DELETE("agency/space/folders/{id}")
    suspend fun deleteAgencyCabinet(@Path("id") id: Long): ApiEnvelope

    @GET("agency/space/folders/{id}/items")
    suspend fun getAgencyCabinetItems(@Path("id") id: Long, @QueryMap params: Map<String, String>): ApiEnvelope

    @POST("agency/space/folders/{id}/items")
    suspend fun changeAgencyCabinetItems(@Path("id") id: Long, @Body body: AgencyCabinetItemsRequest): ApiEnvelope

    @GET("agency/space/collaborations")
    suspend fun getAgencyCollaborations(@QueryMap params: Map<String, String>): ApiEnvelope

    @POST("agency/space/collaborations")
    suspend fun mutateAgencyCollaboration(@Body request: AgencyCollaborationMutation): ApiEnvelope

    @GET("agency/space/urgent-needs")
    suspend fun getAgencyUrgentNeeds(@QueryMap params: Map<String, String>): ApiEnvelope

    @POST("agency/space/urgent-needs")
    suspend fun mutateAgencyUrgentNeed(@Body request: AgencyUrgentMutation): ApiEnvelope

    @GET("agency/space/map")
    suspend fun getAgencySharedMap(@QueryMap params: Map<String, String>): ApiEnvelope

    @GET("agency/space/smart-alerts")
    suspend fun getAgencySmartAlerts(@QueryMap params: Map<String, String>): ApiEnvelope

    @POST("agency/space/smart-alerts")
    suspend fun markAgencySmartAlerts(@Body request: AgencySmartAlertRequest): ApiEnvelope

    @GET("agency/space/team-matches")
    suspend fun getAgencyTeamMatches(@QueryMap params: Map<String, String>): ApiEnvelope

    @GET("agency/space/items")
    suspend fun getAgencySpaceItems(@QueryMap params: Map<String, String>): ApiEnvelope

    @GET("agency/space/analytics")
    suspend fun getAgencySpaceAnalytics(): ApiEnvelope

    @POST("agency/space/items/{id}/availability")
    suspend fun confirmAgencyPropertyAvailability(@Path("id") itemId: Long, @Body request: AgencyPropertyAvailabilityRequest): ApiEnvelope

    @GET("agency/space/items/{id}/notes")
    suspend fun getAgencyPropertyNotes(@Path("id") itemId: Long, @QueryMap params: Map<String, String>): ApiEnvelope

    @POST("agency/space/items/{id}/notes")
    suspend fun mutateAgencyPropertyNote(@Path("id") itemId: Long, @Body request: AgencyNoteRequest): ApiEnvelope

    @GET("agency/space/items/{id}/activity")
    suspend fun getAgencyPropertyActivity(@Path("id") itemId: Long, @QueryMap params: Map<String, String>): ApiEnvelope

    @POST("agency/space/items/{id}/activity")
    suspend fun addAgencyPropertyActivity(@Path("id") itemId: Long, @Body request: AgencyPropertyActivityRequest): ApiEnvelope

    @GET("agency/space/items/{id}")
    suspend fun getAgencySpaceItem(@Path("id") itemId: Long): ApiEnvelope

    @PATCH("agency/space/items/{id}")
    suspend fun updateAgencySpaceItem(
        @Path("id") itemId: Long,
        @Body body: AgencySpaceUpdateRequest,
    ): ApiEnvelope

    @POST("agency/space/publish/property")
    suspend fun publishAgencySpaceProperty(@Body body: AgencySpacePublishRequest): ApiEnvelope

    @POST("agency/space/publish/contact")
    suspend fun publishAgencySpaceContact(@Body body: AgencySpacePublishRequest): ApiEnvelope

    @POST("agency/space/items/{id}/unpublish")
    suspend fun unpublishAgencySpaceItem(@Path("id") itemId: Long): ApiEnvelope

    @POST("agency/space/items/{id}/copy")
    suspend fun copyAgencySpaceItem(@Path("id") itemId: Long): ApiEnvelope

    @POST("agency/space/items/{id}/moderate")
    suspend fun moderateAgencySpaceItem(
        @Path("id") itemId: Long,
        @Body body: AgencySpaceModerateRequest,
    ): ApiEnvelope

    @POST("crm/contacts/{id}/assign")
    suspend fun assignContact(
        @Path("id") contactId: Long,
        @Body body: ContactTeamAssignRequest,
    ): ApiEnvelope

    @POST("crm/contacts/{id}/transfer")
    suspend fun transferContact(
        @Path("id") contactId: Long,
        @Body body: ContactTeamTransferRequest,
    ): ApiEnvelope

    @POST("extractions/cloud")
    suspend fun createCloudExtraction(@Body body: CloudExtractionCreateRequest): ApiEnvelope

    @GET("extractions/cloud")
    suspend fun listCloudExtractions(): ApiEnvelope

    @GET("extractions/cloud/{id}")
    suspend fun getCloudExtraction(@Path("id") jobId: Long): ApiEnvelope

    @POST("sync/push")
    suspend fun syncPush(@Body body: SyncPushRequest): ApiEnvelope

    @GET("sync")
    suspend fun syncPull(
        @Query("since") since: String? = null,
        @Query("cursor") cursor: String? = null,
        @Query("entities") entities: String = "contacts,deals,properties,reminders,activities",
    ): ApiEnvelope

    @GET("forum/bootstrap")
    suspend fun forumBootstrap(): ApiEnvelope

    @GET("forum/messages")
    suspend fun forumMessages(
        @Query("before_id") beforeId: Long? = null,
        @Query("after_id") afterId: Long? = null,
    ): ApiEnvelope

    @POST("forum/messages")
    suspend fun forumSendMessage(@Body body: ForumSendMessageRequest): ApiEnvelope

    @PATCH("forum/messages/{id}")
    suspend fun forumEditMessage(
        @Path("id") messageId: Long,
        @Body body: ForumEditMessageRequest,
    ): ApiEnvelope

    @DELETE("forum/messages/{id}")
    suspend fun forumDeleteMessage(@Path("id") messageId: Long): ApiEnvelope

    @POST("forum/messages/{id}/reactions")
    suspend fun forumSetReaction(
        @Path("id") messageId: Long,
        @Body body: ForumReactionRequest,
    ): ApiEnvelope

    @POST("forum/messages/{id}/report")
    suspend fun forumReportMessage(
        @Path("id") messageId: Long,
        @Body body: ForumReportRequest,
    ): ApiEnvelope

    @POST("forum/messages/{id}/pin")
    suspend fun forumPinMessage(
        @Path("id") messageId: Long,
        @Body body: ForumPinRequest,
    ): ApiEnvelope

    @POST("forum/read")
    suspend fun forumUpdateRead(@Body body: ForumReadRequest): ApiEnvelope

    @POST("forum/views")
    suspend fun forumRecordViews(@Body body: ForumViewsRequest): ApiEnvelope

    @GET("forum/search")
    suspend fun forumSearch(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
    ): ApiEnvelope

    @POST("forum/profile")
    suspend fun forumUpdateProfile(@Body body: ForumProfileRequest): ApiEnvelope

    @GET("forum/unread")
    suspend fun forumUnread(): ApiEnvelope

    @GET("forum/sync")
    suspend fun forumSyncChanges(
        @Query("since") since: String,
        @Query("anchor_id") anchorId: Long,
        @Query("cursor") cursor: Long = 0,
    ): ApiEnvelope
}
