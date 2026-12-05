package org.fossify.contacts.helpers

import android.content.Context
import android.graphics.Bitmap
import com.google.gson.ExclusionStrategy
import com.google.gson.FieldAttributes
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.models.contacts.Contact
import org.fossify.contacts.BuildConfig
import java.io.File

/**
 * The contacts shown at the last start, so the next start shows the list right away; reading all contacts takes a
 * moment on a slow keypad phone, the fresh list replaces them shortly after. The file is read in the background as
 * soon as the app starts, the main screen only takes the result. Photos aren't stored, the list rows have none.
 */
object ContactsCache {
    // a new version may store the contacts differently, it starts with a fresh file
    private val FILE_NAME = "dumberkit_contacts_${BuildConfig.VERSION_CODE}.json"

    class Cached(val contacts: ArrayList<Contact>, val visibleSources: List<String>)

    private val gson = GsonBuilder().setExclusionStrategies(object : ExclusionStrategy {
        override fun shouldSkipClass(clazz: Class<*>) = Bitmap::class.java.isAssignableFrom(clazz)
        override fun shouldSkipField(field: FieldAttributes) = false
    }).create()

    private val lock = Any()
    private var preloaded: Cached? = null
    private var loaded = false

    fun preload(context: Context) {
        val appContext = context.applicationContext
        ensureBackgroundThread { load(appContext) }
    }

    /** The cached list once per process (at the first start of the main screen), null when there is none yet. */
    fun take(context: Context): Cached? = synchronized(lock) {
        load(context).also { preloaded = null }
    }

    fun save(context: Context, contacts: List<Contact>, visibleSources: List<String>) {
        val appContext = context.applicationContext
        ensureBackgroundThread {
            try {
                val root = JsonObject()
                root.add("sources", JsonArray().apply { visibleSources.forEach { add(it) } })
                root.add("contacts", gson.toJsonTree(contacts.toTypedArray()))
                file(appContext).writeText(gson.toJson(root))
            } catch (ignored: Throwable) {
            }
        }
    }

    private fun load(context: Context): Cached? = synchronized(lock) {
        if (!loaded) {
            loaded = true
            preloaded = try {
                val root = JsonParser.parseString(file(context).readText()).asJsonObject
                val contacts = gson.fromJson(root.get("contacts"), Array<Contact>::class.java)
                val sources = root.getAsJsonArray("sources").map { it.asString }
                Cached(arrayListOf(*contacts), sources)
            } catch (ignored: Throwable) {
                null
            }
        }
        preloaded
    }

    private fun file(context: Context) = File(context.cacheDir, FILE_NAME)
}
