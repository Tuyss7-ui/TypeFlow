import SwiftUI

struct KeyboardView: View {
    let onStart: () -> Void
    let onPause: () -> Void
    let onResume: () -> Void
    let onStop: () -> Void
    let onNextKeyboard: () -> Void

    @State private var running = false
    @State private var paused = false

    private let blue = Color(red: 37 / 255, green: 99 / 255, blue: 235 / 255)

    var body: some View {
        VStack(spacing: 12) {
            HStack {
                Text("TypeFlow")
                    .font(.system(size: 16, weight: .bold, design: .rounded))
                    .foregroundColor(blue)
                Spacer()
                Button(action: onNextKeyboard) {
                    Image(systemName: "globe")
                        .font(.system(size: 19))
                        .foregroundColor(.secondary)
                }
                .accessibilityLabel("Ganti keyboard")
            }

            Text(TypeFlowStore.draftText.isEmpty ? "Belum ada teks. Isi teks di aplikasi TypeFlow." : TypeFlowStore.draftText)
                .font(.system(size: 13))
                .foregroundColor(.primary)
                .frame(maxWidth: .infinity, minHeight: 54, alignment: .leading)
                .lineLimit(2)
                .padding(10)
                .background(Color.white)
                .clipShape(RoundedRectangle(cornerRadius: 10))

            HStack(spacing: 8) {
                Button {
                    onStart()
                    running = true
                    paused = false
                } label: {
                    Label("Mulai", systemImage: "play.fill")
                        .frame(maxWidth: .infinity)
                }
                .disabled(TypeFlowStore.draftText.isEmpty || running)
                .buttonStyle(KeyboardActionStyle(color: blue))

                Button {
                    if paused {
                        onResume()
                        paused = false
                    } else {
                        onPause()
                        paused = true
                    }
                } label: {
                    Label(paused ? "Lanjut" : "Jeda", systemImage: paused ? "play.fill" : "pause.fill")
                        .frame(maxWidth: .infinity)
                }
                .disabled(!running)
                .buttonStyle(KeyboardActionStyle(color: Color(red: 0.25, green: 0.55, blue: 0.95)))

                Button {
                    onStop()
                    running = false
                    paused = false
                } label: {
                    Image(systemName: "stop.fill")
                        .frame(width: 42)
                }
                .disabled(!running)
                .buttonStyle(KeyboardActionStyle(color: .red))
                .accessibilityLabel("Stop")
            }
        }
        .padding(12)
        .frame(maxWidth: .infinity)
        .background(Color(red: 0.96, green: 0.97, blue: 0.99))
    }
}

private struct KeyboardActionStyle: ButtonStyle {
    let color: Color

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 13, weight: .semibold))
            .foregroundColor(.white)
            .padding(.vertical, 11)
            .background(color.opacity(configuration.isPressed ? 0.72 : 1))
            .clipShape(RoundedRectangle(cornerRadius: 10))
    }
}
