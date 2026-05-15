package com.sukajee.blindly.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "windows")
data class WindowEntity(
    @PrimaryKey val id: String,
    val roomId: String,
    val parentWindowId: String?,
    val label: String,
    val windowType: String,
    val mountType: String,
    val blindType: String,
    val status: String,
    val sortOrder: Int,

    val topWidthSixteenths: Int?,
    val middleWidthSixteenths: Int?,
    val bottomWidthSixteenths: Int?,

    val leftHeightSixteenths: Int?,
    val centerHeightSixteenths: Int?,
    val rightHeightSixteenths: Int?,

    val depthSixteenths: Int?
)