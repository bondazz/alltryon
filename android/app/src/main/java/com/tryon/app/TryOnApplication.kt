package com.tryon.app

import android.app.Application
import com.tryon.app.data.api.TryOnApiClient
import com.tryon.app.data.remote.OpenAiTryOnService
import com.tryon.app.data.remote.SupabaseService
import com.tryon.app.data.security.KeystoreTokenStorage

class TryOnApplication : Application() {

    lateinit var tokenStorage: KeystoreTokenStorage
        private set

    lateinit var apiClient: TryOnApiClient
        private set

    lateinit var supabaseService: SupabaseService
        private set

    lateinit var openAiTryOnService: OpenAiTryOnService
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStorage = KeystoreTokenStorage(applicationContext)
        apiClient = TryOnApiClient { tokenStorage.getAccessToken() }
        supabaseService = SupabaseService()
        openAiTryOnService = OpenAiTryOnService()
    }
}
