package com.stwapy.app

import android.app.Application
import android.content.Context
import android.content.SharedPreferences

class StwapyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = getSharedPreferences("stwapy_prefs", Context.MODE_PRIVATE)
    }

    companion object {
        lateinit var instance: StwapyApplication
            private set

        lateinit var prefs: SharedPreferences
            private set

        var authToken: String?
            get() = prefs.getString("auth_token", null)
            set(value) {
                prefs.edit().putString("auth_token", value).apply()
            }

        var currentUserId: String?
            get() = prefs.getString("user_id", null)
            set(value) {
                prefs.edit().putString("user_id", value).apply()
            }

        var userFullName: String?
            get() = prefs.getString("user_fullname", null)
            set(value) {
                prefs.edit().putString("user_fullname", value).apply()
            }

        var userEmail: String?
            get() = prefs.getString("user_email", null)
            set(value) {
                prefs.edit().putString("user_email", value).apply()
            }

        var userAvatarUrl: String?
            get() = prefs.getString("user_avatar", null)
            set(value) {
                prefs.edit().putString("user_avatar", value).apply()
            }

        var customBaseUrl: String?
            get() = prefs.getString("custom_base_url", null)
            set(value) {
                prefs.edit().putString("custom_base_url", value).apply()
            }

        var isOfflineMode: Boolean
            get() = prefs.getBoolean("is_offline_mode", false)
            set(value) {
                prefs.edit().putBoolean("is_offline_mode", value).apply()
            }

        var isProfileComplete: Boolean
            get() = prefs.getBoolean("is_profile_complete", false)
            set(value) {
                prefs.edit().putBoolean("is_profile_complete", value).apply()
            }

        var userPhone: String?
            get() = prefs.getString("user_phone", null)
            set(value) {
                prefs.edit().putString("user_phone", value).apply()
            }

        var userAltPhone: String?
            get() = prefs.getString("user_alt_phone", null)
            set(value) {
                prefs.edit().putString("user_alt_phone", value).apply()
            }

        var userAddress: String?
            get() = prefs.getString("user_address", null)
            set(value) {
                prefs.edit().putString("user_address", value).apply()
            }

        var userCollegeName: String?
            get() = prefs.getString("user_college_name", null)
            set(value) {
                prefs.edit().putString("user_college_name", value).apply()
            }

        var userCollegeIdNumber: String?
            get() = prefs.getString("user_college_id_num", null)
            set(value) {
                prefs.edit().putString("user_college_id_num", value).apply()
            }

        var userIdCardImageUrl: String?
            get() = prefs.getString("user_id_card_img", null)
            set(value) {
                prefs.edit().putString("user_id_card_img", value).apply()
            }

        var isStudentSeller: Boolean
            get() = prefs.getBoolean("is_student_seller", false)
            set(value) {
                prefs.edit().putBoolean("is_student_seller", value).apply()
            }

        var userAccountType: String?
            get() = prefs.getString("user_account_type", if (isStudentSeller) "INSTITUTE_STUDENT" else "NORMAL_USER")
            set(value) {
                prefs.edit().putString("user_account_type", value).apply()
            }

        var verificationStatus: String?
            get() = prefs.getString("verification_status", if (isStudentSeller || !userCollegeIdNumber.isNullOrEmpty()) "VERIFIED" else "PENDING")
            set(value) {
                prefs.edit().putString("verification_status", value).apply()
            }

        val isAllowedToSell: Boolean
            get() = isStudentSeller ||
                    userAccountType == "INSTITUTE_STUDENT" ||
                    verificationStatus == "VERIFIED" ||
                    !userCollegeIdNumber.isNullOrEmpty()

        fun clearSession() {
            prefs.edit()
                .remove("auth_token")
                .remove("user_id")
                .remove("user_fullname")
                .remove("user_email")
                .remove("user_avatar")
                .remove("user_phone")
                .remove("user_alt_phone")
                .remove("user_address")
                .remove("user_college_name")
                .remove("user_college_id_num")
                .remove("user_id_card_img")
                .remove("is_student_seller")
                .remove("is_profile_complete")
                .remove("user_account_type")
                .remove("verification_status")
                .apply()
        }
    }
}
