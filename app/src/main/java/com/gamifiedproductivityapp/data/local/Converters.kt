package com.gamifiedproductivityapp.data.local

import androidx.room.TypeConverter
import com.gamifiedproductivityapp.data.model.Priority

class Converters {
    @TypeConverter
    fun fromPriority(priority: Priority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): Priority = Priority.valueOf(value)
}
