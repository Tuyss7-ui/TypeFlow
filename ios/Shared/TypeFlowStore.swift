import Foundation

enum TypeFlowStore {
    static let appGroup = "group.com.typeflow.shared"
    private static let textKey = "draftText"
    private static let delayKey = "delayMilliseconds"

    private static var defaults: UserDefaults? {
        UserDefaults(suiteName: appGroup)
    }

    static var draftText: String {
        get { defaults?.string(forKey: textKey) ?? "" }
        set { defaults?.set(newValue, forKey: textKey) }
    }

    static var delayMilliseconds: Int {
        get {
            let value = defaults?.integer(forKey: delayKey) ?? 0
            return min(max(value, 0), 1000)
        }
        set { defaults?.set(min(max(newValue, 0), 1000), forKey: delayKey) }
    }
}
