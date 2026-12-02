package com.example.app_academia_ulbra

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import com.example.app_academia_ulbra.dados.Preferencias
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.example.app_academia_ulbra.dados.Servidor
import com.example.app_academia_ulbra.dados.LoginRequest
import com.example.app_academia_ulbra.dados.Sessao
import com.example.app_academia_ulbra.dados.mensagemDeErro
import com.example.app_academia_ulbra.ui.theme.Espaco
import kotlinx.coroutines.launch

@Composable
fun TelaLogin(aoEntrar: () -> Unit) {
    val context = LocalContext.current
    val escopo = rememberCoroutineScope()

    var email by rememberSaveable { mutableStateOf("") }
    var senha by rememberSaveable { mutableStateOf("") }
    var carregando by rememberSaveable { mutableStateOf(false) }
    var lembrarEmail by rememberSaveable { mutableStateOf(false) }
    // só lê o DataStore uma vez, pra não apagar o que a pessoa digitou ao girar a tela
    var preferenciaLida by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (preferenciaLida) return@LaunchedEffect
        Preferencias.emailLembrado(context)?.let {
            email = it
            lembrarEmail = true
        }
        preferenciaLida = true
    }

    fun fazerLogin() {
        if (carregando) return
        carregando = true
        escopo.launch {
            try {
                val resposta = Servidor.login(LoginRequest(email.trim(), senha))
                Preferencias.lembrarEmail(context, if (lembrarEmail) email.trim() else null)
                Sessao.entrar(resposta)
                aoEntrar()
            } catch (e: Exception) {
                mostrarToast(context, mensagemDeErro(e, "Login não cadastrado."))
            } finally {
                carregando = false
            }
        }
    }

    ConteudoTela {
        Text(
            "Academia Ulbra",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Espaco.grande)
        )
        Text(
            "Faça login para acessar o sistema",
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Espaco.medio)
        )

        CampoTexto(email, { email = it }, "E-mail", "seu@email.com", KeyboardType.Email)
        CampoTexto(senha, { senha = it }, "Senha", "Sua senha", KeyboardType.Password, senha = true)

        // a linha inteira é tocável (área do tamanho do dedo), não só a caixinha
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = lembrarEmail, role = Role.Checkbox, onValueChange = { lembrarEmail = it })
        ) {
            Checkbox(checked = lembrarEmail, onCheckedChange = null)
            Text("Lembrar meu e-mail", modifier = Modifier.padding(start = Espaco.pequeno))
        }

        Button(
            onClick = { fazerLogin() },
            enabled = !carregando && email.isNotBlank() && senha.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Espaco.medio)
        ) {
            Text(if (carregando) "Entrando..." else "ENTRAR")
        }
    }
}
