package app.morphe.patches.mathhacker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.util.copyResources // <-- Corrección: Importación desde util
import com.android.tools.smali.dexlib2.AccessFlags

val mathHackerResourcesPatch = resourcePatch(
    name = "Math Hacker Resources",
    description = "Copia el HTML y la imagen del popup."
) {
    execute {
        copyResources("assets", "assets") // Ahora sí encontrará la función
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
            // Corrección: Se usa 'match(this)' en lugar de 'resolve(this)'
            val match = applicationFingerprint.match(this) 
            match?.method?.addInstructions(
                0,
                """
                    invoke-static { p0 }, Lapp/morphe/extension/mathhacker/MathHackerPopup;->init(Landroid/content/Context;)V
                """
            )
            if (match != null) injected = true
        } catch (e: Exception) {
            // Si falla, se ignora y se intenta el siguiente método
        }

        // Método 2: Si el anterior falló, intentar con MainActivity
        if (!injected) {
            try {
                // Corrección: Se usa 'match(this)' en lugar de 'resolve(this)'
                val match = mainActivityFingerprint.match(this)
                match?.method?.addInstructions(
                    0,
                    """
                        invoke-static { p0 }, Lapp/morphe/extension/mathhacker/MathHackerPopup;->showPopup(Landroid/content/Context;)V
                    """
                )
                if (match != null) injected = true
            } catch (e: Exception) {
                throw Exception("No se encontró un punto de inyección compatible con este APK.")
            }
        }
    }
}
