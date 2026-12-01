package app.morphe.patches.mathhacker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.resource.ResourceGroup // Import necesario para copyResources
import app.morphe.util.copyResources // Import correcto
import com.android.tools.smali.dexlib2.AccessFlags

val mathHackerResourcesPatch = resourcePatch(
    name = "Math Hacker Resources",
    description = "Copia el HTML y la imagen del popup."
) {
    execute {
        // Uso correcto: sourceResourceDirectory + ResourceGroup
        copyResources("assets", ResourceGroup("assets", listOf("popup.html")))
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
        } catch (e: Exception) {}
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
