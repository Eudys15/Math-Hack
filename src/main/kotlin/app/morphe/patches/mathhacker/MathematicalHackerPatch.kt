package app.morphe.patches.mathhacker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import java.nio.file.Files
import java.nio.file.StandardCopyOption

val mathHackerResourcesPatch = rawResourcePatch(
    name = "Math Hacker Resources",
    description = "Copia el HTML y la imagen del popup a los assets."
) {
    execute {
        // Copia manual de los archivos usando el espacio de trabajo del parche
        val sourceHtml = get("assets/popup.html")
        val sourceImg = get("assets/popup_image.png")
        val targetDir = fileWorkspace.resolve("assets")
        targetDir.mkdirs()

        Files.copy(sourceHtml.toPath(), targetDir.resolve("popup.html").toPath(), StandardCopyOption.REPLACE_EXISTING)
        Files.copy(sourceImg.toPath(), targetDir.resolve("popup_image.png").toPath(), StandardCopyOption.REPLACE_EXISTING)
    }
}

val mathematicalHackerPatch = bytecodePatch(
    name = "Math Hacker Popup Universal",
    description = "Inyecta un popup con múltiples métodos de búsqueda."
) {
    dependsOn(mathHackerResourcesPatch)
    extendWith("extensions/build/outputs/aar/extensions-release.aar")

    execute {
        val applicationFingerprint = Fingerprint(
            returnType = "V",
            accessFlags = listOf(AccessFlags.PUBLIC),
            name = "onCreate",
            custom = { _, classDef ->
                classDef.superclass == "Landroid/app/Application;"
            }
        )

        val mainActivityFingerprint = Fingerprint(
            returnType = "V",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            custom = { _, classDef ->
                classDef.superclass == "Landroid/app/Activity;" ||
                classDef.superclass == "Landroidx/appcompat/app/AppCompatActivity;"
            }
        )

        var injected = false

        // Método 1: Intentar con Application
        try {
            val match = applicationFingerprint.matchOrNull()
            if (match != null) {
                match.method.addInstructions(
                    0,
                    """
                        invoke-static { p0 }, Lapp/morphe/extension/mathhacker/MathHackerPopup;->init(Landroid/content/Context;)V
                    """
                )
                injected = true
            }
        } catch (e: Exception) {
            // Se ignora y se intenta el siguiente método
        }

        // Método 2: Si el anterior falló, intentar con MainActivity
        if (!injected) {
            try {
                val match = mainActivityFingerprint.matchOrNull()
                if (match != null) {
                    match.method.addInstructions(
                        0,
                        """
                            invoke-static { p0 }, Lapp/morphe/extension/mathhacker/MathHackerPopup;->showPopup(Landroid/content/Context;)V
                        """
                    )
                    injected = true
                }
            } catch (e: Exception) {
                throw Exception("No se encontró un punto de inyección compatible con este APK.")
            }
        }
    }
}
