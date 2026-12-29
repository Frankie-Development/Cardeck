package com.hectorzaga.tarjeterodigital.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "card_groups")
data class CardGroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val iconKey: String = "work",
    val accentColorHex: String = "#14B8A6",
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
