package com.drbreadz.lexura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.drbreadz.lexura.data.AppViewModel
import com.drbreadz.lexura.data.Content
import com.drbreadz.lexura.ui.LexuraTheme
import com.drbreadz.lexura.ui.LessonScreen
import com.drbreadz.lexura.ui.MainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LexuraTheme { App() } }
    }
}

@Composable
fun App() {
    val nav = rememberNavController()
    val vm: AppViewModel = viewModel()
    NavHost(nav, startDestination = "main") {
        composable("main") { MainScreen(vm) { id -> nav.navigate("lesson/$id") } }
        composable("lesson/{id}") { entry ->
            val id = entry.arguments?.getString("id")
            val lesson = Content.lessons.first { it.id == id }
            LessonScreen(
                lesson, vm.sound,
                onExit = { nav.popBackStack() },
                onFinish = { xp -> vm.complete(lesson.id, xp); nav.popBackStack() }
            )
        }
    }
}
