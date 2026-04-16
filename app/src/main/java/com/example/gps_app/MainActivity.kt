package com.example.gps_app

import android.content.Context
import android.content.pm.PackageManager
import android.location.GnssStatus
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity(), LocationListener {

    private lateinit var locationManager: LocationManager
    private lateinit var gnssCallback: GnssStatus.Callback

    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private val providersList = ArrayList<String>()

    private lateinit var latitudeView: TextView

    private lateinit var longitudeView: TextView
    private lateinit var altitudeView: TextView
    private lateinit var accuracyView: TextView

    private lateinit var speedView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        listView = findViewById(R.id.providers_list)
        latitudeView = findViewById(R.id.tvLatitude)
        longitudeView = findViewById(R.id.tvLongitude)
        altitudeView = findViewById(R.id.tvAltitude)
        accuracyView = findViewById(R.id.tvAccuracy)
        speedView = findViewById(R.id.tvSpeed)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, providersList)
        listView.adapter = adapter

        getVisibleSatellites()
    }

    fun getVisibleSatellites() {
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
        {
            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION), 1)
            return
        }

        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 3f, this)

        gnssCallback = object : GnssStatus.Callback() {
            override fun onSatelliteStatusChanged(status: GnssStatus) {
                super.onSatelliteStatusChanged(status)

                providersList.clear()

                for (i in 0 until status.satelliteCount) {
                    val constellation = when (status.getConstellationType(i)) {
                        GnssStatus.CONSTELLATION_GPS -> "GPS"
                        GnssStatus.CONSTELLATION_GLONASS -> "GLONASS"
                        GnssStatus.CONSTELLATION_BEIDOU -> "BEIDOU"
                        else -> "Unknown"
                    }

                    providersList.add(constellation)
                }

                adapter.notifyDataSetChanged()
            }
        }

        locationManager.registerGnssStatusCallback(gnssCallback, null)
    }

    override fun onLocationChanged(location: Location) {
        latitudeView.text = "Latitude: ${location.latitude}"
        longitudeView.text = "Longitude: ${location.longitude}"
        altitudeView.text = "Altitude: ${location.altitude}"
        accuracyView.text = "Accuracy: ${location.accuracy}"
        speedView.text = "Speed: ${location.speed}"
    }
}