package com.example.myfirebaseapp

import androidx.collection.emptyObjectList
import com.example.myfirebaseapp.models.Persona

data class MainActivityUiState(
    val id: String = "",
    val nombre: String = "",
    val apellido: String = "",
    val correo: String = "",
    val personas: List<Persona> = emptyList()
)