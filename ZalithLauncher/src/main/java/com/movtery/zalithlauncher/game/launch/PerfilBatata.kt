package com.movtery.zalithlauncher.game.launch

import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.utils.logging.Logger
import org.json.JSONObject
import java.io.File

private const val TAG = "PerfilBatata"

/**
 * Gráficos leves, sem hurtcam e sem efeitos de tela.
 * O options.txt é alterado uma única vez por pasta de jogo.
 * As partículas são desligadas pelo Sodium Extra em toda abertura.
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
        "entityDistanceScaling" to "0.5",
        "damageTiltStrength" to "0.0",
        "screenEffectScale" to "0.0",
        "fovEffectScale" to "0.0",
        "darknessEffectScale" to "0.0",
        "bobView" to "false"
    )

    fun aplicar(version: Version) {
        val pasta = version.getGameDir()
        aplicarOpcoes(pasta)
        desligarParticulas(pasta)
    }

    private fun aplicarOpcoes(pasta: File) {
        runCatching {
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
        }.onFailure {
            Logger.warning(TAG, "Não foi possível alterar o options.txt", it)
        }
    }

    private fun desligarParticulas(pasta: File) {
        runCatching {
            val arquivo = File(pasta, "config/sodium-extra-options.json")
            val json = if (arquivo.isFile) JSONObject(arquivo.readText()) else JSONObject()
            val particulas = json.optJSONObject("particle_settings") ?: JSONObject()
            particulas.put("particles", false)
            json.put("particle_settings", particulas)
            arquivo.parentFile?.mkdirs()
            arquivo.writeText(json.toString(2))
        }.onFailure {
            Logger.warning(TAG, "Não foi possível desligar as partículas", it)
        }
    }
}
