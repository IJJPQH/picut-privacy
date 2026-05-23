package com.sy.lib_base_ad

import android.os.Bundle

interface RewardAdListener : IAdListener {
    /**
     * 奖励回调
     */
    fun onAdReward(rewardValue: String?, bundle: Bundle?)

    /**
     * 再次奖励回调
     */
    fun onAdRewardAgain(rewardValue: String?, bundle: Bundle?)
}