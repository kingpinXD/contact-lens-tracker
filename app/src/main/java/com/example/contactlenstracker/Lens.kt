package com.example.contactlenstracker

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.example.contactlenstracker.data.Eye
import com.example.contactlenstracker.data.LensDatabase
import com.example.contactlenstracker.data.LensRepository
import com.example.contactlenstracker.widget.EyeWidget

fun lensRepository(context: Context): LensRepository {
    val appContext = context.applicationContext
    return LensRepository(LensDatabase.getInstance(appContext).lensChangeDao()) {
        EyeWidget().updateAll(appContext)
    }
}

fun Eye.label(): String = when (this) {
    Eye.LEFT -> "Left"
    Eye.RIGHT -> "Right"
}
