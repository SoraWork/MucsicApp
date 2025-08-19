package com.hoaiphong.composeui.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.hoaiphong.composeui.comon.UserSession
import com.hoaiphong.composeui.ui.navigation.Home
import com.hoaiphong.composeui.ui.login.LoginScreen
import com.hoaiphong.composeui.ui.login.LoginViewModel
import com.hoaiphong.composeui.ui.signup.SignUpScreen
import com.hoaiphong.composeui.ui.signup.SignUpViewModel
import com.hoaiphong.composeui.ui.splash.SplashScreen
import com.hoaiphong.composeui.ui.navigation.Home as HomeRoute

@Composable
fun AppNavGraph() {
    val topLevelBackStack = remember { TopLevelBackStack<Any>(Home) }
    val backStack = remember { mutableStateListOf<Route>(Splash) }
    val navController: NavHostController = rememberNavController() // only needed if required
    val context = LocalContext.current
    val username by UserSession.usernameFlow.collectAsState(initial = null)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is Splash -> NavEntry(route) {
                    SplashScreen(
                        onNavigateToLogin = {
                            backStack.remove(Splash)
                            backStack.add(Login())
                        },
                        onNavigateToHome = {
                            backStack.remove(Splash)
                            backStack.add(HomeRoute)
                        }
                    )
                }

                is Login -> NavEntry(route) {
                    val loginViewModel: LoginViewModel = viewModel()
                    LoginScreen(
                        viewModel = loginViewModel,
                        navController = navController,
                        defaultUsername = route.defaultUsername,
                        defaultPassword = route.defaultPassword,
                        onSignUpClick = {
                            backStack.add(SignUp)
                        },
                        onLoginSuccess = {
                            topLevelBackStack.clear()
                            topLevelBackStack.addTopLevel(Home) 
                            backStack.clear()
                            backStack.add(HomeRoute)
                        }
                    )
                }

                is SignUp -> NavEntry(route) {
                    val signUpViewModel: SignUpViewModel = viewModel()
                    SignUpScreen(
                        viewModel = signUpViewModel,
                        onSignUpSuccess = { username, password ->
                            backStack.clear()
                            backStack.add(Login(username, password))
                        }
                    )
                }

                is HomeRoute -> NavEntry(route) {
                    TopLevelNavGraph(
                        topLevelBackStack = topLevelBackStack,
                        onLogout = {
                            UserSession.clear()
                            topLevelBackStack.clear()
                            backStack.clear()
                            backStack.add(Login())
                        }
                    )
                }

                else -> error("Unknown route: $route")
            }
        }
    )
}
