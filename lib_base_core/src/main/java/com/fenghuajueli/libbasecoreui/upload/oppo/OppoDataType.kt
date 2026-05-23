package com.fenghuajueli.libbasecoreui.upload.oppo

/**
 * 这些值是OPPO定义的，不能更改
 */
annotation class OppoDataType {
    companion object {
        /**
         * 激活
         */
        val ACTIVATE_TYPE: Int = 1

        /**
         * 注册
         */
        val REGISTERED: Int = 2

        /**
         * 游戏付费
         */
        val GAME_PAY: Int = 3

        /**
         * 次留
         */
        val TOW_DAY: Int = 4

        /**
         * 应用内授信
         */
        val APP_GRANTING: Int = 5

        /**
         * 应用内下单（电商）
         */
        val APP_ORDER: Int = 6

        /**
         * 应用付费
         */
        val APP_PAY: Int = 7

        /**
         * 自定义目标
         */
        val CUSTOM_TARGET: Int = 8

        /**
         * 第 3 日留存
         */
        val THREE_DAY: Int = 9

        /**
         * 第 4 日留存
         */
        val FOUR_DAY: Int = 10

        /**
         * 第 5 日留存
         */
        val FIVE_DAY: Int = 11

        /**
         * 第 6 日留存
         */
        val SIX_DAY: Int = 12

        /**
         * 第 7 日留存
         */
        val SEVEN_DAY: Int = 13

        /**
         * 第 8 日留存
         */
        val EIGHT_DAY: Int = 14

        /**
         * 拉活
         */
        val PULL_SAVE: Int = 15

        /**
         * 快应用付费
         */
        val FAST_APP_PAY: Int = 16

        /**
         *  次留（DP）
         */
        val TOW_DAY_DP: Int = 17

        /**
         *  卸载激活
         */
        val UNINSTALL_ACTIVE: Int = 18

        /**
         *  快应用关键行为
         */
        val KEY_FAST_APP_WAY: Int = 19

        /**
         *  游戏关键行为
         */
        val KEY_GAME_WAY: Int = 20

    }
}
