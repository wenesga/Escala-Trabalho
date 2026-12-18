package com.wenes.escala.ui

// Peças de tela do app (cartão, linhas, botão, seletor), no mesmo desenho dos outros apps do Wenes.

import com.wenes.tema.relevoBotao
import com.wenes.tema.relevoCartao
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/** Cartão neutro: as linhas do mesmo assunto vão num cartão só, separadas por [Divisor]. */
@Composable
fun Cartao(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier.fillMaxWidth().relevoCartao(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        elevation = CardDefaults.cardElevation(0.dp),
        content = conteudo,
    )
}

@Composable
fun Divisor() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

@Composable
fun Linha(titulo: String, valor: String, aoClicar: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = aoClicar).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(titulo, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Text(valor, style = MaterialTheme.typography.titleMedium, color = com.wenes.tema.textoDestaque())
    }
}

@Composable
fun Interruptor(titulo: String, ligado: Boolean, aoMudar: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Switch(checked = ligado, onCheckedChange = aoMudar)
    }
}

/** Número com menos e mais, sempre entre [minimo] e [maximo]. */
@Composable
fun Contador(
    titulo: String,
    valor: Int,
    minimo: Int = 1,
    maximo: Int = 14,
    passo: Int = 1,
    aoMudar: (Int) -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = { if (valor > minimo) aoMudar(valor - passo) }) { Icon(Icons.Outlined.Remove, "Menos") }
        Text("$valor", style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = { if (valor < maximo) aoMudar(valor + passo) }) { Icon(Icons.Outlined.Add, "Mais") }
    }
}

/** Botão de cantos suaves: cheio na ação principal, [suave] (tom claro) nas outras. */
@Composable
fun Botao(
    texto: String,
    modifier: Modifier = Modifier,
    suave: Boolean = false,
    aoTocar: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val forma = RoundedCornerShape(12.dp)
    if (suave) {
        val escuro = cs.background.luminance() < 0.5f
        FilledTonalButton(
            onClick = aoTocar, modifier = modifier.height(48.dp).relevoBotao(forma), shape = forma,
            border = if (escuro) BorderStroke(1.dp, cs.onPrimaryContainer.copy(alpha = .35f)) else null,
        ) { Text(texto, maxLines = 1) }
    } else {
        Button(onClick = aoTocar, modifier = modifier.height(48.dp).relevoBotao(forma), shape = forma) { Text(texto, maxLines = 1) }
    }
}

/** Seletor de uma opção: faixa neutra, e a escolhida preenchida com a cor de destaque. */
@Composable
fun <T> Segmentado(opcoes: List<Pair<T, String>>, selecionado: T, aoEscolher: (T) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surfaceContainerLowest)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        opcoes.forEach { (valor, nome) ->
            val sel = valor == selecionado
            val fundo by animateColorAsState(if (sel) cs.primary else Color.Transparent, label = "segmento")
            Box(
                Modifier.weight(1f)
                    .relevoBotao(RoundedCornerShape(8.dp), sel)
                    .clip(RoundedCornerShape(8.dp))
                    .background(fundo)
                    .clickable { aoEscolher(valor) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    nome, maxLines = 1, softWrap = false,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (sel) cs.onPrimary else cs.onSurfaceVariant,
                )
            }
        }
    }
}
