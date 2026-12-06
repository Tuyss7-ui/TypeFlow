import UIKit
import SwiftUI

final class KeyboardViewController: UIInputViewController {
    private var hostingController: UIHostingController<KeyboardView>?
    private var timer: Timer?
    private var characters: [Character] = []
    private var currentIndex = 0
    private var isPaused = false

    override func viewDidLoad() {
        super.viewDidLoad()
        let keyboard = KeyboardView(
            onStart: { [weak self] in self?.startTyping() },
            onPause: { [weak self] in self?.pauseTyping() },
            onResume: { [weak self] in self?.resumeTyping() },
            onStop: { [weak self] in self?.stopTyping() },
            onNextKeyboard: { [weak self] in self?.advanceToNextInputMode() }
        )
        let host = UIHostingController(rootView: keyboard)
        hostingController = host
        addChild(host)
        view.addSubview(host.view)
        host.view.translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activate([
            host.view.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            host.view.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            host.view.topAnchor.constraint(equalTo: view.topAnchor),
            host.view.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
        host.didMove(toParent: self)
        view.backgroundColor = UIColor(red: 0.96, green: 0.97, blue: 0.99, alpha: 1)
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        stopTyping()
    }

    private func startTyping() {
        stopTyping()
        characters = Array(TypeFlowStore.draftText)
        currentIndex = 0
        isPaused = false
        typeNextCharacter()
    }

    private func typeNextCharacter() {
        guard !isPaused, currentIndex < characters.count else {
            if currentIndex >= characters.count { stopTyping() }
            return
        }
        textDocumentProxy.insertText(String(characters[currentIndex]))
        currentIndex += 1
        let delay = max(TypeFlowStore.delayMilliseconds, 1)
        timer = Timer.scheduledTimer(withTimeInterval: Double(delay) / 1000.0, repeats: false) { [weak self] _ in
            self?.typeNextCharacter()
        }
    }

    private func pauseTyping() {
        isPaused = true
        timer?.invalidate()
        timer = nil
    }

    private func resumeTyping() {
        guard isPaused else { return }
        isPaused = false
        typeNextCharacter()
    }

    private func stopTyping() {
        timer?.invalidate()
        timer = nil
        characters = []
        currentIndex = 0
        isPaused = false
    }
}
