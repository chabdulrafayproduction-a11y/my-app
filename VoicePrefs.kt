package com.roshni.recorder

import android.content.Context

object VoicePrefs {
    private const val FILE = "roshni_settings"
    private const val URDU = "voice_urdu"
    fun isUrdu(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(URDU, false)
    fun setUrdu(context: Context, value: Boolean) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(URDU, value).apply()
    }
}
