package com.example.autocare

import android.content.Context
import android.content.SharedPreferences

/**
 * Simple SharedPreferences session manager to store currently logged-in user's UID and role.
 * role -> "user" or "mechanic"
 */
object SessionManager {
    private const val PREFS_NAME = "autocare_prefs"
    private const val KEY_UID = "key_uid"
    private const val KEY_ROLE = "key_role"

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveUser(ctx: Context, uid: String, role: String) {
        prefs(ctx).edit().putString(KEY_UID, uid).putString(KEY_ROLE, role).apply()
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().clear().apply()
    }

    fun getUserId(ctx: Context): String? = prefs(ctx).getString(KEY_UID, null)
    fun getUserRole(ctx: Context): String? = prefs(ctx).getString(KEY_ROLE, null)
    fun isLoggedIn(ctx: Context): Boolean = getUserId(ctx) != null
}