import Foundation
import CoreLocation

struct Shot: Identifiable {
    let id = UUID()
    let label: String
    let fileName: String
}

struct CapturedPhoto: Identifiable {
    let id = UUID()
    let shot: Shot
    let imageData: Data
    let coordinate: CLLocationCoordinate2D?
    let altitude: Double?
    let heading: Double?
    let timestamp: Date
}

class AppState: ObservableObject {
    @Published var sequence: [Shot] = []
    @Published var currentIndex: Int = 0
    @Published var capturedPhotos: [CapturedPhoto] = []

    var currentShot: Shot? {
        guard currentIndex < sequence.count else { return nil }
        return sequence[currentIndex]
    }

    var progress: String { "\(currentIndex)/\(sequence.count)" }

    func loadDefaultSequence() {
        sequence = [
            Shot(label: "Center of Section", fileName: "CTR"),
            Shot(label: "NE Corner",         fileName: "NEC"),
            Shot(label: "NW Corner",         fileName: "NWC"),
            Shot(label: "SE Corner",         fileName: "SEC"),
            Shot(label: "SW Corner",         fileName: "SWC"),
            Shot(label: "N 1/4 Corner",      fileName: "N14"),
            Shot(label: "S 1/4 Corner",      fileName: "S14"),
            Shot(label: "E 1/4 Corner",      fileName: "E14"),
            Shot(label: "W 1/4 Corner",      fileName: "W14"),
        ]
        currentIndex = 0
    }

    func skipShot() {
        guard currentIndex < sequence.count - 1 else { return }
        currentIndex += 1
    }

    func addPhoto(_ photo: CapturedPhoto) {
        capturedPhotos.append(photo)
        if currentIndex < sequence.count - 1 { currentIndex += 1 }
    }

    func reset() {
        currentIndex = 0
        capturedPhotos = []
    }
}
