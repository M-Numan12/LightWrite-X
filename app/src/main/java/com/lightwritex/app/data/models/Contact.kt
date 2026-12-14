package com.lightwritex.app.data.models

data class Contact(
    val id: Long = 0L,
    val name: String,
    val phone: String,
    val isVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
