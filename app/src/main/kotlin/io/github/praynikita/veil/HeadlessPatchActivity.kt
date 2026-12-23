package io.github.praynikita.veil

import android.app.Activity
import android.content.ContentValues
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import io.github.praynikita.veil.setup.patch.LSPatch
import java.io.File

class HeadlessPatchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val outDir = getExternalFilesDir(null) ?: filesDir
        if (!outDir.exists()) outDir.mkdirs()
        val statusFile = File(outDir, "hp_status.txt")
        fun log(msg: String) {
            Log.d("HeadlessPatch", msg)
            runCatching { statusFile.appendText(msg + "\n") }
        }
        statusFile.writeText("START\n")
        val targetAsset = intent.getStringExtra("asset")
            ?.takeIf { it.matches(Regex("[A-Za-z0-9/_-]{1,120}\\.apk")) && !it.contains("..") }
            ?: "snapchat/snapchat.apk"
        val outName = sanitizeOutName(intent.getStringExtra("out")) ?: "patched-base.apk"
        Thread {
            try {
                val target = File(cacheDir, "hp-target.apk")
                log("COPY_ASSET $targetAsset")
                if (!target.exists() || target.length() == 0L) {
                    assets.open(targetAsset).use { input ->
                        target.outputStream().use { output -> input.copyTo(output) }
                    }
                }
                log("ASSET_OK ${target.length()}")
                val module = packageManager.getPackageInfo(packageName, 0).applicationInfo!!.sourceDir
                log("MODULE $module")
                val ls = LSPatch(this, mapOf(packageName to File(module)), obfuscate = false) { log(it.toString()) }
                log("PATCHING")
                val outputs = ls.patchSplits(listOf(target))
                val patched = outputs["base.apk"] ?: outputs.values.firstOrNull()
                    ?: throw IllegalStateException("no patched output")
                log("PATCHED_TMP ${patched.absolutePath} ${patched.length()}")
                val dest = File(outDir, outName)
                if (dest.exists()) dest.delete()
                patched.copyTo(dest, overwrite = true)
                log("DONE_LOCAL ${dest.absolutePath} ${dest.length()}")
                var published = false
                runCatching {
                    val dl = File(
                        Environment.getExternalStoragePublicDirectory(
                            Environment.DIRECTORY_DOWNLOADS
                        ),
                        outName
                    )
                    dl.parentFile?.mkdirs()
                    dest.copyTo(dl, overwrite = true)
                    log("DL_DIRECT ${dl.absolutePath} ${dl.length()}")
                    published = true
                }.onFailure { log("DL_DIRECT_FAIL $it") }
                if (!published) {
                    runCatching { publishToDownloads(dest, outName) { log(it) } }
                        .onFailure { log("MEDIASTORE_FAIL $it") }
                }
            } catch (t: Throwable) {
                Log.e("HeadlessPatch", "patch failed", t)
                runCatching { statusFile.appendText("ERROR ${t}\n" + t.stackTraceToString() + "\n") }
            } finally {
                runOnUiThread { finish() }
            }
        }.start()
    }

    private fun sanitizeOutName(raw: String?): String? {
        val name = raw?.trim()?.substringAfterLast('/')?.substringAfterLast('\\') ?: return null
        if (!name.matches(Regex("[A-Za-z0-9._-]{1,80}"))) return null
        if (!name.endsWith(".apk", ignoreCase = true) || name.startsWith(".")) return null
        return name
    }

    private fun publishToDownloads(src: File, name: String, log: (String) -> Unit) {
        val resolver = contentResolver
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        runCatching {
            resolver.delete(
                collection,
                "${MediaStore.MediaColumns.DISPLAY_NAME}=?",
                arrayOf(name)
            )
        }
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.android.package-archive")
            put(MediaStore.MediaColumns.RELATIVE_PATH, "Download")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values)
            ?: throw IllegalStateException("MediaStore insert returned null")
        resolver.openOutputStream(uri)!!.use { out ->
            src.inputStream().use { input -> input.copyTo(out) }
        }
        val done = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
        resolver.update(uri, done, null, null)
        log("PUBLISHED $uri")
    }
}
