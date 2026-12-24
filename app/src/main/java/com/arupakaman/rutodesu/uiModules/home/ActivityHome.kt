package com.arupakaman.rutodesu.uiModules.home

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.arupakaman.rutodesu.BuildConfig
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.databinding.ActivityHomeBinding
import com.arupakaman.rutodesu.root.AndroidRootProbe
import com.arupakaman.rutodesu.root.RootChecker
import com.arupakaman.rutodesu.root.RootReport
import com.arupakaman.rutodesu.root.deviceRow
import com.arupakaman.rutodesu.root.reportRows
import com.arupakaman.rutodesu.uiModules.about.FragmentAbout
import com.arupakaman.rutodesu.uiModules.base.BaseAppCompatActivity
import com.arupakaman.rutodesu.uiModules.openAppInStore
import com.arupakaman.rutodesu.uiModules.openContactMail
import com.arupakaman.rutodesu.uiModules.openShareAppIntent
import com.arupakaman.rutodesu.uiModules.settings.FragmentSettings
import com.arupakaman.rutodesu.utils.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ActivityHome : BaseAppCompatActivity() {

    companion object {

        private val TAG by lazy { "ActivityHome" }

    }

    private val mBinding by lazy { ActivityHomeBinding.inflate(layoutInflater) }
    private lateinit var mAdapterDrawer: AdapterHomeDrawer
    private lateinit var mAdapterTestInfo: AdapterTestInfo

    private val mRootChecker by lazy { RootChecker(AndroidRootProbe(applicationContext)) }
    private lateinit var mAdsUtil: AdsUtil

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(mBinding.root)
        drawEdgeToEdge()
        onBackPressedDispatcher.addCallback(this) { handleBack() }
        mBinding{

            mAdsUtil = AdsUtil(this@ActivityHome)

            mAdapterDrawer = AdapterHomeDrawer(ArrayList(resources.getStringArray(R.array.arr_home_drawer)
                    .toList()).apply {
                if (BuildConfig.isAdsOn) add(getString(R.string.title_rutodesu_pro)) }){
                actRootView.transitionToStart()
                fragmentNav(it)
            }

            rvHomeDrawer.adapter = mAdapterDrawer
            if (supportFragmentManager.backStackEntryCount > 0){
                mAdapterDrawer.setSelected(1)
            }

            fun toggleDrawer(){
                actRootView{
                    if (currentState == R.id.end) transitionToStart()
                    else transitionToEnd()
                }
            }

            ivDrawerDotsLhs.setSafeOnClickListener { toggleDrawer() }
            ivDrawerDotsRhs.setSafeOnClickListener { toggleDrawer() }

            includeFragmentHome{
                ivRutoArtHome.setOptimizedBitmap(R.drawable.img_ruto_art)

                mAdapterTestInfo = AdapterTestInfo()
                rvTestInfo.adapter = mAdapterTestInfo

                mAdapterTestInfo.submit(listOf(deviceRow(this@ActivityHome)))
                tvResultValue.text = getString(R.string.title_unchecked)
                tvMoreInfo.isVisible = false
                tvMoreInfo.isUnderlined = true

                fun showReport(report: RootReport){
                    tvResultValue {
                        if (report.isRooted) {
                            text = getString(R.string.title_rooted)
                            setTextColor(getColorCompat(R.color.colorGreen))
                        } else {
                            text = getString(R.string.title_not_rooted)
                            setTextColor(getColorCompat(R.color.colorReiRed))
                        }
                    }
                    mAdapterTestInfo.submit(reportRows(this@ActivityHome, report))
                    tvMoreInfo.isVisible = BuildConfig.isAdsOn
                    btnCheckHome.text = getString(R.string.action_check_again)
                    btnCheckHome{
                        setBackgroundColor(getColorAttrCompat(androidx.appcompat.R.attr.colorPrimary))
                        setTextColor(getColorAttrCompat(R.attr.colorTextMain))
                        strokeColor = ColorStateList.valueOf(getColorAttrCompat(R.attr.colorTextMain))
                        setStrokeWidthResource(R.dimen.btn_stroke_width)
                    }
                }
                fun checkRoot(){
                    btnCheckHome.isEnabled = false
                    progressTest.isVisible = true
                    lifecycleScope.launch {
                        val report = withContext(Dispatchers.IO) { mRootChecker.check() }
                        progressTest.isVisible = false
                        btnCheckHome.isEnabled = true
                        showReport(report)
                    }
                }
                btnCheckHome.setSafeOnClickListener {
                    // The check always runs. An ad that loads slowly or fails must never replace it.
                    checkRoot()
                    if (BuildConfig.isAdsOn){
                        val count = mPrefs.checkRootCount
                        if (count >= 3) {
                            mAdsUtil.showInterstitialAd(getString(R.string.key_ad_mob_interstitial_id)) {
                                mPrefs.checkRootCount = 0
                            }
                        } else mPrefs.checkRootCount = count + 1
                    }
                }

                tvMoreInfo.setSafeOnClickListener {
                    openAppInStore(getString(R.string.pro_package_name))
                }

                mAdsUtil.loadBannerAd(includeAd.adView)

            }

        }
    }

    private var lastBackPressed = 0L

    private fun handleBack() {
        when{
            (mBinding.actRootView.currentState == R.id.end) -> {
                mBinding.actRootView.transitionToStart()
            }
            (supportFragmentManager.backStackEntryCount > 0) ->{
                mAdapterDrawer.setSelected()
                supportFragmentManager.popBackStack()
            }
            ((lastBackPressed + 1000) < System.currentTimeMillis()) -> {
                lastBackPressed = System.currentTimeMillis()
                toast(R.string.msg_home_back_press_again_to_exit)
            }
            else -> finish()
        }
    }

    /**
     * Android 15+ always draws the app behind the system bars. This keeps the content clear of them
     * and paints the strip behind the status bar in the drawer colour, as the old theme did.
     */
    private fun drawEdgeToEdge() {
        val statusBarColor = getColorAttrCompat(com.google.android.material.R.attr.colorPrimaryVariant)
        val hasDarkBars = ColorUtils.calculateLuminance(statusBarColor) < 0.5
        val barStyle =
            if (hasDarkBars) SystemBarStyle.dark(Color.TRANSPARENT)
            else SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)

        val background = LayerDrawable(
            arrayOf(
                ColorDrawable(statusBarColor),
                ColorDrawable(getColorAttrCompat(androidx.appcompat.R.attr.colorPrimary))
            )
        )
        mBinding.actRootView.background = background
        ViewCompat.setOnApplyWindowInsetsListener(mBinding.actRootView) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            background.setLayerInsetTop(1, bars.top)
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun fragmentNav(pos: Int){
        fun commitFrag(frag: Fragment, tag: String){
            supportFragmentManager
                    .beginTransaction()
                    .replace(R.id.flContainerHome, frag, tag)
                    .addToBackStack(tag)
                    .commit()
            supportFragmentManager.executePendingTransactions()
        }
        if (supportFragmentManager.backStackEntryCount > 0){
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }
        when(pos){
            0 -> mAdapterDrawer.setSelected(pos)
            1 -> {
                commitFrag(FragmentSettings(), "Settings")
                mAdapterDrawer.setSelected(pos)
            }
            2 -> {
                commitFrag(FragmentAbout(), "About")
                mAdapterDrawer.setSelected(pos)
            }
            3 -> openContactMail()
            4 -> openShareAppIntent()
            5 -> AppReviewUtil.askForReview(this)
            6 -> openAppInStore(getString(R.string.pro_package_name))
        }
    }


}