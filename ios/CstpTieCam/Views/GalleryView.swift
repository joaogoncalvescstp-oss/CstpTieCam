import SwiftUI

struct GalleryView: View {
    let photos: [CapturedPhoto]
    @Binding var isPresented: Bool
    @State private var selectedIndex = 0

    var body: some View {
        ZStack {
            Color.black.opacity(0.96).ignoresSafeArea()
            VStack(spacing: 0) {
                toolbar
                if photos.isEmpty {
                    Spacer()
                    Text("No photos yet")
                        .foregroundColor(.white.opacity(0.35))
                        .font(.system(size: 17))
                    Spacer()
                } else {
                    photoCarousel
                    captionView
                    thumbnailStrip.padding(.top, 12)
                    Spacer()
                }
            }
        }
    }

    private var toolbar: some View {
        HStack {
            Button { isPresented = false } label: {
                Image(systemName: "xmark")
                    .font(.system(size: 18, weight: .semibold))
                    .foregroundColor(.white)
                    .padding(12)
            }
            Spacer()
            Text(photos.isEmpty ? "Gallery" : "\(selectedIndex + 1) / \(photos.count)")
                .foregroundColor(.white.opacity(0.65))
                .font(.system(size: 13, weight: .medium))
            Spacer()
            if !photos.isEmpty {
                Button(action: shareCurrentPhoto) {
                    Image(systemName: "square.and.arrow.up")
                        .font(.system(size: 18))
                        .foregroundColor(.white)
                        .padding(12)
                }
            } else {
                Color.clear.frame(width: 44, height: 44)
            }
        }
    }

    private var photoCarousel: some View {
        TabView(selection: $selectedIndex) {
            ForEach(Array(photos.enumerated()), id: \.offset) { idx, photo in
                if let img = UIImage(data: photo.imageData) {
                    Image(uiImage: img)
                        .resizable()
                        .scaledToFit()
                        .tag(idx)
                }
            }
        }
        .tabViewStyle(.page(indexDisplayMode: .never))
        .frame(height: UIScreen.main.bounds.height * 0.55)
    }

    @ViewBuilder
    private var captionView: some View {
        if selectedIndex < photos.count {
            let p = photos[selectedIndex]
            VStack(spacing: 3) {
                Text(p.shot.label)
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(.white)
                if let c = p.coordinate {
                    Text(String(format: "%.6f, %.6f", c.latitude, c.longitude))
                        .font(.system(size: 11, design: .monospaced))
                        .foregroundColor(.white.opacity(0.45))
                }
            }
            .padding(.top, 8)
        }
    }

    private var thumbnailStrip: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 6) {
                ForEach(Array(photos.enumerated()), id: \.offset) { idx, photo in
                    if let img = UIImage(data: photo.imageData) {
                        Button { selectedIndex = idx } label: {
                            Image(uiImage: img)
                                .resizable()
                                .scaledToFill()
                                .frame(width: 58, height: 58)
                                .clipShape(RoundedRectangle(cornerRadius: 6))
                                .overlay(
                                    RoundedRectangle(cornerRadius: 6)
                                        .stroke(
                                            idx == selectedIndex
                                                ? Color(red: 0.945, green: 0.706, blue: 0.204)
                                                : Color.clear,
                                            lineWidth: 2
                                        )
                                )
                        }
                    }
                }
            }
            .padding(.horizontal, 16)
        }
    }

    private func shareCurrentPhoto() {
        guard selectedIndex < photos.count,
              let img = UIImage(data: photos[selectedIndex].imageData) else { return }
        let av = UIActivityViewController(activityItems: [img], applicationActivities: nil)
        guard
            let scene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
            let root  = scene.windows.first?.rootViewController
        else { return }
        root.present(av, animated: true)
    }
}
