package com.kennys.diary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.kennys.diary.ui.DiaryApp
import com.kennys.diary.ui.theme.KennysDiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KennysDiaryTheme {
                DiaryApp()
            }
        }
    }
}
