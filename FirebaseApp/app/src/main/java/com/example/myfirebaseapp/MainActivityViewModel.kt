package com.example.myfirebaseapp

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.myfirebaseapp.models.Persona
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.getValue
import java.util.UUID
import kotlin.uuid.Uuid

class MainActivityViewModel : ViewModel() {
    var uiState = mutableStateOf(MainActivityUiState())
        private set

    val firebaseDatabase: FirebaseDatabase = FirebaseDatabase.getInstance()
    val databaseReference: DatabaseReference = firebaseDatabase.getReference()

    fun onNombreChanged(newValue: String){
        uiState.value = uiState.value.copy(nombre = newValue)
    }

    fun onApellidoChanged(newValue: String){
        uiState.value = uiState.value.copy(apellido = newValue)
    }

    fun onCorreoChanged(newValue: String){
        uiState.value = uiState.value.copy(correo = newValue)
    }

    fun fetchPersonas(){
        databaseReference.child("Personas").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val listaPersonas = mutableListOf<Persona>()
                for (objSnapshot in snapshot.children){
                    val persona = objSnapshot.getValue(Persona::class.java)
                    if(persona != null){
                        listaPersonas.add(persona)
                    }
                }
                uiState.value = uiState.value.copy(personas = listaPersonas)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.i("Alerta", "No se pudo consultar la base de datos")
            }
        })
    }

    private fun ValidarDatos(currentState: MainActivityUiState): Boolean{
        if(currentState.nombre.isNullOrEmpty()){
            return false
        }

        if(currentState.apellido.isNullOrEmpty()){
            return false
        }

        if(currentState.correo.isNullOrEmpty()){
            return false
        }

        return true
    }

    fun YaExiste(): Boolean{
        return uiState.value.id.isNotBlank()
    }

    fun LimpiarCampos(){
        uiState.value = uiState.value.copy(
            id = "",
            nombre = "",
            apellido = "",
            correo = ""
        )
    }

    init {
        fetchPersonas()
    }

    fun onAddClicked(): Boolean{
        val currentState = uiState.value
        if(ValidarDatos(currentState)){
            val persona = Persona(UUID.randomUUID().toString(), currentState.nombre, currentState.apellido, currentState.correo)
            databaseReference.child("Personas").child(persona.id).setValue(persona)

            LimpiarCampos()
            return true
        } else{
            return false
        }
    }

    fun onPersonaSelected(persona: Persona){
        uiState.value = uiState.value.copy(
            id = persona.id,
            nombre = persona.nombre,
            apellido = persona.apellido,
            correo = persona.correo
        )
    }

    fun onSaveClicked(): Boolean{
        val currentState = uiState.value
        if(currentState.id.isNotBlank() && ValidarDatos(currentState)){
            val personaEditada = Persona(
                id = currentState.id,
                nombre = currentState.nombre,
                apellido = currentState.apellido,
                correo = currentState.correo
            )

            databaseReference.child("Personas").child(currentState.id).setValue(personaEditada)

            LimpiarCampos()
            return true
        } else {
            return false
        }
    }

    fun onDeleteClicked(): Boolean{
        val currentState = uiState.value
        if(currentState.id.isNullOrEmpty()){
            return false
        }

        databaseReference.child("Personas").child(currentState.id).removeValue()
        LimpiarCampos()
        return true
    }
}