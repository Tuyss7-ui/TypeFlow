import SwiftUI

struct ContentView: View {
    @State private var draft = TypeFlowStore.draftText
    @State private var delay = Double(TypeFlowStore.delayMilliseconds)

    private let blue = Color(red: 37 / 255, green: 99 / 255, blue: 235 / 255)

    var body: some View {
        NavigationView {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("TYPEFLOW")
                            .font(.system(size: 13, weight: .bold, design: .rounded))
                            .tracking(2)
                            .foregroundColor(blue)
                        Text("Siapkan teksmu.")
                            .font(.system(size: 28, weight: .bold, design: .rounded))
                            .foregroundColor(Color(red: 23 / 255, green: 32 / 255, blue: 51 / 255))
                        Text("Teks akan tersedia di keyboard TypeFlow.")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                    }

                    VStack(alignment: .leading, spacing: 10) {
                        HStack {
                            Text("Editor teks").font(.headline)
                            Spacer()
                            Text("\(draft.count) karakter")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                        TextEditor(text: $draft)
                            .frame(minHeight: 190)
                            .padding(8)
                            .background(Color.white)
                            .overlay(RoundedRectangle(cornerRadius: 14).stroke(Color(red: 226 / 255, green: 232 / 255, blue: 240 / 255)))
                            .onChange(of: draft) { newValue in
                                TypeFlowStore.draftText = newValue
                            }
                        Button("Hapus teks") {
                            draft = ""
                            TypeFlowStore.draftText = ""
                        }
                        .foregroundColor(.red)
                    }

                    VStack(alignment: .leading, spacing: 12) {
                        HStack {
                            Text("Jeda antar karakter").font(.headline)
                            Spacer()
                            Text("\(Int(delay)) ms")
                                .font(.subheadline.monospacedDigit())
                                .foregroundColor(blue)
                        }
                        Slider(value: $delay, in: 0...1000, step: 10)
                            .tint(blue)
                            .onChange(of: delay) { value in
                                TypeFlowStore.delayMilliseconds = Int(value)
                            }
                        Text("Atur jeda sesuai kebutuhan. Nilai 0 berarti jeda minimum sistem.")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                    .padding(16)
                    .background(Color.white)
                    .clipShape(RoundedRectangle(cornerRadius: 16))

                    VStack(alignment: .leading, spacing: 8) {
                        Label("Aktifkan keyboard TypeFlow", systemImage: "keyboard")
                            .font(.headline)
                        Text("Buka Pengaturan iPhone → Umum → Keyboard → Papan Ketik → Tambah Papan Ketik Baru, lalu pilih TypeFlow.")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                    }
                    .padding(16)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Color(red: 239 / 255, green: 246 / 255, blue: 255 / 255))
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                }
                .padding(20)
            }
            .background(Color(red: 248 / 255, green: 250 / 255, blue: 252 / 255))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("TypeFlow").font(.headline)
                }
            }
        }
        .navigationViewStyle(StackNavigationViewStyle())
        .tint(blue)
    }
}
