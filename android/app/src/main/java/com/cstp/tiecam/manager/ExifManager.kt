package com.cstp.tiecam.manager

import androidx.exifinterface.media.ExifInterface
import java.text.SimpleDateFormat
import java.util.*

object ExifManager {
    fun injectExif(
        filePath:  String,
        latitude:  Double?,
        longitude: Double?,
        altitude:  Double?,
        bearing:   Float?,
        label:     String,
    ) {
        try {
            val exif = ExifInterface(filePath)

            exif.setAttribute(ExifInterface.TAG_IMAGE_DESCRIPTION, label)
            exif.setAttribute(ExifInterface.TAG_SOFTWARE, "CSTP TieCam")
            exif.setAttribute(ExifInterface.TAG_USER_COMMENT, label)
            exif.setAttribute(
                ExifInterface.TAG_DATETIME_ORIGINAL,
                SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).format(Date())
            )

            if (latitude != null && longitude != null) exif.setLatLong(latitude, longitude)
            if (altitude != null) exif.setAltitude(altitude)
            if (bearing  != null) {
                exif.setAttribute(ExifInterface.TAG_GPS_IMG_DIRECTION,
                    "${(bearing * 100).toInt()}/100")
                exif.setAttribute(ExifInterface.TAG_GPS_IMG_DIRECTION_REF, "M")
            }

            exif.saveAttributes()
        } catch (e: Exception) { e.printStackTrace() }
    }
}
