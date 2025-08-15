package org.riezki.record.core.data.local.mapping

import androidx.room.TypeConverter
import com.google.gson.Gson
import org.riezki.record.core.data.local.entity.ListLayoutEntity

/**
 * @author riezky maisyar
 */

class ContentCmsTypeConverter {
    @TypeConverter
    fun toJson(value: ListLayoutEntity) : String {
        val gson = Gson()
        return gson.toJson(value)
    }

    @TypeConverter
    fun fromJson(value: String) : ListLayoutEntity {
        val gson = Gson()
        return gson.fromJson(value, ListLayoutEntity::class.java)
    }
}