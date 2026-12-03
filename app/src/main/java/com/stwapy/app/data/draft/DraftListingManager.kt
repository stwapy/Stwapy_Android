package com.stwapy.app.data.draft

import android.content.Context
import android.content.SharedPreferences
import com.stwapy.app.StwapyApplication

data class ListingDraft(
    val title: String = "",
    val description: String = "",
    val price: String = "",
    val categoryId: String = "",
    val condition: String = "GOOD",
    val meetingArea: String = "",
    val district: String = "Khordha",
    val institutionId: String = "",
    val imageUris: List<String> = emptyList(),
    val savedAt: Long = System.currentTimeMillis()
)

object DraftListingManager {
    private const val PREF_NAME = "stwapy_listing_drafts"
    private const val KEY_DRAFT_TITLE = "draft_title"
    private const val KEY_DRAFT_DESC = "draft_desc"
    private const val KEY_DRAFT_PRICE = "draft_price"
    private const val KEY_DRAFT_CATEGORY = "draft_cat"
    private const val KEY_DRAFT_CONDITION = "draft_condition"
    private const val KEY_DRAFT_MEETING = "draft_meeting"
    private const val KEY_DRAFT_DISTRICT = "draft_district"
    private const val KEY_DRAFT_INSTITUTION = "draft_institution"
    private const val KEY_DRAFT_SAVED_AT = "draft_saved_at"

    private val prefs: SharedPreferences by lazy {
        StwapyApplication.instance.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveDraft(draft: ListingDraft) {
        prefs.edit()
            .putString(KEY_DRAFT_TITLE, draft.title)
            .putString(KEY_DRAFT_DESC, draft.description)
            .putString(KEY_DRAFT_PRICE, draft.price)
            .putString(KEY_DRAFT_CATEGORY, draft.categoryId)
            .putString(KEY_DRAFT_CONDITION, draft.condition)
            .putString(KEY_DRAFT_MEETING, draft.meetingArea)
            .putString(KEY_DRAFT_DISTRICT, draft.district)
            .putString(KEY_DRAFT_INSTITUTION, draft.institutionId)
            .putLong(KEY_DRAFT_SAVED_AT, System.currentTimeMillis())
            .apply()
    }

    fun getDraft(): ListingDraft? {
        val title = prefs.getString(KEY_DRAFT_TITLE, null) ?: return null
        val savedAt = prefs.getLong(KEY_DRAFT_SAVED_AT, 0L)
        
        // Expire drafts older than 7 days
        if (System.currentTimeMillis() - savedAt > 7 * 24 * 60 * 60 * 1000L) {
            clearDraft()
            return null
        }

        return ListingDraft(
            title = title,
            description = prefs.getString(KEY_DRAFT_DESC, "") ?: "",
            price = prefs.getString(KEY_DRAFT_PRICE, "") ?: "",
            categoryId = prefs.getString(KEY_DRAFT_CATEGORY, "") ?: "",
            condition = prefs.getString(KEY_DRAFT_CONDITION, "GOOD") ?: "GOOD",
            meetingArea = prefs.getString(KEY_DRAFT_MEETING, "") ?: "",
            district = prefs.getString(KEY_DRAFT_DISTRICT, "Khordha") ?: "Khordha",
            institutionId = prefs.getString(KEY_DRAFT_INSTITUTION, "") ?: "",
            savedAt = savedAt
        )
    }

    fun hasDraft(): Boolean {
        return prefs.contains(KEY_DRAFT_TITLE) && !prefs.getString(KEY_DRAFT_TITLE, "").isNullOrBlank()
    }

    fun clearDraft() {
        prefs.edit().clear().apply()
    }
}
