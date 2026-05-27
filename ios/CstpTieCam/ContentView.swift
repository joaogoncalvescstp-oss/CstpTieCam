import SwiftUI

struct MainView: View {
    @StateObject private var appState = AppState()
    @StateObject private var locationManager = LocationManager()
    @StateObject private var cameraManager = CameraManager()

    @State private var showCamera = false
    @State private var showGallery = false

    var body: some View {
        ZStack {
            background
            VStack(spacing: 0) {
                header
                Spacer()
                shotLabel
                Spacer()
                bottomBar
            }
        }
        .preferredColorScheme(.dark)
        .onAppear {
            appState.loadDefaultSequence()
            locationManager.requestPermission()
            cameraManager.checkPermissionAndSetup()
        }
        .fullScreenCover(isPresented: $showCamera) {
            cameraScreen
        }
        .fullScreenCover(isPresented: $showGallery) {
            GalleryView(photos: appState.capturedPhotos, isPresented: $showGallery)
        }
    }

    private var background: some View {
        LinearGradient(
            stops: [
                .init(color: Color(red: 0.137, green: 0.404, blue: 0.827).opacity(0.6), location: 0),
                .init(color: Color(red: 0.027, green: 0.114, blue: 0.286),             location: 1),
            ],
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
        .ignoresSafeArea()
    }

    private var header: some View {
        HStack(spacing: 10) {
            RoundedRectangle(cornerRadius: 8)
                .fill(Color.white.opacity(0.18))
                .frame(width: 44, height: 44)
                .overlay(
                    Text("TC")
                        .font(.system(size: 14, weight: .black))
                        .foregroundColor(.white)
                )
            Text("PLSS One Shot")
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.white)
            Spacer()
            Text(appState.progress)
                .font(.system(size: 13, weight: .medium, design: .rounded))
                .foregroundColor(.white.opacity(0.65))
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(Color.white.opacity(0.15))
        .overlay(alignment: .bottom) {
            Rectangle().fill(Color.white.opacity(0.4)).frame(height: 0.5)
        }
    }

    private var shotLabel: some View {
        VStack(spacing: 6) {
            if let shot = appState.currentShot {
                Text(shot.label)
                    .font(.system(size: 28, weight: .heavy))
                    .foregroundColor(.white)
                    .shadow(color: .black.opacity(0.35), radius: 8)
                    .multilineTextAlignment(.center)
                Text(shot.fileName)
                    .font(.system(size: 12, design: .monospaced))
                    .foregroundColor(.white.opacity(0.5))
                Text(locationManager.headingDescription)
                    .font(.system(size: 17, weight: .semibold))
                    .foregroundColor(Color(red: 0.204, green: 0.780, blue: 0.349))
                    .padding(.top, 2)
            } else {
                Text("All shots complete!")
                    .font(.system(size: 24, weight: .bold))
                    .foregroundColor(.white)
                Image(systemName: "checkmark.circle.fill")
                    .font(.system(size: 48))
                    .foregroundColor(Color(red: 0.204, green: 0.780, blue: 0.349))
                    .padding(.top, 8)
            }
        }
        .padding(.horizontal, 24)
        .animation(.spring(response: 0.3, dampingFraction: 0.7), value: appState.currentIndex)
    }

    private var bottomBar: some View {
        HStack(alignment: .bottom, spacing: 8) {
            navBtn(icon: "photo.stack",          label: "Gallery") { showGallery = true }
            navBtn(icon: "forward.fill",          label: "Skip")    { appState.skipShot() }

            Button { showCamera = true } label: {
                ZStack {
                    Circle()
                        .fill(Color(red: 0.137, green: 0.404, blue: 0.827))
                        .frame(width: 80, height: 80)
                        .shadow(color: Color(red: 0.137, green: 0.404, blue: 0.827).opacity(0.5), radius: 14)
                    Image(systemName: "camera.fill")
                        .font(.system(size: 28))
                        .foregroundColor(.white)
                }
            }
            .offset(y: -16)
            .disabled(appState.currentShot == nil)

            navBtn(icon: "arrow.counterclockwise", label: "Reset") {
                appState.reset()
                appState.loadDefaultSequence()
            }
            navBtn(icon: "square.and.arrow.up",   label: "Export") { exportAll() }
        }
        .padding(.horizontal, 16)
        .padding(.bottom, 12)
        .padding(.top, 8)
        .background(Color(red: 0.027, green: 0.114, blue: 0.286).opacity(0.55))
        .overlay(alignment: .top) {
            Rectangle().fill(Color.white.opacity(0.18)).frame(height: 0.5)
        }
    }

    private func navBtn(icon: String, label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 3) {
                Image(systemName: icon).font(.system(size: 22))
                Text(label).font(.system(size: 11, weight: .bold))
            }
            .foregroundColor(Color(red: 0.137, green: 0.404, blue: 0.827))
            .frame(width: 72, height: 62)
            .background(Color.white)
            .cornerRadius(16)
        }
    }

    @ViewBuilder
    private var cameraScreen: some View {
        if let shot = appState.currentShot {
            CameraView(
                cameraManager: cameraManager,
                locationManager: locationManager,
                shot: shot,
                onCapture: { rawData in
                    let data = ExifManager.injectExif(
                        into: rawData,
                        coordinate: locationManager.coordinate,
                        altitude: locationManager.altitude,
                        heading: locationManager.compassHeading,
                        label: shot.label
                    )
                    appState.addPhoto(CapturedPhoto(
                        shot: shot,
                        imageData: data,
                        coordinate: locationManager.coordinate,
                        altitude: locationManager.altitude,
                        heading: locationManager.compassHeading,
                        timestamp: Date()
                    ))
                    showCamera = false
                },
                onSkip: {
                    appState.skipShot()
                    showCamera = false
                },
                onDismiss: { showCamera = false }
            )
        }
    }

    private func exportAll() {
        let images = appState.capturedPhotos.compactMap { UIImage(data: $0.imageData) }
        guard !images.isEmpty else { return }
        let av = UIActivityViewController(activityItems: images, applicationActivities: nil)
        guard
            let scene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
            let root = scene.windows.first?.rootViewController
        else { return }
        root.present(av, animated: true)
    }
}
