package com.example.myfirebaseapp

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFrom
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.materialIcon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfirebaseapp.ui.theme.MyFirebaseAppTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFirebaseAppTheme {
                ContentView()
            }
        }
    }
}

@Composable
fun Separador(){
    Spacer(modifier = Modifier.height(10.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentView(viewModel: MainActivityViewModel = viewModel()){
    val context = LocalContext.current
    var showAlertDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Lista de personas") },
                actions = {
                    IconButton(
                        onClick = {
                            var mensaje = ""
                            val yaExiste = viewModel.YaExiste()
                            if(yaExiste){
                                mensaje = "Esta persona ya existe"
                            } else {
                                val done = viewModel.onAddClicked()
                                if(done){
                                    mensaje = "Persona añadida"
                                } else {
                                    mensaje = "Faltan datos de persona"
                                }
                            }
                            val toast = Toast.makeText(
                                context,
                                mensaje,
                                Toast.LENGTH_SHORT
                            )
                            toast.show()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null
                        )
                    }
                    IconButton(
                        onClick = {
                            val done = viewModel.onSaveClicked()
                            var mensaje = ""
                            if(done){
                                mensaje = "Persona actualizada"
                            } else {
                                mensaje = "Faltan datos de persona"
                            }
                            val toast = Toast.makeText(
                                context,
                                mensaje,
                                Toast.LENGTH_SHORT
                            )
                            toast.show()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null
                        )
                    }
                    IconButton(
                        onClick = { showAlertDialog = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null
                        )
                    }
                    IconButton(
                        onClick = {
                            viewModel.LimpiarCampos()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val uiState by viewModel.uiState

        Column(
            modifier = Modifier.padding(innerPadding)
                .fillMaxWidth()
                .padding(10.dp)
        ){
            TextField(
                value = uiState.nombre,
                onValueChange = viewModel::onNombreChanged,
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            Separador()
            TextField(
                value = uiState.apellido,
                onValueChange = viewModel::onApellidoChanged,
                label = { Text("Apellido") },
                modifier = Modifier.fillMaxWidth()
            )
            Separador()
            TextField(
                value = uiState.correo,
                onValueChange = viewModel::onCorreoChanged,
                label = { Text("Correo") },
                modifier = Modifier.fillMaxWidth()
            )
            Separador()
            Text(
                text = "Personas agregadas",
                textAlign = TextAlign.Center,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(modifier = Modifier) {
                items(uiState.personas, key = { persona -> persona.id }){ persona ->
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .clickable{ viewModel.onPersonaSelected(persona) }
                    ) {
                        Text(
                            text = "${persona.nombre} ${persona.apellido}",
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Correo: ${persona.correo}"
                        )
                    }
                    HorizontalDivider()
                }
            }
        }
        if(showAlertDialog){
            AlertDialog(
                onDismissRequest = { showAlertDialog = false },
                confirmButton = {
                    Button(
                        onClick = {
                            var mensaje = ""
                            val done = viewModel.onDeleteClicked()
                            if(done){
                                mensaje = "Persona eliminada"
                            } else {
                                mensaje = "Seleccione una persona para eliminar"
                            }
                            val toast = Toast.makeText(
                                context,
                                mensaje,
                                Toast.LENGTH_SHORT
                            )
                            toast.show()
                            showAlertDialog = false
                        }
                    ) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showAlertDialog = false }
                    ) {
                        Text("Cancelar")
                    }
                },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null
                    )
                },
                title = { Text("¿Eliminar Persona?") },
                text = { Text("Esta acción no se puede deshacer") },
            )
        }
    }
}