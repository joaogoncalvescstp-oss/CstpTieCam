import SwiftUI
import AVFoundation

struct CameraPreviewView: UIViewRepresentable {
    let session: AVCaptureSession

    func makeUIView(context: Context) -> PreviewLayer {
        let v = PreviewLayer()
        v.videoPreviewLayer.session = session
        v.videoPreviewLayer.videoGravity = .resizeAspectFill
        return v
    }

    func updateUIView(_ uiView: PreviewLayer, context: Context) {}

    class PreviewLayer: UIView {
        override class var layerClass: AnyClass { AVCaptureVideoPreviewLayer.self }
        var videoPreviewLayer: AVCaptureVideoPreviewLayer {
            layer as! AVCaptureVideoPreviewLayer
        }
    }
}

struct CameraView: View {
    @ObservedObject var cameraManager: CameraManager
    @ObservedObject var locationManager: LocationManager
    let shot: Shot
    let onCapture: (Data) -> Void
    let onSkip: () -> Void
    let onDismiss: () -> Void

    @State private var isCapturing = false
    @State private var showFlash = false

    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()
            CameraPreviewView(session: cameraManager.session)
                .ignoresSafeArea()
            if showFlash {
                Color.white.ignoresSafeArea().allowsHitTesting(false)
            }
            VStack(spacing: 0) {
                topBar
                Spacer()
                bottomControls
            }
        }
        .onAppear {
            cameraManager.onPhotoCaptured = handleCapture
            cameraManager.startSession()
        }
        .onDisappear {
            cameraManager.stopSession()
        }
    }

    private var topBar: some View {
        HStack {
            Button(action: onDismiss) {
                Image(systemName: "xmark")
                    .font(.system(size: 18, weight: .semibold))
                    .foregroundColor(.white)
                    .padding(10)
                    .background(Color.black.opacity(0.45))
                    .clipShape(Circle())
            }
            Spacer()
            VStack(alignment: .trailing, spacing: 2) {
                Text(shot.label)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.white)
                Text(locationManager.headingDescription)
                    .font(.system(size: 12))
                    .foregroundColor(Color(red: 0.204, green: 0.780, blue: 0.349))
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .background(Color.black.opacity(0.45))
            .cornerRadius(12)
        }
        .padding(.horizontal, 16)
        .padding(.top, 8)
    }

    private var bottomControls: some View {
        HStack(spacing: 40) {
            iconBtn(icon: "forward.fill", label: "Skip", action: onSkip)

            Button(action: triggerCapture) {
                ZStack {
                    Circle()
                        .stroke(Color.white, lineWidth: 3)
                        .frame(width: 84, height: 84)
                    Circle()
                        .fill(Color(red: 0.137, green: 0.404, blue: 0.827))
                        .frame(width: 72, height: 72)
                }
            }
            .scaleEffect(isCapturing ? 1.18 : 1.0)
            .animation(.spring(response: 0.25, dampingFraction: 0.55), value: isCapturing)
            .disabled(isCapturing)

            iconBtn(icon: "house.fill", label: "Home", action: onDismiss)
        }
        .padding(.bottom, 52)
    }

    private func iconBtn(icon: String, label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 4) {
                Image(systemName: icon).font(.system(size: 20))
                Text(label).font(.system(size: 11, weight: .semibold))
            }
            .foregroundColor(.white)
            .frame(width: 68, height: 58)
            .background(Color.white.opacity(0.2))
            .cornerRadius(14)
        }
    }

    private func triggerCapture() {
        isCapturing = true
        cameraManager.capturePhoto()
    }

    private func handleCapture(_ data: Data) {
        withAnimation(.easeOut(duration: 0.08)) { showFlash = true }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.18) {
            withAnimation { showFlash = false }
            isCapturing = false
            onCapture(data)
        }
    }
}
