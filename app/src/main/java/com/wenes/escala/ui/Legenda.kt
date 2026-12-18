package com.wenes.escala.ui

// Legenda das cores do calendário e lista dos feriados do mês.

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.wenes.escala.data.CorDestaque
import com.wenes.escala.data.Feriados
import com.wenes.escala.data.Troca
import java.time.YearMonth

@Composable
fun Legenda(cor: CorDestaque) {
    val cores = MaterialTheme.colorScheme
    @Composable
    fun item(nome: String, marca: @Composable () -> Unit) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            marca()
            Text(nome, style = MaterialTheme.typography.labelMedium, color = cores.onSurfaceVariant)
        }
    }
    val centro = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = centro) {
            item("Trabalho") { Box(Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(cores.primary)) }
            item("Extra") { Box(Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(corDoExtra(cor))) }
            item("Troca") { Box(Modifier.size(7.dp).clip(CircleShape).background(corDoExtra(cor))) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = centro) {
            item("Férias") {
                Box(
                    Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(
                        androidx.compose.ui.graphics.lerp(cores.surfaceContainerHigh, cores.tertiary, 0.35f),
                    ),
                )
            }
            item("Feriado") {
                Box(
                    Modifier.size(width = 14.dp, height = 3.dp).clip(RoundedCornerShape(2.dp))
                        .background(corDoFeriado(cor)),
                )
            }
        }
    }
}

@Composable
fun ListaFeriados(mes: YearMonth) {
    val feriados = Feriados.doMes(mes)
    if (feriados.isEmpty()) return
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        feriados.forEach { (dia, nome) ->
            Text(
                "%02d/%02d · %s".format(dia.dayOfMonth, dia.monthValue, nome),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
