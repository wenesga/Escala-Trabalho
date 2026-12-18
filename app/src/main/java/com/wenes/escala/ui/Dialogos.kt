package com.wenes.escala.ui

// Caixas de escolher data, hora e férias, e a caixa do dia do calendário.

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wenes.escala.data.Config
import com.wenes.escala.data.Escala
import com.wenes.escala.data.Feriados
import com.wenes.escala.data.Formato
import com.wenes.escala.data.Periodo
import com.wenes.escala.data.Troca
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

// Calendário próprio: no topo, o mês e o ano (toque para abrir a lista de meses) e as setas para avançar e voltar.
@Composable
fun DialogoData(
    inicial: LocalDate,
    minimo: LocalDate?,
    aoOk: (LocalDate) -> Unit,
    aoFechar: () -> Unit,
) {
    var mes by remember { mutableStateOf(YearMonth.from(inicial)) }
    var escolhida by remember { mutableStateOf(inicial) }
    var listaMeses by remember { mutableStateOf(false) }
    val br = Locale("pt", "BR")
    fun nomeMes(m: Month, estilo: JavaTextStyle) = m.getDisplayName(estilo, br).replaceFirstChar { it.uppercase() }

    CaixaDialogo(null, aoFechar, listOf(AcaoDaCaixa("OK") { aoOk(escolhida) })) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { mes = if (listaMeses) mes.minusYears(1) else mes.minusMonths(1) }) {
                        Icon(Icons.Outlined.ChevronLeft, "Anterior")
                    }
                    Box(
                        Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .clickable { listaMeses = !listaMeses },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (listaMeses) "${mes.year}" else "${nomeMes(mes.month, JavaTextStyle.FULL)} ${mes.year}",
                            style = MaterialTheme.typography.titleMedium, maxLines = 1,
                        )
                    }
                    IconButton(onClick = { mes = if (listaMeses) mes.plusYears(1) else mes.plusMonths(1) }) {
                        Icon(Icons.Outlined.ChevronRight, "Próximo")
                    }
                }
                if (listaMeses) {
                    for (linha in 0 until 4) {
                        Row(Modifier.fillMaxWidth()) {
                            for (col in 0 until 3) {
                                val m = Month.of(linha * 3 + col + 1)
                                val atual = m == mes.month
                                Box(
                                    Modifier.weight(1f).height(48.dp).padding(2.dp).clip(CircleShape)
                                        .background(if (atual) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { mes = mes.withMonth(m.value); listaMeses = false },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        nomeMes(m, JavaTextStyle.SHORT),
                                        color = if (atual) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Row(Modifier.fillMaxWidth()) {
                        for (d in listOf("D", "S", "T", "Q", "Q", "S", "S")) {
                            Text(
                                d, Modifier.weight(1f), textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    val vazios = mes.atDay(1).dayOfWeek.value % 7 // domingo = 0
                    val celulas = vazios + mes.lengthOfMonth()
                    for (linha in 0 until (celulas + 6) / 7) {
                        Row(Modifier.fillMaxWidth()) {
                            for (col in 0 until 7) {
                                val dia = linha * 7 + col - vazios + 1
                                if (dia < 1 || dia > mes.lengthOfMonth()) {
                                    Spacer(Modifier.weight(1f).height(44.dp))
                                } else {
                                    val data = mes.atDay(dia)
                                    val liberado = minimo == null || data >= minimo
                                    val marcado = data == escolhida
                                    Box(
                                        Modifier.weight(1f).height(44.dp).padding(2.dp).clip(CircleShape)
                                            .background(if (marcado) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable(enabled = liberado) { escolhida = data },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            "$dia",
                                            color = when {
                                                marcado -> MaterialTheme.colorScheme.onPrimary
                                                liberado -> MaterialTheme.colorScheme.onSurface
                                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
}

@Composable
fun DialogoFerias(aoOk: (Periodo) -> Unit, aoFechar: () -> Unit) {
    var inicio by remember { mutableStateOf(LocalDate.now()) }
    var fim by remember { mutableStateOf(LocalDate.now()) }
    // 0 = escolhendo o início, 1 = escolhendo o fim.
    var escolhendo by remember { mutableStateOf<Int?>(null) }

    CaixaDialogo("Férias", aoFechar, listOf(AcaoDaCaixa("OK", fim >= inicio) { aoOk(Periodo(inicio, fim)) })) {
        Linha("Início", Formato.data(inicio)) { escolhendo = 0 }
        Divisor()
        Linha("Fim", Formato.data(fim)) { escolhendo = 1 }
    }

    when (escolhendo) {
        // O fim acompanha o início (abre no mesmo mês) e não pode ser antes dele.
        0 -> DialogoData(inicio, null, { inicio = it; fim = it; escolhendo = null }, { escolhendo = null })
        1 -> DialogoData(fim, inicio, { fim = it; escolhendo = null }, { escolhendo = null })
        else -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoHora(inicial: LocalTime, aoOk: (LocalTime) -> Unit, aoFechar: () -> Unit) {
    val estado = rememberTimePickerState(inicial.hour, inicial.minute, true)
    CaixaDialogo(null, aoFechar, listOf(AcaoDaCaixa("OK") { aoOk(LocalTime.of(estado.hour, estado.minute)) })) {
        TimePicker(estado)
    }
}

@Composable
fun DialogoDia(c: Config, dia: LocalDate, aoTrocar: (LocalDate, Troca?) -> Unit, aoFechar: () -> Unit) {
    val trabalha = Escala.trabalha(c, dia)
    val trocado = c.trocas.containsKey(dia) || Escala.compensacoes(c).containsKey(dia)
    val acoes = buildList {
        if (trocado) add(AcaoDaCaixa("Padrão") { aoTrocar(dia, null); aoFechar() })
        add(AcaoDaCaixa("Trabalho") { aoTrocar(dia, Troca.TRABALHA); aoFechar() })
        add(AcaoDaCaixa("Folga") { aoTrocar(dia, Troca.FOLGA); aoFechar() })
    }
    CaixaDialogo(Formato.dia(dia), aoFechar, acoes, cancelar = false) {
        TextoDaCaixa(
            (if (trabalha) "Trabalho" else "Folga") + (if (trocado) " (troca)" else "") +
                (if (Escala.emFerias(c, dia)) " (férias)" else "") +
                (Feriados.nome(dia)?.let { "\nFeriado: $it" } ?: ""),
        )
    }
}
