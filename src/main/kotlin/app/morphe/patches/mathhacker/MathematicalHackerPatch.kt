package app.morphe.patches.mathhacker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.annotation.Description
import app.morphe.patcher.annotation.Name
import app.morphe.patcher.annotation.ExtendWith
import app.morphe.patcher.extensions.resolve
import app.morphe.patcher.extensions.addInstructions
import app.morphe.patcher.extensions.copyResources
import com.android.tools.smali.dexlib2.AccessFlags

@Name("Math Hacker Popup Universal")
@Description("Inyecta un popup intentando multiples metodos de busqueda")
@ExtendWith("extensions/build/outputs/aar/extensions-release.aar")
object MathematicalHackerPatch : BytecodePatch(
    dependencies = setOf(MathHackerResourcePatch),
    executeBlock = {
        // METODO 1: Buscar la clase Application (El mas universal)
        val applicationFingerprint = Fingerprint(
            returnType = "V",
            accessFlags = listOf(AccessFlags.PUBLIC),
            name = "onCreate",
            custom = { _, classDef ->
                classDef.superclass == "Landroid/app/Application;"
            }
        )

        // METODO 2: Buscar MainActivity (Respaldo)
        val mainActivityFingerprint = Fingerprint(
            returnType = "V",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            custom = { _, classDef ->
                classDef.superclass == "Landroid/app/Activity;" || classDef.superclass == "Landroidx/appcompat/app/AppCompatActivity;"
            }
        )

        var injected = false

        // Intentar inyectar en Application
        try {
            val appMethod = applicationFingerprint.resolve(this)
            appMethod.method.addInstructions(
                0,
                """
                    invoke-static { p0 }, Lapp/morphe/extension/mathhacker/MathHackerPopup;->init(Landroid/content/Context;)V
                """
            )
            injected = true
        } catch (e: Exception) {
            // Si falla, pasamos al metodo 2
        }

        // Si no funciono el metodo 1, intentar en MainActivity
        if (!injected) {
            try {
                val activityMethod = mainActivityFingerprint.resolve(this)
                activityMethod.method.addInstructions(
                    0,
                    """
                        invoke-static { p0 }, Lapp/morphe/extension/mathhacker/MathHackerPopup;->showPopup(Landroid/content/Context;)V
                    """
                )
                injected = true
            } catch (e: Exception) {
                throw Exception("No se pudo encontrar un punto de inyeccion compatible con este APK.")
            }
        }
    }
)

@Name("Math Hacker Resources")
@Description("Copia el HTML y la imagen")
object MathHackerResourcePatch : ResourcePatch(
    executeBlock = {
        copyResources("assets", "assets")
    }
)
