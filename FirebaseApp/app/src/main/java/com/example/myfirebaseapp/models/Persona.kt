package com.example.myfirebaseapp.models

class Persona (
    var id: String = "",
    var nombre: String = "",
    var apellido: String = "",
    var correo: String = ""
){
    override fun toString(): String {
        return "Persona: $nombre $apellido, correo: $correo"
    }
}