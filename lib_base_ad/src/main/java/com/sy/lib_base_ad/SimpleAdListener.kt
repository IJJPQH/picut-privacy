package com.sy.lib_base_ad

import android.os.Bundle

open class SimpleAdListener : RewardAdListener {

    override fun onAdReward(rewardValue: String?, bundle: Bundle?) {
    }

    override fun onAdRewardAgain(rewardValue: String?, bundle: Bundle?) {
    }

    override fun onAdShow() {

    }

    override fun onAdClose() {

    }

    override fun onSkippedVideo() {
    }

    override fun onAdVideoBarClick() {
    }

    override fun onVideoComplete() {
    }

    override fun onVideoError() {
    }

    @Deprecated("")
    override fun onAdLoadError(errorMessage: String?) {

    }

    override fun onAdLoadError(errorCode: AdErrorEnum, errorMessage: String?) {

    }
}