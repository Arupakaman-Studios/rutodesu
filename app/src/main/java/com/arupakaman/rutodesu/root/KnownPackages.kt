package com.arupakaman.rutodesu.root

/**
 * Package names to look for, based on the lists in RootBeer (Apache 2.0).
 *
 * Android 11+ hides other apps by default, so every name here must also be listed under
 * `<queries>` in AndroidManifest.xml. KnownPackagesTest checks that.
 */
object KnownPackages {

    const val XPOSED = "de.robv.android.xposed.installer"

    /** KernelSU and its forks KernelSU Next and SukiSU Ultra. */
    val kernelSu = listOf("me.weishu.kernelsu", "com.rifsxd.ksunext", "com.sukisu.ultra")

    const val APATCH = "me.bmax.apatch"

    val rootManagers = kernelSu + APATCH + listOf(
        "com.topjohnwu.magisk",
        "eu.chainfire.supersu",
        "com.noshufou.android.su",
        "com.noshufou.android.su.elite",
        "com.koushikdutta.superuser",
        "com.thirdparty.superuser",
        "com.yellowes.su",
        "com.kingroot.kinguser",
        "com.kingo.root",
        "com.smedialink.oneclickroot",
        "com.zhiqupk.root.global",
        "com.alephzain.framaroot"
    )

    val rootCloakers = listOf(
        "com.devadvance.rootcloak",
        "com.devadvance.rootcloakplus",
        XPOSED,
        "com.saurik.substrate",
        "com.zachspong.temprootremovejb",
        "com.amphoras.hidemyroot",
        "com.amphoras.hidemyrootadfree",
        "com.formyhm.hiderootPremium",
        "com.formyhm.hideroot"
    )

    val potentiallyUnwanted = listOf(
        "com.koushikdutta.rommanager",
        "com.koushikdutta.rommanager.license",
        "com.dimonvideo.luckypatcher",
        "com.chelpus.lackypatch",
        "com.ramdroid.appquarantine",
        "com.ramdroid.appquarantinepro",
        "com.android.vending.billing.InAppBillingService.COIN",
        "com.android.vending.billing.InAppBillingService.LUCK",
        "com.chelpus.luckypatcher",
        "com.blackmartalpha",
        "org.blackmart.market",
        "com.allinone.free",
        "com.repodroid.app",
        "org.creeplays.hack",
        "com.baseappfull.fwd",
        "com.zmapp",
        "com.dv.marketmod.installer",
        "org.mobilism.android",
        "com.android.wp.net.log",
        "com.android.camera.update",
        "cc.madkite.freedom",
        "com.solohsu.android.edxp.manager",
        "org.meowcat.edxposed.manager",
        "com.xmodgame",
        "com.cih.game_cih",
        "com.charles.lpoqasert",
        "catch_.me_.if_.you_.can_"
    )

    val all = (rootManagers + rootCloakers + potentiallyUnwanted).distinct()
}
