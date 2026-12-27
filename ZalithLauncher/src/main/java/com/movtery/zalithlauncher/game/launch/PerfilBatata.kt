package com.movtery.zalithlauncher.game.launch

import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.utils.logging.Logger
import java.io.File

private const val TAG = "PerfilBatata"

/**
 * Aplica gráficos leves no options.txt uma única vez por pasta de jogo.
 * Depois disso, o que o jogador mudar dentro do jogo é mantido.
 */
object PerfilBatata {
    private val valores = mapOf(
        "renderDistance" to "6",
        "simulationDistance" to "5",
        "maxFps" to "60",
        "enableVsync" to "false",
        "particles" to "2",
        "renderClouds" to "\"false\"",
        "ao" to "false",
        "entityShadows" to "false",
        "biomeBlendRadius" to "0",
        "mipmapLevels" to "0",
        "entityDistanceScaling" to "0.5"
    )

    fun aplicar(version: Version) {
        runCatching {
            val pasta = version.getGameDir()
            val opcoes = File(pasta, "options.txt")
            val marca = File(pasta, ".perfil_batata")
            if (marca.exists() || !opcoes.isFile) return

            val faltando = valores.toMutableMap()
            val linhas = opcoes.readLines().map { linha ->
                val chave = linha.substringBefore(':')
                faltando.remove(chave)?.let { "$chave:$it" } ?: linha
            }
            val novas = faltando.map { (chave, valor) -> "$chave:$valor" }
            opcoes.writeText((linhas + novas).joinToString("\n", postfix = "\n"))
            marca.createNewFile()
            Logger.info(TAG, "Perfil Batata aplicado")
        }.onFailure {
            Logger.warning(TAG, "Não foi possível aplicar o Perfil Batata", it)
        }
    }
}
