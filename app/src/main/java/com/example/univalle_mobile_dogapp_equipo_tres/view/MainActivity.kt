package com.example.univalle_mobile_dogapp_equipo_tres.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.univalle_mobile_dogapp_equipo_tres.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}
