package com.wenes.escala.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.wenes.escala.EscalaApp
import com.wenes.escala.MainActivity
import com.wenes.escala.data.Config
import com.wenes.escala.data.Escala
import com.wenes.escala.data.Formato
import com.wenes.tema.esquemaPadrao
import java.time.LocalDate

/*
 * Dois widgets de tamanho fixo (resizeMode="none"), no estilo camadas: cartão de fora de 20 dp e, dentro dele,
 * uma peça de 12 dp com 8 dp de folga (Forma.kt). Cores do próprio app (módulo Tema-Padrao).
 *  - Quadrado 2×2: a data, "Trabalho" ou "Folga" em destaque e um detalhe.
 *  - Pequeno 2×1: só a palavra, "Trabalho" ou "Folga".
 */
abstract class EscalaWidgetBase(private val grande: Boolean) : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repositorio = (context.applicationContext as EscalaApp).repositorio
        val inicial = repositorio.atual()
        // A configuração é acompanhada ao vivo: se o widget já estiver aberto, a próxima mudança também chega nele.
        provideContent {
            val config by repositorio.config.collectAsState(initial = inicial)
            val ctx = LocalContext.current
            GlanceTheme(
                colors = ColorProviders(
                    light = esquemaPadrao(ctx, false, config.cor, config.cheia, config.fundo),
                    dark = esquemaPadrao(ctx, true, config.cor, config.cheia, config.fundo),
                ),
            ) { Camadas(config, grande) }
        }
    }
}

class EscalaWidget : EscalaWidgetBase(grande = true)

class EscalaWidgetPequeno : EscalaWidgetBase(grande = false)

class EscalaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = EscalaWidget()
}

class EscalaWidgetPequenoReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = EscalaWidgetPequeno()
}

@Composable
private fun Camadas(c: Config, grande: Boolean) {
    val hoje = LocalDate.now()
    val trabalha = c.configurado && Escala.trabalha(c, hoje)
    // Quem avisa é a cor do título: vermelho no trabalho, verde na folga.
    val corTitulo = ColorProvider(if (trabalha) Color(0xFFEF5350) else Color(0xFF66BB6A))
    val texto = GlanceTheme.colors.onSurface
    val titulo = if (trabalha) "Trabalho" else "Folga"
    val detalhe = when {
        !c.configurado -> "Abra o app"
        trabalha -> "${Formato.hora(c.entrada)}–${Formato.hora(c.saida)}"
        else -> Escala.proximoTrabalho(c, hoje.plusDays(1))?.let { "Próx. ${Formato.dia(it)}" } ?: ""
    }
    val data = Formato.dia(hoje)

    val larg = LocalSize.current.width.value
    // A escala de fonte do aparelho aumenta toda letra em sp: o cálculo de largura precisa contar com ela.
    val escalaFonte = LocalContext.current.resources.configuration.fontScale.coerceAtLeast(1f)
    // Largura do texto: widget menos a folga de fora (8 dp) e o respiro da peça (8 dp), dos dois lados.
    val disponivel = (larg - 32f).coerceAtLeast(20f)
    // Tamanho de letra para o texto caber inteiro numa linha (0,62 da letra por caractere em negrito, 0,52 no normal).
    fun cabe(t: String, max: Float, min: Float, negrito: Boolean = false) =
        (disponivel / (t.length.coerceAtLeast(1) * (if (negrito) 0.62f else 0.52f) * escalaFonte)).coerceIn(min, max)

    Box(GlanceModifier.fillMaxSize().padding(top = FOLGA_DO_TOPO)) {
        Box(
            GlanceModifier.fillMaxSize().appWidgetBackground()
                .fundo(Forma.CAMADA, GlanceTheme.colors.widgetBackground)
                .clickable(actionStartActivity<MainActivity>())
                .padding(8.dp),
        ) {
            Column(
                GlanceModifier.fillMaxSize().fundo(Forma.CANTO_12, GlanceTheme.colors.surfaceVariant).padding(horizontal = 8.dp, vertical = if (grande) 8.dp else 0.dp).padding(bottom = if (grande) 0.dp else 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (grande) {
                    Text(data, style = TextStyle(color = texto, fontSize = cabe(data, 14f, 8f).sp), maxLines = 1)
                    Spacer(GlanceModifier.height(2.dp))
                }
                Text(
                    titulo,
                    style = TextStyle(
                        color = corTitulo, fontWeight = FontWeight.Bold,
                        fontSize = cabe(titulo, if (grande) 30f else 20f, 12f, true).sp,
                    ),
                    maxLines = 1,
                )
                // O pequeno mostra só a palavra.
                if (grande && detalhe.isNotEmpty()) {
                    Spacer(GlanceModifier.height(2.dp))
                    Text(detalhe, style = TextStyle(color = texto, fontSize = cabe(detalhe, if (grande) 15f else 13f, 8f).sp), maxLines = 1)
                }
            }
        }
    }
}
