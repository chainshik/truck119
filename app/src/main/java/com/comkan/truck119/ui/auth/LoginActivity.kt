package com.comkan.truck119.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.comkan.truck119.data.auth.AuthApi
import com.comkan.truck119.data.auth.KakaoCheckRequest
import com.comkan.truck119.data.local.SessionManager
import com.comkan.truck119.data.network.RetrofitClient
import com.comkan.truck119.databinding.ActivityLoginBinding
import com.comkan.truck119.ui.MainActivity
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.user.UserApiClient
import com.kakao.sdk.user.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var authApi: AuthApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val keyHash = getKeyHash()
        Log.e("KAKAO_KEY", "KEY_HASH = $keyHash")

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        RetrofitClient.init(this)
        authApi = RetrofitClient.create()

//        if (sessionManager.isLoggedIn()) {
//            startMain()
//            return
//        }

        binding.btnKakaoLogin.setOnClickListener {
            kakaoLogin()
        }
    }

    private fun kakaoLogin() {
        if (UserApiClient.instance.isKakaoTalkLoginAvailable(this)) {
            UserApiClient.instance.loginWithKakaoTalk(this) { token: OAuthToken?, error: Throwable? ->

                if (error != null) {
                    Log.e("KAKAO_LOGIN", "카카오톡 로그인 실패 - 카카오계정 로그인으로 전환", error)
                    loginWithKakaoAccount()
                    return@loginWithKakaoTalk
                }

                if (token != null) {
                    getUserInfo()
                } else {
                    loginWithKakaoAccount()
                }
            }
        } else {
            loginWithKakaoAccount()
        }
    }

    private fun loginWithKakaoAccount() {
        UserApiClient.instance.loginWithKakaoAccount(this) { token: OAuthToken?, error: Throwable? ->

            if (error != null) {
                Toast.makeText(this, "카카오 로그인 실패", Toast.LENGTH_SHORT).show()
                Log.e("KAKAO_LOGIN", "카카오계정 로그인 실패", error)
                return@loginWithKakaoAccount
            }

            if (token != null) {
                getUserInfo()
            }
        }
    }

    private fun getUserInfo() {
        UserApiClient.instance.me { user: User?, error: Throwable? ->

            if (error != null || user == null) {
                Toast.makeText(this, "카카오 사용자 정보 조회 실패", Toast.LENGTH_SHORT).show()
                Log.e("KAKAO_USER", "사용자 정보 조회 실패", error)
                return@me
            }

            val request = KakaoCheckRequest(
                kakao_id = user.id.toString(),
                nickname = user.kakaoAccount?.profile?.nickname ?: "",
                email = user.kakaoAccount?.email,
                profile_image_url = user.kakaoAccount?.profile?.thumbnailImageUrl
            )

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val res = authApi.kakaoCheck(request)

                    if (res.success && res.data != null) {
                        val data = res.data

                        if (data.user != null && data.access_token != null) {
                            sessionManager.saveLoginSession(
                                userId = data.user.id,
                                userType = data.user.user_type,
                                accessToken = data.access_token,
                                refreshToken = data.refresh_token ?: ""
                            )
                        }

                        withContext(Dispatchers.Main) {
                            if (data.needs_join) {
                                val joinIntent = Intent(
                                    this@LoginActivity,
                                    UserTypeSelectActivity::class.java
                                )

                                joinIntent.putExtra("kakao_id", request.kakao_id)
                                joinIntent.putExtra("nickname", request.nickname)
                                joinIntent.putExtra("email", request.email)
                                joinIntent.putExtra(
                                    "profile_image_url",
                                    request.profile_image_url
                                )

                                startActivity(joinIntent)
                                finish()
                            } else {
                                moveAfterLogin(data.user)
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@LoginActivity,
                                res.message ?: "로그인 실패",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                } catch (e: Exception) {
                    Log.e("KAKAO_SERVER", "서버 연결 실패", e)

                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@LoginActivity,
                            "서버 연결 실패: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun moveAfterLogin(user: com.comkan.truck119.data.auth.UserDto?) {
        if (user == null) {
            startMain()
            return
        }

        Log.e(
            "LOGIN_CHECK",
            "user_type=${user.user_type}, repair_shop_id=${user.repair_shop_id}"
        )

        if (user.user_type == "repair_shop_owner" && user.repair_shop_id == null) {
            val intent = Intent(this, RepairShopPendingActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        startMain()
    }

    private fun startMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun getKeyHash(): String {
        return try {
            val packageInfo =
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    packageManager.getPackageInfo(
                        packageName,
                        android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
                    )
                } else {
                    packageManager.getPackageInfo(
                        packageName,
                        android.content.pm.PackageManager.GET_SIGNATURES
                    )
                }

            val signatures =
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    packageInfo.signingInfo?.apkContentsSigners
                } else {
                    @Suppress("DEPRECATION")
                    packageInfo.signatures
                }

            val md = MessageDigest.getInstance("SHA")

            signatures?.firstOrNull()?.toByteArray()?.let {
                md.update(it)
                Base64.encodeToString(md.digest(), Base64.NO_WRAP)
            } ?: ""

        } catch (e: Exception) {
            Log.e("KAKAO_KEY", "키 해시 오류", e)
            ""
        }
    }
}