package com.wenes.escala.ui

// A caixa de diálogo do app e o texto de apoio dela.

import com.wenes.tema.relevoBotao
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Um botão da caixa. */
class AcaoDaCaixa(val texto: String, val habilitada: Boolean = true, val aoTocar: () -> Unit)

/**
 * Caixa de diálogo do app: cartão que sobe de baixo, título e texto centralizados e botões do mesmo tamanho.
 * Substitui o AlertDialog do Material.
 */
@Composable
fun CaixaDialogo(
    titulo: String?,
    aoFechar: () -> Unit,
    acoes: List<AcaoDaCaixa>,
    cancelar: Boolean = true,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    val escopo = rememberCoroutineScope()
    var visivel by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visivel = true }
    fun fechar() {
        visivel = false
        escopo.launch { delay(220); aoFechar() }
    }
    val veu by animateFloatAsState(if (visivel) 0.5f else 0f, tween(260), label = "veu")
    val cs = MaterialTheme.colorScheme

    Dialog(
        onDismissRequest = { fechar() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = veu))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fechar() },
            )
            AnimatedVisibility(
                visible = visivel,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(180)),
            ) {
                Surface(
                    Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(12.dp)
                        .shadow(6.dp, RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    color = cs.surfaceContainerHigh,
                ) {
                    Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (titulo != null) {
                            Text(
                                titulo, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
                                color = cs.onSurface, modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
                            )
                        }
                        Column(
                            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                            content = conteudo,
                        )
                        Row(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (cancelar) Pilula("Cancelar", cs.onSurface, Modifier.weight(1f)) { fechar() }
                            acoes.forEach { acao ->
                                Pilula(acao.texto, com.wenes.tema.textoDestaque(), Modifier.weight(1f), acao.habilitada, acao.aoTocar)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Pilula(texto: String, cor: Color, modifier: Modifier, habilitada: Boolean = true, aoTocar: () -> Unit) {
    Box(
        modifier.height(52.dp)
            .relevoBotao(RoundedCornerShape(12.dp), habilitada)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(12.dp))
            .clickable(enabled = habilitada) { aoTocar() },
        contentAlignment = Alignment.Center,
    ) {
        Text(texto, style = MaterialTheme.typography.titleMedium, color = if (habilitada) cor else cor.copy(alpha = .38f), maxLines = 1)
    }
}

/** Texto de apoio das caixas: centralizado, em cor suave. */
@Composable
fun TextoDaCaixa(texto: String) {
    Text(
        texto, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth(),
    )
}
