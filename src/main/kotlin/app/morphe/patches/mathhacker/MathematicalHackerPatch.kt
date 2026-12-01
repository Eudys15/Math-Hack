package app.morphe.patches.mathhacker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.annotation.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import com.android.tools.smali.dexlib2.Opcode
import java.io.File

internal object MainActivityFingerprint : Fingerprint(
    name = "MainActivityFingerprint",
    opcodes = listOf(Opcode.INVOKE_SUPER),
    classFingerprint = { it.name.contains("MainActivity") || it.name.contains("Launcher") }
)

val mathHackerResourcePatch = rawResourcePatch(
    name = "Inject Math Hacker Popup HTML",
    description = "Añade el archivo popup.html a la carpeta assets."
) {
    execute { context ->
        val htmlFile = File(context.patcherConfig.patchResourcesDirectory, "assets/popup.html")
        context.copyResources(htmlFile, "assets/popup.html")
    }
}

@Patch(
    name = "Math Hacker Popup",
    description = "Muestra un popup personalizado al iniciar la app.",
    compatiblePackages = []
)
val mathHackerPatch = bytecodePatch(
    name = "Math Hacker Popup",
    description = "Muestra un popup personalizado al iniciar la app.",
    dependsOn = setOf(mathHackerResourcePatch)
) {
    execute { context ->
        val mainActivityMethod = MainActivityFingerprint.result?.mutableMethod ?: return@execute

        val popupSmali = """
            new-instance v0, Landroid/app/Dialog;
            invoke-direct {v0, p0}, Landroid/app/Dialog;-><init>(Landroid/content/Context;)V
            invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;
            move-result-object v1
            const/4 v2, 0x1
            invoke-virtual {v1, v2}, Landroid/view/Window;->requestFeature(I)V
            new-instance v1, Landroid/webkit/WebView;
            invoke-direct {v1, p0}, Landroid/webkit/WebView;-><init>(Landroid/content/Context;)V
            const-string v2, "file:///android_asset/popup.html"
            invoke-virtual {v1, v2}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V
            invoke-virtual {v0, v1}, Landroid/app/Dialog;->setContentView(Landroid/view/View;)V
            invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;
            move-result-object v1
            const/4 v2, -0x1
            invoke-virtual {v1, v2}, Landroid/view/Window;->setBackgroundDrawableResource(I)V
            invoke-virtual {v0}, Landroid/app/Dialog;->show()V
        """.trimIndent()

        mainActivityMethod.addInstructions(1, popupSmali)
    }
}
