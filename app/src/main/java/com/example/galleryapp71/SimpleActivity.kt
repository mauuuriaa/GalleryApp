package com.example.galleryapp71

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

abstract class SimpleActivity : AppCompatActivity() {

    abstract fun getLayoutResId(): Int

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(getLayoutResId())
    }
}