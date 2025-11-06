package com.example.weatherappwithfragments.utils

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices

class LocationHelper(private val activity: Activity) {

    private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(activity) }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun requestPermission(launcher: androidx.activity.result.ActivityResultLauncher<String>) {
        launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    fun getLastLocation(onSuccess: (Double, Double) -> Unit, onError: (Throwable) -> Unit) {
        try {
            fusedClient.lastLocation
                .addOnSuccessListener { loc ->
                    if (loc != null) onSuccess(loc.latitude, loc.longitude) else onError(IllegalStateException("No last location"))
                }
                .addOnFailureListener { onError(it) }
        } catch (e: SecurityException) {
            onError(e)
        }
    }
}



