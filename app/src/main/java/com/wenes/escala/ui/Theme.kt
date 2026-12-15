package com.wenes.escala.ui

import androidx.compose.runtime.Composable
import com.wenes.escala.data.CorDestaque
import com.wenes.escala.data.FundoEscuro
import com.wenes.escala.data.TemaApp
import com.wenes.tema.TemaPadrao
import com.wenes.tema.escuro

// Tema do app: cores, fundos escuros, modo e formas vêm do módulo compartilhado Tema-Padrao (com.wenes.tema).

/** O tema está escuro agora? (Escuro, ou Sistema com o sistema escuro.) */
@Composable
fun temaEscuro(tema: TemaApp): Boolean = tema.escuro()

@Composable
fun EscalaTheme(cor: CorDestaque, tema: TemaApp, fundo: FundoEscuro, cheia: Boolean, conteudo: @Composable () -> Unit) {
    TemaPadrao(modo = tema, cor = cor, cheia = cheia, fundo = fundo, content = conteudo)
}
