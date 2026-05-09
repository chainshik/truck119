package com.comkan.truck119.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.databinding.ActivityUserTypeSelectBinding

class UserTypeSelectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserTypeSelectBinding

    private var kakaoId = ""
    private var nickname = ""
    private var email: String? = null
    private var profileImageUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityUserTypeSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 🔥 LoginActivity에서 전달받은 카카오 정보
        kakaoId = intent.getStringExtra("kakao_id") ?: ""
        nickname = intent.getStringExtra("nickname") ?: ""
        email = intent.getStringExtra("email")
        profileImageUrl = intent.getStringExtra("profile_image_url")

        // 값 없으면 막기
        if (kakaoId.isBlank()) {
            Toast.makeText(this, "카카오 로그인 정보가 없습니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 🚚 차주 선택
        binding.btnTruckOwner.setOnClickListener {
            val intent = Intent(this, TruckOwnerJoinActivity::class.java)
            intent.putExtra("kakao_id", kakaoId)
            intent.putExtra("nickname", nickname)
            intent.putExtra("email", email)
            intent.putExtra("profile_image_url", profileImageUrl)
            startActivity(intent)
        }

        // 🔧 정비소 선택
        binding.btnRepairShop.setOnClickListener {
            val intent = Intent(this, RepairShopJoinActivity::class.java)
            intent.putExtra("kakao_id", kakaoId)
            intent.putExtra("nickname", nickname)
            intent.putExtra("email", email)
            intent.putExtra("profile_image_url", profileImageUrl)
            startActivity(intent)
        }
    }
}