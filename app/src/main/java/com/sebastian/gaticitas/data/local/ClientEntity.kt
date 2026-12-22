package com.sebastian.gaticitas.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String?,
)
