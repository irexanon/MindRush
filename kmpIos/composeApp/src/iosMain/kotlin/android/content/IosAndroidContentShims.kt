package android.content

import platform.Foundation.NSUserDefaults

open class Context

interface SharedPreferences {
    fun getBoolean(key: String, defValue: Boolean): Boolean
    fun getInt(key: String, defValue: Int): Int
    fun getLong(key: String, defValue: Long): Long
    fun getString(key: String, defValue: String?): String?
    fun edit(): Editor

    interface Editor {
        fun putBoolean(key: String, value: Boolean): Editor
        fun putInt(key: String, value: Int): Editor
        fun putLong(key: String, value: Long): Editor
        fun putString(key: String, value: String?): Editor
        fun remove(key: String): Editor
        fun apply()
    }
}

class IosUserDefaultsPreferences : SharedPreferences {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getBoolean(key: String, defValue: Boolean): Boolean {
        if (defaults.objectForKey(key) == null) return defValue
        return defaults.boolForKey(key)
    }

    override fun getInt(key: String, defValue: Int): Int {
        if (defaults.objectForKey(key) == null) return defValue
        return defaults.integerForKey(key).toInt()
    }

    override fun getLong(key: String, defValue: Long): Long {
        if (defaults.objectForKey(key) == null) return defValue
        return defaults.integerForKey(key)
    }

    override fun getString(key: String, defValue: String?): String? {
        return defaults.stringForKey(key) ?: defValue
    }

    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor {
            defaults.setBool(value, forKey = key)
            return this
        }

        override fun putInt(key: String, value: Int): SharedPreferences.Editor {
            defaults.setInteger(value.toLong(), forKey = key)
            return this
        }

        override fun putLong(key: String, value: Long): SharedPreferences.Editor {
            defaults.setInteger(value, forKey = key)
            return this
        }

        override fun putString(key: String, value: String?): SharedPreferences.Editor {
            if (value == null) {
                defaults.removeObjectForKey(key)
            } else {
                defaults.setObject(value, forKey = key)
            }
            return this
        }

        override fun remove(key: String): SharedPreferences.Editor {
            defaults.removeObjectForKey(key)
            return this
        }

        override fun apply() {
            defaults.synchronize()
        }
    }
}
