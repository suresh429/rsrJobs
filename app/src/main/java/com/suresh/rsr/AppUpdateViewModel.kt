package com.suresh.rsr

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AppUpdateViewModel : ViewModel() {

    private val _showUpdate = MutableStateFlow(false)
    val showUpdate: StateFlow<Boolean> = _showUpdate

    private val _forceUpdate = MutableStateFlow(false)
    val forceUpdate: StateFlow<Boolean> = _forceUpdate

    private val _latestVersionCode = MutableStateFlow(0)
    val latestVersionCode: StateFlow<Int> = _latestVersionCode

    init {
        checkForUpdate()
    }

    private fun checkForUpdate() {
        viewModelScope.launch {
            try {
                val doc = FirebaseFirestore.getInstance()
                    .collection("config")
                    .document("app_version")
                    .get()
                    .await()

                val latest = (doc.getLong("latest_version_code") ?: 0L).toInt()
                val force  = doc.getBoolean("force_update") ?: false
                val current = BuildConfig.VERSION_CODE

                Log.d("AppUpdate", "current=$current  latest=$latest  force=$force")

                _latestVersionCode.value = latest

                if (latest > current) {
                    _forceUpdate.value = force
                    _showUpdate.value  = true
                    Log.d("AppUpdate", "Update required — showing sheet")
                } else {
                    Log.d("AppUpdate", "App is up to date")
                }
            } catch (e: Exception) {
                Log.e("AppUpdate", "Firestore version check failed: ${e.message}", e)
            }
        }
    }

    fun dismiss() {
        _showUpdate.value = false
    }
}
