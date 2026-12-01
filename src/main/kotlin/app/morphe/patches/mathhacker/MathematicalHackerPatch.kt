package app.morphe.patches.mathhacker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchResult
import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.annotations.DependsOn
import app.morphe.patcher.patch.annotations.ExtendWith
import app.morphe.patcher.patch.annotations.Patch
import com.android.tools.smali.dexlib2.AccessFlags

@Patch(name = "Math Hacker Popup", description = "Muestra un popup de bienvenida")
@DependsOn([MathHackerResourcePatch::class])
@ExtendWith("extensions/build/outputs/aar/extensions-release.aar") // Inyecta la extensión
object MathematicalHackerPatch : BytecodePatch(
    name = "Math Hacker Popup",
    description = "Muestra un popup de bienvenida"
) {
    override fun execute(context: BytecodePatchContext): PatchResult {
        // Busca la clase principal de la app (MainActivity)
        val mainActivityFingerprint = Fingerprint(
            returnType = "V",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            custom = { _, classDef ->
                classDef.superclass == "Landroid/app/Activity;" || classDef.superclass == "Landroidx/appcompat/app/AppCompatActivity;"
            }
        )

        val mainActivity = mainActivityFingerprint.resolve(context)

        // Inyecta el código que llama a la extensión al abrir la app
        mainActivity.method.addInstructions(
            0,
            """
                invoke-static { p0 }, Lapp/morphe/extension/mathhacker/MathHackerPopup;->showPopup(Landroid/content/Context;)V
            """
        )

        return PatchResult.SUCCESS
    }
}

@Patch(name = "Math Hacker Resources", description = "Copia el HTML y la imagen")
object MathHackerResourcePatch : ResourcePatch {
    override fun execute(context: ResourcePatchContext): PatchResult {
        context.copyResources("assets", "assets")
        return PatchResult.SUCCESS
    }
}
