package com.comkan.truck119.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.ui.auth.LoginActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 지금은 위치 권한 확인에서 멈추지 않고 바로 로그인으로 이동
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}