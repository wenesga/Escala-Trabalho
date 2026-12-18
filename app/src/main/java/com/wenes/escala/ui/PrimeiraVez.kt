package com.wenes.escala.ui

// Tela mostrada só na primeira vez.

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wenes.escala.data.Config
import com.wenes.escala.data.Formato

/** A primeira vez: só o essencial; o resto fica com os valores padrão e se ajusta depois. */
@Composable
fun TelaPrimeiraVez(c: Config, aoComecar: (Config) -> Unit) {
    var inicio by remember { mutableStateOf(c.inicio) }
    var trabalho by remember { mutableStateOf(c.diasTrabalho) }
    var folga by remember { mutableStateOf(c.diasFolga) }
    var entrada by remember { mutableStateOf(c.entrada) }
    var saida by remember { mutableStateOf(c.saida) }
    var campo by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Escala", style = MaterialTheme.typography.headlineSmall)
        Cartao {
            Linha("Primeiro dia de trabalho", Formato.data(inicio)) { campo = "inicio" }
            Divisor()
            Contador("Dias trabalhando", trabalho) { trabalho = it }
            Divisor()
            Contador("Dias de folga", folga) { folga = it }
            Divisor()
            Linha("Entrada", Formato.hora(entrada)) { campo = "entrada" }
            Divisor()
            Linha("Saída", Formato.hora(saida)) { campo = "saida" }
        }
        Botao("Começar", Modifier.fillMaxWidth()) {
            aoComecar(c.copy(inicio = inicio, diasTrabalho = trabalho, diasFolga = folga, entrada = entrada, saida = saida))
        }
    }
    when (campo) {
        "inicio" -> DialogoData(inicio, null, { inicio = it; campo = null }, { campo = null })
        "entrada" -> DialogoHora(entrada, { entrada = it; campo = null }, { campo = null })
        "saida" -> DialogoHora(saida, { saida = it; campo = null }, { campo = null })
    }
}
