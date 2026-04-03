package com.example.sarthi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sarthi.data.model.Scheme
import com.example.sarthi.data.model.UserProfile
import com.example.sarthi.data.repository.EligibilityResult
import com.example.sarthi.data.repository.SchemeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SarthiViewModel(private val repository: SchemeRepository = SchemeRepository()) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    private val _eligibleSchemes = MutableStateFlow<List<EligibilityResult>>(emptyList())
    val eligibleSchemes: StateFlow<List<EligibilityResult>> = _eligibleSchemes

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _selectedScheme = MutableStateFlow<EligibilityResult?>(null)
    val selectedScheme: StateFlow<EligibilityResult?> = _selectedScheme

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    fun signIn(email: String, phone: String) {
        _userProfile.value = UserProfile(name = "User", phoneNumber = phone)
        _isLoggedIn.value = true
    }

    fun logout() {
        _userProfile.value = null
        _isLoggedIn.value = false
    }

    fun updateFullProfile(profile: UserProfile) {
        _userProfile.value = profile
        _isLoggedIn.value = true
    }

    fun submitProfile(partialProfile: UserProfile) {
        val current = _userProfile.value ?: UserProfile()
        val merged = current.copy(
            age = partialProfile.age,
            gender = partialProfile.gender,
            income = partialProfile.income,
            occupation = partialProfile.occupation,
            state = partialProfile.state,
            district = partialProfile.district,
            category = partialProfile.category
        )
        _userProfile.value = merged
        
        _isLoading.value = true
        viewModelScope.launch {
            repository.findEligibleSchemes(merged).collect {
                _eligibleSchemes.value = it
                _isLoading.value = false
            }
        }
    }

    fun selectScheme(result: EligibilityResult) {
        _selectedScheme.value = result
    }
}
