package com.arupakaman.rutodesu.root

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.arupakaman.rutodesu.BuildConfig
import com.scottyab.rootbeer.RootBeerNative
import java.io.File
import java.util.concurrent.TimeUnit

class AndroidRootProbe(private val context: Context) : RootProbe {

    override val buildTags: String? get() = Build.TAGS

    override val searchPath: String? get() = System.getenv("PATH")

    override val kernelVersion: String? get() = System.getProperty("os.version")

    override fun fileExists(path: String): Boolean = runCatching { File(path).exists() }.getOrDefault(false)

    override fun whichSu(): String? = run("which", "su").firstOrNull { it.startsWith("/") }

    override fun nativeFindsAny(paths: List<String>): Boolean = try {
        val native = RootBeerNative()
        native.wasNativeLibraryLoaded() && native.checkForRoot(paths.toTypedArray()) > 0
    } catch (_: UnsatisfiedLinkError) {
        false
    }

    override fun isInstalled(packageName: String): Boolean = try {
        context.packageManager.getPackageInfo(packageName, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    override fun systemProperties(): Map<String, String> = run("getprop").mapNotNull { line ->
        PROPERTY.matchEntire(line)?.destructured?.let { (name, value) -> name to value }
    }.toMap()

    override fun mounts(): List<String> = run("mount")

    override fun isRootGranted(): Boolean =
        run("su", "-c", "id", timeoutSeconds = ROOT_PROMPT_SECONDS).any { "uid=0" in it }

    override fun bootState(): BootState? = if (BuildConfig.isAdsOn) null else KeyAttestation.readBootState()

    /** Output lines of a command, or an empty list if it is missing, fails to start or takes too long. */
    private fun run(vararg command: String, timeoutSeconds: Long = COMMAND_SECONDS): List<String> = runCatching {
        val process = ProcessBuilder(*command).redirectErrorStream(true).start()
        process.outputStream.close()
        // Stops the process if it hangs, which also ends the read below.
        val watchdog = Thread {
            runCatching {
                TimeUnit.SECONDS.sleep(timeoutSeconds)
                process.destroy()
            }
        }.apply { isDaemon = true; start() }
        try {
            process.inputStream.bufferedReader().readLines()
        } finally {
            process.destroy()
            watchdog.interrupt()
        }
    }.getOrDefault(emptyList())

    private companion object {
        const val COMMAND_SECONDS = 5L
        const val ROOT_PROMPT_SECONDS = 20L
        val PROPERTY = Regex("""\[(.+?)]: \[(.*)]""")
    }
}
