package com.example.app_academia_ulbra

import android.content.ActivityNotFoundException
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.app_academia_ulbra.ui.theme.Espaco
import com.example.app_academia_ulbra.ui.theme.VermelhoPerigo
import java.io.File

// a foto fica num arquivo dentro do app, um por aluno (não vai para o servidor)
private fun arquivoFoto(context: Context, alunoId: Int) = File(context.filesDir, "foto_perfil_$alunoId.jpg")

private fun lerFoto(context: Context, alunoId: Int): Bitmap? =
    arquivoFoto(context, alunoId).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.path) }

private fun salvarFoto(context: Context, alunoId: Int, foto: Bitmap) {
    arquivoFoto(context, alunoId).outputStream().use { foto.compress(Bitmap.CompressFormat.JPEG, 90, it) }
}

// foto redonda do aluno com os botões de tirar/trocar e remover
@Composable
fun FotoPerfil(alunoId: Int) {
    val context = LocalContext.current
    // muda a cada foto nova ou removida, pra reler o arquivo
    var versao by rememberSaveable { mutableIntStateOf(0) }
    val foto = remember(versao) { lerFoto(context, alunoId) }
    var confirmarRemocao by remember { mutableStateOf(false) }

    // abre a câmera do celular e devolve a foto tirada (ou null se a pessoa cancelar)
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            salvarFoto(context, alunoId, bitmap)
            versao++
            mostrarToast(context, "Foto de perfil salva!")
        }
    }

    fun abrirCamera() {
        try {
            camera.launch(null)
        } catch (e: ActivityNotFoundException) {
            mostrarToast(context, "Não encontramos um app de câmera neste celular.")
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Espaco.pequeno),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
        ) {
            if (foto != null) {
                Image(
                    bitmap = foto.asImageBitmap(),
                    contentDescription = "Sua foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(120.dp)
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Sem foto de perfil",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(72.dp)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Espaco.pequeno)) {
            OutlinedButton(onClick = { abrirCamera() }) {
                Text(if (foto == null) "Tirar foto de perfil" else "Trocar foto")
            }
            if (foto != null) {
                TextButton(onClick = { confirmarRemocao = true }) {
                    Text("Remover foto", color = VermelhoPerigo)
                }
            }
        }
    }

    if (confirmarRemocao) {
        DialogoConfirmacao(
            titulo = "Remover foto?",
            mensagem = "Sua foto de perfil vai ser apagada deste celular.",
            textoConfirmar = "Remover",
            perigo = true,
            aoConfirmar = {
                confirmarRemocao = false
                arquivoFoto(context, alunoId).delete()
                versao++
                mostrarToast(context, "Foto removida.")
            },
            aoCancelar = { confirmarRemocao = false }
        )
    }
}
