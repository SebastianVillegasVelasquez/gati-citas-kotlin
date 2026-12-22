package com.sebastian.gaticitas.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Update

@Dao
interface ClientDao {
    @Insert
    suspend fun insert(client: ClientEntity): Long

    @Update
    suspend fun update(client: ClientEntity)
}
