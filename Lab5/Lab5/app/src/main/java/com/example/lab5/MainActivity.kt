package com.example.lab5

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.lab5.ui.theme.Lab5Theme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Lab5Theme {
                val fotografias = remember { mutableStateListOf<Fotografia>() }
                PhotoGridApp(fotografias)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun PhotoGridApp(fotografias: MutableList<Fotografia>) {

    // Launcher para seleccionar imagen
    val pickMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            val nombreFoto = "Foto ${fotografias.size + 1}"
            fotografias.add(Fotografia(uri, nombreFoto))
        }
    }

    //Se mueve ara aca para manejar mejor lo del topBar
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Fotos") })
        },
        floatingActionButton = {
            BotonAgregarFoto {
                pickMediaLauncher.launch(
                    androidx.activity.result.PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }
        }
    ) { innerPadding ->
        GridFotos(fotografias = fotografias, modifier = Modifier.padding(innerPadding))
    }
}

//Componente del botón
@Composable
fun BotonAgregarFoto(onClick: () -> Unit) {
    FloatingActionButton(onClick = onClick) {
        Text("+")
    }
}

@Composable
fun GridFotos(fotografias: List<Fotografia>, modifier: Modifier = Modifier) {
    if (fotografias.isNotEmpty()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2), //Se piden 2 columnas
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(fotografias) { foto ->
                TarjetaFoto(foto = foto)
            }
        }
    }
}

@Composable
fun TarjetaFoto(foto: Fotografia) {
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
        Column {
            AsyncImage(
                model = foto.uri,
                //Muestra el nombre de la foto
                contentDescription = foto.nombre,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentScale = ContentScale.Crop
            )
            Text(
                text = foto.nombre,
                modifier = Modifier.padding(12.dp),
                fontSize = 14.sp,

            )
        }
    }
}
