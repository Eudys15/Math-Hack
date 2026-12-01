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

@Name("Math Hacker Popup")
@Description("Muestra un popup de bienvenida")
@ExtendWith("extensions/build/outputs/aar/extensions-release.aar")
object MathematicalHackerPatch : BytecodePatch(
    dependencies = setOf(MathHackerResourcePatch),
    executeBlock = {
        val mainActivityFingerprint = Fingerprint(
            returnType = "V",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            custom = { _, classDef ->
                classDef.superclass == "Landroid/app/Activity;" || classDef.superclass == "Landroidx/appcompat/app/AppCompatActivity;"
            }
        )

        val mainActivity = mainActivityFingerprint.resolve(this)

        mainActivity.method.addInstructions(
            0,
            """
                invoke-static { p0 }, Lapp/morphe/extension/mathhacker/MathHackerPopup;->showPopup(Landroid/content/Context;)V
            """
        )
    }
)

@Name("Math Hacker Resources")
@Description("Copia el HTML y la imagen")
object MathHackerResourcePatch : ResourcePatch(
    executeBlock = {
        copyResources("assets", "assets")
    }
)
