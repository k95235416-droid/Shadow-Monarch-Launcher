package com.shadowmonarch.launcher.data.profile

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val nickname: String,
    val isSelected: Boolean = false
)
