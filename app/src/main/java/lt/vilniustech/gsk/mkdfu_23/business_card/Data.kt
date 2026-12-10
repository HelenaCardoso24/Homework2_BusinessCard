package lt.vilniustech.gsk.mkdfu_23.business_card

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import lt.vilniustech.gsk.mkdfu_23.business_card.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

enum class Kind { CV, PORTFOLIO }

data class Entry(val id: Long, val kind: Kind, val title: String, val description: String, val imageUrl: String = "")

private val Context.store by preferencesDataStore("business_card")
private val KEY = stringPreferencesKey("entries")

/** Entries are persisted as one JSON string in Preferences DataStore. */
class Repo(private val ctx: Context) {
    // Demo images: replace with URLs of your own publicly hosted images.
    private val seed get() = listOf(
        Entry(1, Kind.CV, ctx.getString(R.string.seed_cv1_t), ctx.getString(R.string.seed_cv1_d)),
        Entry(2, Kind.CV, ctx.getString(R.string.seed_cv2_t), ctx.getString(R.string.seed_cv2_d)),
        Entry(3, Kind.PORTFOLIO, ctx.getString(R.string.seed_p1_t), ctx.getString(R.string.seed_p1_d), "https://picsum.photos/id/10/600/400"),
        Entry(4, Kind.PORTFOLIO, ctx.getString(R.string.seed_p2_t), ctx.getString(R.string.seed_p2_d), "https://picsum.photos/id/20/600/400"),
    )

    val entries: Flow<List<Entry>> = ctx.store.data.map { it[KEY]?.let(::decode) ?: seed }

    suspend fun add(e: Entry) = ctx.store.edit { p -> p[KEY] = encode((p[KEY]?.let(::decode) ?: seed) + e) }
    suspend fun delete(id: Long) = ctx.store.edit { p -> p[KEY] = encode((p[KEY]?.let(::decode) ?: seed).filter { it.id != id }) }

    private fun encode(l: List<Entry>) = JSONArray().apply {
        l.forEach { put(JSONObject().put("id", it.id).put("k", it.kind.name).put("t", it.title).put("d", it.description).put("u", it.imageUrl)) }
    }.toString()

    private fun decode(s: String): List<Entry> = JSONArray(s).let { a ->
        (0 until a.length()).map { a.getJSONObject(it).let { o ->
            Entry(o.getLong("id"), Kind.valueOf(o.getString("k")), o.getString("t"), o.getString("d"), o.optString("u"))
        } }
    }
}
