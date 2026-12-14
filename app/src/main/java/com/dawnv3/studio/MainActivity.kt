package com.dawnv3.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.dawnv3.studio.ui.nav.AppNav
import com.dawnv3.studio.ui.theme.DawnTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DawnTheme {
                AppNav()
            }
        }
    }
}
