package com.arupakaman.rutodesu.root

/** Raw access to the device. All calls may block, and none of them throw. */
interface RootProbe {
    val buildTags: String?
    val searchPath: String?

    /** Kernel version, such as `6.1.75-android14-11`. */
    val kernelVersion: String?

    fun fileExists(path: String): Boolean

    /** Path printed by `which su`, or null. */
    fun whichSu(): String?

    /** True if the native check can open one of [paths]. Harder to hide from than Java checks. */
    fun nativeFindsAny(paths: List<String>): Boolean

    fun isInstalled(packageName: String): Boolean

    fun systemProperties(): Map<String, String>

    /** Lines printed by `mount`. */
    fun mounts(): List<String>

    /** Runs `su -c id`. The root manager may ask the user for permission. */
    fun isRootGranted(): Boolean

    /** Null if the phone can't tell, or if this version of the app doesn't show it. */
    fun bootState(): BootState?
}
