package com.wenes.escala.ui

// A folha de Ajustes e as páginas dela.

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BeachAccess
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.wenes.escala.data.Config
import com.wenes.escala.data.CorDestaque
import com.wenes.escala.data.Formato
import com.wenes.escala.data.FundoEscuro
import com.wenes.escala.data.TemaApp
import kotlinx.coroutines.delay

/** As páginas de Ajustes, como no Ciclo Treino: uma lista de categorias, cada uma abre a sua página. */
private enum class Pagina(val titulo: String, val icone: ImageVector) {
    ESCALA("Escala", Icons.Outlined.EventRepeat),
    HORARIO("Horário", Icons.Outlined.Schedule),
    ALARME("Alarme", Icons.Outlined.Alarm),
    FERIAS("Férias", Icons.Outlined.BeachAccess),
    AGENDA("Google Agenda", Icons.Outlined.EditCalendar),
    APARENCIA("Aparência", Icons.Outlined.Palette),
}

private fun resumo(pagina: Pagina, c: Config): String = when (pagina) {
    Pagina.ESCALA -> "Trabalha ${c.diasTrabalho}, folga ${c.diasFolga} · desde ${Formato.data(c.inicio)}"
    Pagina.HORARIO -> Formato.horario(c)
    Pagina.ALARME -> listOf(
        if (c.alarmeAtivo) "Entrada ${Formato.hora(c.alarme)}" else "Entrada desligada",
        if (c.alarmeSaida) "saída ${c.minutosAntesSaida} min antes" else "saída desligada",
    ).joinToString(" · ")
    Pagina.FERIAS -> when (c.ferias.size) {
        0 -> "Nenhuma"
        1 -> Formato.periodo(c.ferias.first())
        else -> "${c.ferias.size} períodos"
    }
    Pagina.AGENDA -> if (c.agenda) "Ligado · ${c.titulo}" else "Desligado"
    Pagina.APARENCIA -> "${c.cor.rotulo} · ${c.tema.rotulo}"
}

/**
 * Ajustes como uma folha que sobe de baixo para cima e some arrastando para baixo. Dentro dela, a lista de
 * categorias; cada uma abre a sua página curta, então não há uma tela comprida para rolar.
 * As mudanças valem na hora, sem botão Salvar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolhaAjustes(
    c: Config,
    aoMudar: ((Config) -> Config) -> Unit,
    pedirNotificacao: () -> Unit,
    pedirAgenda: () -> Unit,
    aoFechar: () -> Unit,
) {
    val estado = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // A folha tem a cor do fundo do calendário, mais clara que a tela, senão se mistura com ela.
    ModalBottomSheet(
        onDismissRequest = aoFechar,
        sheetState = estado,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        ConteudoAjustes(c, aoMudar, pedirNotificacao, pedirAgenda, aoFechar)
    }
}

@Composable
private fun ConteudoAjustes(
    c: Config,
    aoMudar: ((Config) -> Config) -> Unit,
    pedirNotificacao: () -> Unit,
    pedirAgenda: () -> Unit,
    aoVoltar: () -> Unit,
) {
    var nome by rememberSaveable { mutableStateOf<String?>(null) }
    val pagina = nome?.let { Pagina.valueOf(it) }
    // Dentro de uma página, voltar leva à lista de categorias; na lista, fecha a folha.
    BackHandler(enabled = pagina != null) { nome = null }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (pagina != null) {
                IconButton(onClick = { nome = null }) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Voltar") }
            }
            Text(pagina?.titulo ?: "Ajustes", style = MaterialTheme.typography.headlineSmall)
        }
        when (pagina) {
            null -> Categorias(c) { nome = it.name }
            Pagina.ESCALA -> PaginaEscala(c, aoMudar)
            Pagina.HORARIO -> PaginaHorario(c, aoMudar)
            Pagina.ALARME -> PaginaAlarme(c, aoMudar, pedirNotificacao)
            Pagina.FERIAS -> PaginaFerias(c, aoMudar)
            Pagina.AGENDA -> PaginaAgenda(c, aoMudar, pedirAgenda)
            Pagina.APARENCIA -> PaginaAparencia(c, aoMudar)
        }
    }
}

@Composable
private fun Categorias(c: Config, aoAbrir: (Pagina) -> Unit) {
    Cartao {
        Pagina.entries.forEachIndexed { i, pagina ->
            if (i > 0) Divisor()
            ListItem(
                modifier = Modifier.clickable { aoAbrir(pagina) },
                headlineContent = { Text(pagina.titulo) },
                supportingContent = { Text(resumo(pagina, c)) },
                leadingContent = { Icon(pagina.icone, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
        }
    }
}

@Composable
private fun PaginaEscala(c: Config, aoMudar: ((Config) -> Config) -> Unit) {
    var data by remember { mutableStateOf(false) }
    Cartao {
        Linha("Primeiro dia de trabalho", Formato.data(c.inicio)) { data = true }
        Divisor()
        Contador("Dias trabalhando", c.diasTrabalho) { v -> aoMudar { it.copy(diasTrabalho = v) } }
        Divisor()
        Contador("Dias de folga", c.diasFolga) { v -> aoMudar { it.copy(diasFolga = v) } }
        Divisor()
        Interruptor("Compensar troca", c.compensarTroca) { v -> aoMudar { it.copy(compensarTroca = v) } }
    }
    if (data) DialogoData(c.inicio, null, { d -> aoMudar { it.copy(inicio = d) }; data = false }, { data = false })
}

@Composable
private fun PaginaHorario(c: Config, aoMudar: ((Config) -> Config) -> Unit) {
    var campo by remember { mutableStateOf<String?>(null) }
    Cartao {
        Linha("Entrada", Formato.hora(c.entrada)) { campo = "entrada" }
        Divisor()
        Linha("Saída", Formato.hora(c.saida)) { campo = "saida" }
    }
    when (campo) {
        "entrada" -> DialogoHora(c.entrada, { h -> aoMudar { it.copy(entrada = h) }; campo = null }, { campo = null })
        "saida" -> DialogoHora(c.saida, { h -> aoMudar { it.copy(saida = h) }; campo = null }, { campo = null })
    }
}

@Composable
private fun PaginaAlarme(c: Config, aoMudar: ((Config) -> Config) -> Unit, pedirNotificacao: () -> Unit) {
    var hora by remember { mutableStateOf(false) }
    Cartao {
        Interruptor("Alarme", c.alarmeAtivo) { v ->
            aoMudar { it.copy(alarmeAtivo = v) }
            if (v) pedirNotificacao()
        }
        if (c.alarmeAtivo) {
            Divisor()
            Linha("Hora do alarme", Formato.hora(c.alarme)) { hora = true }
        }
        Divisor()
        Interruptor("Alarme de saída", c.alarmeSaida) { v -> aoMudar { it.copy(alarmeSaida = v) } }
        if (c.alarmeSaida) {
            Divisor()
            Contador("Minutos antes da saída", c.minutosAntesSaida, minimo = 0, maximo = 120, passo = 5) { v ->
                aoMudar { it.copy(minutosAntesSaida = v) }
            }
        }
    }
    AlarmeGarantido()
    if (hora) DialogoHora(c.alarme, { h -> aoMudar { it.copy(alarme = h) }; hora = false }, { hora = false })
}

@Composable
private fun PaginaFerias(c: Config, aoMudar: ((Config) -> Config) -> Unit) {
    var adicionando by remember { mutableStateOf(false) }
    Cartao {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Períodos", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Botao("Adicionar", suave = true) { adicionando = true }
            }
            if (c.ferias.isEmpty()) {
                Text(
                    "Nenhuma férias cadastrada.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            c.ferias.forEach { periodo ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Formato.periodo(periodo), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    IconButton(onClick = { aoMudar { it.copy(ferias = it.ferias - periodo) } }) {
                        Icon(Icons.Outlined.Close, "Remover")
                    }
                }
            }
        }
    }
    if (adicionando) {
        DialogoFerias(
            aoOk = { periodo ->
                aoMudar { it.copy(ferias = (it.ferias + periodo).distinct().sortedBy { p -> p.inicio }) }
                adicionando = false
            },
            aoFechar = { adicionando = false },
        )
    }
}

@Composable
private fun PaginaAgenda(c: Config, aoMudar: ((Config) -> Config) -> Unit, pedirAgenda: () -> Unit) {
    Cartao {
        Interruptor("Google Agenda", c.agenda) { v ->
            aoMudar { it.copy(agenda = v) }
            if (v) pedirAgenda()
        }
    }
    if (c.agenda) {
        CampoTexto("Título", c.titulo, umaLinha = true) { t -> aoMudar { it.copy(titulo = t) } }
        CampoTexto("Descrição", c.detalhe, umaLinha = false) { t -> aoMudar { it.copy(detalhe = t) } }
        CampoTexto("Local", c.local, umaLinha = false) { t -> aoMudar { it.copy(local = t) } }
    }
}

@Composable
private fun PaginaAparencia(c: Config, aoMudar: ((Config) -> Config) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val escuro = temaEscuro(c.tema)
    val ctx = androidx.compose.ui.platform.LocalContext.current
    Cartao {
        Column {
            Bloco("Tema") {
                Segmentado(TemaApp.entries.map { m -> m to m.rotulo }, c.tema) { v -> aoMudar { it.copy(tema = v) } }
            }
            if (escuro) {
                HorizontalDivider(color = cs.outlineVariant)
                Bloco("Escuro · ${c.fundo.rotulo}") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        FundoEscuro.entries.forEach { fd ->
                            val sel = c.fundo == fd
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(com.wenes.tema.amostraDoFundo(fd))
                                    .border(if (sel) 3.dp else 1.dp, if (sel) cs.onSurface else cs.outline, CircleShape)
                                    .clickable { aoMudar { it.copy(fundo = fd) } },
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = cs.outlineVariant)
            Bloco("Destaque · ${c.cor.rotulo}") {
                val cores = CorDestaque.disponiveis()
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val lado = minOf(40.dp, (maxWidth - 6.dp * (cores.size - 1)) / cores.size)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        cores.forEach { cd ->
                            val sel = c.cor == cd
                            Box(
                                Modifier.size(lado).clip(CircleShape)
                                    .background(com.wenes.tema.amostraDe(cd, escuro, ctx, c.cheia))
                                    .then(if (sel) Modifier.border(3.dp, cs.onSurface, CircleShape) else Modifier)
                                    .clickable { aoMudar { it.copy(cor = cd) } },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (cd == CorDestaque.AUTOMATICA) Icon(
                                    Icons.Outlined.AutoAwesome, null, Modifier.size(20.dp),
                                    tint = if (escuro) Color.White else Color(0xFF1A1A1A),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Segmentado(com.wenes.tema.EstilosDeCor, c.cheia) { v -> aoMudar { it.copy(cheia = v) } }
            }
        }
    }
}

/** Título e controle abaixo, em largura total. */
@Composable
private fun Bloco(titulo: String, controle: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(titulo, style = MaterialTheme.typography.titleMedium)
        controle()
    }
}

/**
 * Campo de texto que grava depois de uns instantes sem digitar (e ao sair da página), para não gravar a cada letra:
 * cada gravação refaz a agenda.
 */
@Composable
private fun CampoTexto(rotulo: String, valor: String, umaLinha: Boolean, aoConfirmar: (String) -> Unit) {
    var texto by remember { mutableStateOf(valor) }
    val confirmar by rememberUpdatedState(aoConfirmar)
    val valorAtual by rememberUpdatedState(valor)
    val textoAtual by rememberUpdatedState(texto)
    LaunchedEffect(texto) {
        delay(800)
        if (texto != valorAtual) confirmar(texto)
    }
    DisposableEffect(Unit) {
        onDispose { if (textoAtual != valorAtual) confirmar(textoAtual) }
    }
    OutlinedTextField(
        value = texto, onValueChange = { texto = it },
        label = { Text(rotulo) }, singleLine = umaLinha, modifier = Modifier.fillMaxWidth(),
    )
}
