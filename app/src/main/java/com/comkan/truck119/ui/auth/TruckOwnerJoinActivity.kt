package com.comkan.truck119.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.data.auth.AuthApi
import com.comkan.truck119.data.auth.TruckOwnerJoinRequest
import com.comkan.truck119.data.local.SessionManager
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.databinding.ActivityTruckOwnerJoinBinding
import com.comkan.truck119.ui.vehicle.VehicleRegisterActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TruckOwnerJoinActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTruckOwnerJoinBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var authApi: AuthApi

    private var kakaoId = ""
    private var nickname = ""
    private var email: String? = null
    private var profileImageUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTruckOwnerJoinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        RetrofitClient.init(this)
        authApi = RetrofitClient.create()

        kakaoId = intent.getStringExtra("kakao_id") ?: ""
        nickname = intent.getStringExtra("nickname") ?: ""
        email = intent.getStringExtra("email")
        profileImageUrl = intent.getStringExtra("profile_image_url")

        if (kakaoId.isBlank()) {
            Toast.makeText(this, "카카오 로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.btnJoin.setOnClickListener {
            joinTruckOwner()
        }
    }

    private fun joinTruckOwner() {
        val mobilePhone = binding.etMobilePhone.text.toString().trim()

        if (mobilePhone.isBlank()) {
            Toast.makeText(this, "휴대전화번호를 입력하세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val request = TruckOwnerJoinRequest(
            kakao_id = kakaoId,
            nickname = nickname,
            email = email,
            profile_image_url = profileImageUrl,
            mobile_phone = mobilePhone
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val res = authApi.joinTruckOwner(request)

                withContext(Dispatchers.Main) {
                    val data = res.data
                    val user = data?.user

                    if (res.success && data != null && user != null) {
                        sessionManager.saveLoginSession(
                            userId = user.id,
                            userType = user.user_type,
                            accessToken = data.access_token ?: "",
                            refreshToken = data.refresh_token ?: ""
                        )

                        val moveIntent = Intent(
                            this@TruckOwnerJoinActivity,
                            VehicleRegisterActivity::class.java
                        )
                        moveIntent.putExtra("user_id", user.id)
                        moveIntent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(moveIntent)
                        finish()
                    } else {
                        Toast.makeText(
                            this@TruckOwnerJoinActivity,
                            res.message ?: "회원가입 실패",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.e("TRUCK_OWNER_JOIN", "서버 연결 실패", e)
                    Toast.makeText(
                        this@TruckOwnerJoinActivity,
                        "서버 연결 실패: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}