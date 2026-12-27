package com.movtery.zalithlauncher.game.launch

import android.content.Context
import com.movtery.zalithlauncher.game.addons.modloader.ModLoader
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.utils.logging.Logger
import java.io.File

private const val TAG = "EmbeddedMods"
private const val ASSET = "embedded_mods/sixsevenclient-2_1_0.jar"
private const val FILE_NAME = "zz_embutido_sixsevenclient.jar"

/** Coloca o mod embutido no APK na pasta mods, apenas no Fabric 1.21.11. */
object EmbeddedMods {
    fun sync(context: Context, version: Version) {
        runCatching {
            val modsDir = File(version.getGameDir(), "mods")
            val target = File(modsDir, FILE_NAME)
            val info = version.getVersionInfo()
            val compatible = info != null &&
                info.minecraftVersion == "1.21.11" &&
                info.hasLoader(ModLoader.FABRIC)

            //a pasta mods pode ser compartilhada entre versões: remove se não servir
            val userCopy = modsDir.listFiles()?.any {
                it.name != FILE_NAME && it.name.startsWith("sixsevenclient") && it.name.endsWith(".jar")
            } == true
            if (!compatible || userCopy) {
                target.delete()
                return
            }

            modsDir.mkdirs()
            context.assets.open(ASSET).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            Logger.info(TAG, "Mod embutido copiado para ${target.absolutePath}")
        }.onFailure {
            Logger.warning(TAG, "Não foi possível colocar o mod embutido", it)
        }
    }
}
