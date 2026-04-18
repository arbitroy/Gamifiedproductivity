package com.gamifiedproductivityapp.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gamifiedproductivityapp.data.local.AppDatabase
import com.gamifiedproductivityapp.data.preferences.PreferencesManager
import com.gamifiedproductivityapp.data.repository.AppRepository

class MainViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = AppDatabase.getInstance(context)
        val prefs = PreferencesManager(context)
        val repo = AppRepository(db.taskDao(), prefs)
        @Suppress("UNCHECKED_CAST")
        return MainViewModel(repo) as T
    }
}
