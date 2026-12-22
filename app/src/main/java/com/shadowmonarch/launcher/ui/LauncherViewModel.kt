package com.shadowmonarch.launcher.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shadowmonarch.launcher.data.minecraft.MinecraftVersion
import com.shadowmonarch.launcher.data.minecraft.MinecraftVersionCatalog
import com.shadowmonarch.launcher.data.profile.ProfileDao
import com.shadowmonarch.launcher.data.profile.ProfileEntity
import com.shadowmonarch.launcher.data.settings.LauncherSettings
import com.shadowmonarch.launcher.data.settings.LauncherSettingsStore
import com.shadowmonarch.launcher.domain.UsernameValidator
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LauncherUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val profiles: List<ProfileEntity> = emptyList(),
    val availableVersions: List<MinecraftVersion> = emptyList(),
    val isLoadingVersions: Boolean = false,
    val versionCatalogError: String? = null,
    val nicknameError: String? = null,
    val notice: String? = null
)

class LauncherViewModel(
    private val settingsStore: LauncherSettingsStore,
    private val profileDao: ProfileDao,
    private val versionCatalog: MinecraftVersionCatalog = MinecraftVersionCatalog()
) : ViewModel() {
    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsStore.settings.collectLatest { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }
        viewModelScope.launch {
            profileDao.observeProfiles().collectLatest { profiles ->
                if (profiles.isEmpty()) {
                    profileDao.insert(
                        ProfileEntity(id = "sung-jin-woo", nickname = "SungJinWoo", isSelected = true)
                    )
                } else {
                    _uiState.update { it.copy(profiles = profiles) }
                    profiles.firstOrNull { it.isSelected }?.let { selected ->
                        if (_uiState.value.settings.nickname != selected.nickname) {
                            settingsStore.setNickname(selected.nickname)
                        }
                    }
                }
            }
        }
        refreshVersions()
    }

    fun refreshVersions() {
        if (_uiState.value.isLoadingVersions) return
        _uiState.update { it.copy(isLoadingVersions = true, versionCatalogError = null) }
        viewModelScope.launch {
            try {
                val versions = versionCatalog.fetchVersions()
                _uiState.update { it.copy(availableVersions = versions, isLoadingVersions = false) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingVersions = false,
                        versionCatalogError = error.message ?: "Unable to load Mojang's version catalog."
                    )
                }
            }
        }
    }

    fun updateNickname(nickname: String) {
        val trimmed = nickname.trim()
        val error = UsernameValidator.validate(trimmed)
        _uiState.update { it.copy(nicknameError = error) }
        if (error == null) {
            viewModelScope.launch {
                profileDao.selectedProfile()?.let { profileDao.update(it.copy(nickname = trimmed)) }
                settingsStore.setNickname(trimmed)
            }
        }
    }

    fun selectProfile(id: String) {
        viewModelScope.launch {
            profileDao.select(id)
            profileDao.selectedProfile()?.let { settingsStore.setNickname(it.nickname) }
        }
    }

    fun addProfile(nickname: String) {
        val trimmed = nickname.trim()
        val error = UsernameValidator.validate(trimmed)
        val duplicate = _uiState.value.profiles.any { it.nickname.equals(trimmed, ignoreCase = true) }
        _uiState.update {
            it.copy(nicknameError = error ?: if (duplicate) "A profile with this name already exists." else null)
        }
        if (error == null && !duplicate) {
            viewModelScope.launch {
                val profile = ProfileEntity(id = UUID.randomUUID().toString(), nickname = trimmed)
                profileDao.insert(profile)
                profileDao.select(profile.id)
                settingsStore.setNickname(trimmed)
            }
        }
    }

    fun updateRam(value: Int) {
        viewModelScope.launch { settingsStore.setRam(value) }
    }

    fun updateVersion(value: String) {
        if (_uiState.value.availableVersions.any { it.id == value }) {
            viewModelScope.launch { settingsStore.setVersion(value) }
        }
    }

    fun updatePreset(value: String) {
        viewModelScope.launch { settingsStore.setPreset(value) }
    }

    fun updateResolution(value: String) {
        viewModelScope.launch { settingsStore.setResolution(value) }
    }

    fun markPlayUnavailable() {
        _uiState.update {
            it.copy(notice = "PLAY is prepared but not connected to the Minecraft Java runtime yet.")
        }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    class Factory(
        private val settingsStore: LauncherSettingsStore,
        private val profileDao: ProfileDao
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LauncherViewModel(settingsStore, profileDao) as T
    }
}
