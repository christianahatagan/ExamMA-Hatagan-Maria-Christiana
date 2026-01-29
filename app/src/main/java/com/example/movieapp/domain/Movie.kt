package com.example.movieapp.domain

data class Movie(
    val id: Int?,
    val name: String,
    val category: String,
    val imageUrl: String,
    val link: String,
    val desc: String
)