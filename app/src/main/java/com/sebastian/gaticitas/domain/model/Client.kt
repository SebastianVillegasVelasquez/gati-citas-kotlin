package com.sebastian.gaticitas.domain.model

data class Client(
    val id: Long = 0,
    val name: String,
    val phone: String? = null,
)
