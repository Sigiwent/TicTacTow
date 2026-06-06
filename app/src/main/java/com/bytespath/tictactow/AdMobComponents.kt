package com.bytespath.tictactow

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.DisplayMetrics
import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

@Composable
fun BannerAdView(adUnitId: String, onAdLoaded: () -> Unit, onAdFailed: () -> Unit) {
    val context = LocalContext.current
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { ctx ->
            AdView(ctx).apply {
                // Implementing Anchored Adaptive Banner as per Google's best practices
                val adSize = getAdaptiveAdSize(ctx)
                setAdSize(adSize)
                this.adUnitId = adUnitId
                adListener = object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.e("AdMob", "Banner failed to load: ${error.message}")
                        onAdFailed()
                    }
                    override fun onAdLoaded() {
                        Log.d("AdMob", "Banner loaded successfully")
                        onAdLoaded()
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}

private fun getAdaptiveAdSize(context: Context): AdSize {
    val displayMetrics: DisplayMetrics = context.resources.displayMetrics
    val adWidthPixels = displayMetrics.widthPixels
    val density = displayMetrics.density
    val adWidth = (adWidthPixels / density).toInt()
    return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth)
}

fun loadInterstitialAd(
    context: Context,
    adUnitId: String,
    onAdLoaded: (InterstitialAd) -> Unit,
    onAdFailedToLoad: () -> Unit
) {
    val adRequest = AdRequest.Builder().build()
    InterstitialAd.load(
        context,
        adUnitId,
        adRequest,
        object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(interstitialAd: InterstitialAd) {
                onAdLoaded(interstitialAd)
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                Log.e("AdMob", "Interstitial failed: ${loadAdError.message}")
                onAdFailedToLoad()
            }
        }
    )
}

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private var sharedInterstitialAd: InterstitialAd? = null
private var gameCounter = 0

fun preloadInterstitialAd(
    context: Context,
    adUnitId: String
) {
    loadInterstitialAd(
        context = context,
        adUnitId = adUnitId,
        onAdLoaded = { ad ->
            sharedInterstitialAd = ad
        },
        onAdFailedToLoad = {
            sharedInterstitialAd = null
        }
    )
}

fun showInterstitialAd(
    activity: Activity,
    adUnitId: String,
    onDismiss: () -> Unit
) {
    val ad = sharedInterstitialAd

    if (ad == null) {
        preloadInterstitialAd(activity, adUnitId)
        onDismiss()
        return
    }

    ad.fullScreenContentCallback =
        object : com.google.android.gms.ads.FullScreenContentCallback() {

            override fun onAdDismissedFullScreenContent() {
                sharedInterstitialAd = null
                preloadInterstitialAd(activity, adUnitId)
                onDismiss()
            }

            override fun onAdFailedToShowFullScreenContent(
                error: com.google.android.gms.ads.AdError
            ) {
                sharedInterstitialAd = null
                preloadInterstitialAd(activity, adUnitId)
                onDismiss()
            }
        }

    ad.show(activity)
}

fun shouldShowGameEndAd(): Boolean {
    gameCounter++
    return gameCounter % 3 == 0
}
