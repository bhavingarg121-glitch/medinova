package com.example.medinova

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.medinova.data.DefaultDataRepository
import com.example.medinova.ui.auth.LoginScreen
import com.example.medinova.ui.auth.OnboardingScreen
import com.example.medinova.ui.auth.SignUpScreen
import com.example.medinova.ui.doctor.DoctorDashboardScreen
import com.example.medinova.ui.patient.*

@Composable
fun MainNavigation() {
  val repository = DefaultDataRepository()
  val backStack = rememberNavBackStack(Onboarding)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Onboarding> {
          OnboardingScreen(onNavigate = { key -> backStack.add(key) })
        }
        entry<Login> {
          LoginScreen(repository = repository, onNavigate = { key -> backStack.add(key) })
        }
        entry<SignUp> {
          SignUpScreen(repository = repository, onNavigate = { key -> backStack.add(key) })
        }
        entry<PatientDashboard> {
          PatientDashboardScreen(repository = repository, onNavigate = { key -> backStack.add(key) })
        }
        entry<DoctorDashboard> {
          DoctorDashboardScreen(repository = repository, onNavigate = { key -> backStack.add(key) })
        }
        entry<Scanner> {
          ScannerScreen(repository = repository, onBack = { backStack.removeLastOrNull() })
        }
        entry<Cabinet> {
          CabinetScreen(repository = repository, onBack = { backStack.removeLastOrNull() })
        }
        entry<Assistant> {
          AssistantScreen(repository = repository, onBack = { backStack.removeLastOrNull() })
        }
        entry<Emergency> {
          EmergencyScreen(repository = repository, onBack = { backStack.removeLastOrNull() })
        }
        entry<Redistribution> {
          RedistributionScreen(repository = repository, onBack = { backStack.removeLastOrNull() })
        }
      },
  )
}
