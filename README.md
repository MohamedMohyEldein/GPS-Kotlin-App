# 📡 GPS Satellite Visibility App

An Android application that displays real-time GPS location data and visible GNSS satellite information using Android's `LocationManager` and `GnssStatus` APIs.

---

## 📱 Features

- Displays real-time **latitude, longitude, altitude, accuracy, and speed**
- Lists all **visible satellites** and their constellation type (GPS, GLONASS, BEIDOU)
- Requests `ACCESS_FINE_LOCATION` permission at runtime
- Updates satellite list dynamically via `GnssStatus.Callback`

---

## 🛰️ How It Works

### Location Updates
The app uses `LocationManager` with the `GPS_PROVIDER` to request location updates:

```kotlin
locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 3f, this)
```

| Parameter | Value | Meaning |
|-----------|-------|---------|
| `minTimeMs` | `1000` | Update at most every 1 second |
| `minDistanceM` | `3f` | Update only if moved 3 meters |

Location data is received via `onLocationChanged()` and shown across five `TextView` fields.

### Satellite Visibility
A `GnssStatus.Callback` is registered to receive satellite status updates:

```kotlin
gnssCallback = object : GnssStatus.Callback() {
    override fun onSatelliteStatusChanged(status: GnssStatus) {
        for (i in 0 until status.satelliteCount) {
            val constellation = when (status.getConstellationType(i)) {
                GnssStatus.CONSTELLATION_GPS     -> "GPS"
                GnssStatus.CONSTELLATION_GLONASS -> "GLONASS"
                GnssStatus.CONSTELLATION_BEIDOU  -> "BEIDOU"
                else                             -> "Unknown"
            }
            providersList.add(constellation)
        }
        adapter.notifyDataSetChanged()
    }
}
```

Each satellite's constellation type is extracted and displayed in a `ListView`.

---

## 🗂️ Project Structure

```
gps_app/
├── MainActivity.kt          # Main activity: location + GNSS logic
└── res/
    └── layout/
        └── activity_main.xml    # UI with TextViews + ListView
```

---

## 🔑 Permissions

Declared in `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
```

Requested at runtime in `getVisibleSatellites()` using `ActivityCompat.requestPermissions()`.

---

## 🧱 Key Classes Used

| Class | Purpose |
|---|---|
| `LocationManager` | Provides access to GPS and network location |
| `LocationListener` | Callback for location updates |
| `GnssStatus` | Holds current satellite status snapshot |
| `GnssStatus.Callback` | Fires when satellite visibility changes |
| `ArrayAdapter` | Binds satellite list to the `ListView` |

---

## ⚙️ Tech Stack

- **Language:** Kotlin
- **Min SDK:** 24 (Android 7.0) — required for `GnssStatus` API
- **Architecture:** Single Activity, no ViewModel
- **UI:** XML layout with programmatic adapter binding

---

## 🚀 Getting Started

1. Clone the repo
2. Open in **Android Studio**
3. Run on a **physical device** (emulators have limited GPS support)
4. Grant location permission when prompted
5. Go outside or near a window for satellite signal

---

## 📌 Notes

- `GnssStatus` requires API level 24+
- Satellite data is only meaningful on a real device with GPS hardware
- The app lists **all visible satellites**, not just the ones used for the fix
