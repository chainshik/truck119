package com.comkan.truck119.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.data.local.SessionManager
import com.comkan.truck119.databinding.ActivityMainBinding
import com.comkan.truck119.ui.auth.LoginActivity
import com.comkan.truck119.ui.auth.RepairShopJoinActivity
import com.comkan.truck119.ui.auth.TruckOwnerJoinActivity
import com.comkan.truck119.ui.auth.UserTypeSelectActivity
import com.comkan.truck119.ui.vehicle.VehicleRegisterActivity
import com.comkan.truck119.ui.mypage.MyPageActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        showUserInfo()

        binding.btnLogin.setOnClickListener {
            sessionManager.clearSession()
            startActivity(Intent(this, LoginActivity::class.java))
        }

        binding.btnUserType.setOnClickListener {
            val intent = Intent(this, UserTypeSelectActivity::class.java)
            intent.putExtra("kakao_id", "test_kakao_001")
            intent.putExtra("nickname", "테스트차주")
            intent.putExtra("email", "test@test.com")
            intent.putExtra("profile_image_url", "")
            startActivity(intent)
        }

        binding.btnTruckOwnerJoin.setOnClickListener {
            val intent = Intent(this, TruckOwnerJoinActivity::class.java)
            intent.putExtra("kakao_id", "test_kakao_001")
            intent.putExtra("nickname", "테스트차주")
            intent.putExtra("email", "test@test.com")
            intent.putExtra("profile_image_url", "")
            startActivity(intent)
        }

        binding.btnRepairShopJoin.setOnClickListener {
            val intent = Intent(this, RepairShopJoinActivity::class.java)
            intent.putExtra("kakao_id", "test_kakao_001")
            intent.putExtra("nickname", "테스트정비소")
            intent.putExtra("email", "test@test.com")
            intent.putExtra("profile_image_url", "")
            startActivity(intent)
        }

        binding.btnVehicleRegister.setOnClickListener {
            startActivity(Intent(this, VehicleRegisterActivity::class.java))
        }

        binding.btnMyPage.setOnClickListener {
            if (sessionManager.isLoggedIn()) {
                startActivity(Intent(this, MyPageActivity::class.java))
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        showUserInfo()
    }

    private fun showUserInfo() {
        val userId = sessionManager.getUserId()
        val userType = sessionManager.getUserType()
        val token = sessionManager.getAccessToken()

        binding.tvUserInfo.text = if (sessionManager.isLoggedIn()) {
            "로그인됨\nUSER_ID: $userId\nUSER_TYPE: $userType\nTOKEN: ${token.take(12)}..."
        } else {
            "로그인 정보 없음"
        }
    }
}