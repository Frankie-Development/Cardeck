package com.hectorzaga.tarjeterodigital.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TarjeteroDao {

    @Query("SELECT * FROM card_groups ORDER BY sortOrder ASC, createdAt ASC")
    fun observeGroups(): Flow<List<CardGroupEntity>>

    @Query("SELECT COUNT(*) FROM card_groups")
    suspend fun getGroupCount(): Int

    @Query("SELECT * FROM card_groups ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getGroupsSnapshot(): List<CardGroupEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: CardGroupEntity): Long

    @Update
    suspend fun updateGroup(group: CardGroupEntity)

    @Delete
    suspend fun deleteGroup(group: CardGroupEntity)

    @Query("SELECT * FROM business_cards ORDER BY isFavorite DESC, updatedAt DESC, createdAt DESC")
    fun observeAllCards(): Flow<List<BusinessCardEntity>>

    @Query("SELECT * FROM business_cards WHERE groupId = :groupId ORDER BY isFavorite DESC, updatedAt DESC, createdAt DESC")
    fun observeCardsByGroup(groupId: Long): Flow<List<BusinessCardEntity>>

    @Query("SELECT * FROM business_cards WHERE id = :id LIMIT 1")
    suspend fun getCardById(id: Long): BusinessCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: BusinessCardEntity): Long

    @Update
    suspend fun updateCard(card: BusinessCardEntity)

    @Delete
    suspend fun deleteCard(card: BusinessCardEntity)
}
