package com.shani.taskmanagmentapp.utils

import android.content.Context
import com.shani.taskmanagmentapp.data.remote.dto.TaskDto
import com.shani.taskmanagmentapp.domain.model.Task
import androidx.fragment.app.Fragment
import android.content.Intent
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings

fun TaskDto.toDomain(): Task {
    return Task(
        id = id.orEmpty(),
        title = title.orEmpty(),
        description = description.orEmpty(),
        imageUrl = image_url,
        latitude = latitude,
        longitude = longitude
    )
}

fun Fragment.openAppSettings() {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", requireContext().packageName, null)
    )
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}
fun Fragment.openLocationSettings() {
    startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
}

fun isLocationEnabled(context: Context): Boolean {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
}

