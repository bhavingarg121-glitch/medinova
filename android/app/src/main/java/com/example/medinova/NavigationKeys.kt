package com.example.medinova

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey
@Serializable data object Login : NavKey
@Serializable data object SignUp : NavKey
@Serializable data object Onboarding : NavKey
@Serializable data object PatientDashboard : NavKey
@Serializable data object DoctorDashboard : NavKey
@Serializable data object Scanner : NavKey
@Serializable data object Assistant : NavKey
@Serializable data object Cabinet : NavKey
@Serializable data object Emergency : NavKey
@Serializable data object Redistribution : NavKey
