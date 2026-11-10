package ir.divarfiling.mobile.feature.team

import ir.divarfiling.mobile.core.network.AgencySpaceItemDto

/**
 * Client hints for agency-space moderation. The Django API always rechecks
 * membership, record visibility and state before any write.
 */
internal fun canSelectAgencySpaceForModeration(item: AgencySpaceItemDto): Boolean =
    item.canModerate || item.canRestore

internal fun canApplyAgencySpaceModeration(item: AgencySpaceItemDto, action: String): Boolean =
    when (action) {
        "hide" -> item.canModerate
        "restore" -> item.canRestore
        else -> false
    }
