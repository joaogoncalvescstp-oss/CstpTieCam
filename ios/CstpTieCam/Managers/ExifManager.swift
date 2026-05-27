import Foundation
import ImageIO
import CoreLocation

enum ExifManager {
    static func injectExif(
        into imageData: Data,
        coordinate: CLLocationCoordinate2D?,
        altitude: Double?,
        heading: Double?,
        label: String
    ) -> Data {
        guard
            let source = CGImageSourceCreateWithData(imageData as CFData, nil),
            let type   = CGImageSourceGetType(source)
        else { return imageData }

        let output = NSMutableData()
        guard let dest = CGImageDestinationCreateWithData(output, type, 1, nil) else {
            return imageData
        }

        let exif: [String: Any] = [
            kCGImagePropertyExifUserComment as String:      label,
            kCGImagePropertyExifDateTimeOriginal as String: isoDate(),
        ]
        let tiff: [String: Any] = [
            kCGImagePropertyTIFFSoftware as String:          "CSTP TieCam",
            kCGImagePropertyTIFFImageDescription as String:  label,
        ]

        var props: [String: Any] = [
            kCGImagePropertyExifDictionary as String: exif,
            kCGImagePropertyTIFFDictionary as String: tiff,
        ]

        if let coord = coordinate {
            var gps: [String: Any] = [
                kCGImagePropertyGPSLatitude as String:     abs(coord.latitude),
                kCGImagePropertyGPSLatitudeRef as String:  coord.latitude  >= 0 ? "N" : "S",
                kCGImagePropertyGPSLongitude as String:    abs(coord.longitude),
                kCGImagePropertyGPSLongitudeRef as String: coord.longitude >= 0 ? "E" : "W",
            ]
            if let alt = altitude {
                gps[kCGImagePropertyGPSAltitude as String]    = abs(alt)
                gps[kCGImagePropertyGPSAltitudeRef as String] = alt >= 0 ? 0 : 1
            }
            if let h = heading {
                gps[kCGImagePropertyGPSImgDirection as String]    = h
                gps[kCGImagePropertyGPSImgDirectionRef as String] = "M"
            }
            props[kCGImagePropertyGPSDictionary as String] = gps
        }

        CGImageDestinationAddImageFromSource(dest, source, 0, props as CFDictionary)
        guard CGImageDestinationFinalize(dest) else { return imageData }
        return output as Data
    }

    private static func isoDate() -> String {
        let f = DateFormatter()
        f.dateFormat = "yyyy:MM:dd HH:mm:ss"
        return f.string(from: Date())
    }
}
