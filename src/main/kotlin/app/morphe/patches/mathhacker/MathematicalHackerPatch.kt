package app.morphe.patches.mathhacker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.util.ResourceGroup // <-- Import corregido
import app.morphe.util.copyResources // <-- Import corregido
import com.android.tools.smali.dexlib2.AccessFlags

val mathHackerResourcesPatch = resourcePatch(
    name = "Math Hacker Resources",
    description = "Copia el HTML y la imagen del popup."
) {
    execute {
        // Sintaxis correcta: sourceDir, luego el ResourceGroup(destDir, vararg files)
        copyResources("assets", ResourceGroup("assets", "popup.html"))
    }
}

// ... (el resto de tu bytecodePatch no cambia)
