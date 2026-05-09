package com.comkan.truck119

import android.app.Application
import com.kakao.sdk.common.KakaoSdk

class Truck119App : Application() {

    override fun onCreate() {
        super.onCreate()

        KakaoSdk.init(this, BuildConfig.KAKAO_NATIVE_APP_KEY)
    }
}