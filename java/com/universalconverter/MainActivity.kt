package com.universalconverter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.universalconverter.ui.ConverterHubScreen
import com.universalconverter.ui.theme.UniversalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(applicationContext)
        setContent { UniversalTheme { ConverterHubScreen() } }
    }
}
