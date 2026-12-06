# TypeFlow iOS

Native iOS companion for TypeFlow Android. Minimum deployment target: iOS 15.0 (includes iPhone X, which supports iOS 16.7.x).

## Structure

- `TypeFlow/`: SwiftUI companion app and editor.
- `Keyboard/`: Custom Keyboard Extension.
- `Shared/`: App Group-backed text and delay settings.
- `project.yml`: XcodeGen project definition.

## Generate the Xcode project

Requires macOS with Xcode 14 or newer and XcodeGen:

```sh
cd ios
xcodegen generate
open TypeFlow.xcodeproj
```

Select a development Team for both targets, then use a unique App Group identifier in both entitlements files. The default group identifier is a placeholder and must be registered in the Apple Developer account.

## Build

Choose the TypeFlow scheme and an iOS 15+ simulator or a connected iPhone. A physical-device build requires Apple code signing. The app can be run in the simulator, but installing a keyboard extension on a physical iPhone requires signing and enabling it in Settings > General > Keyboard > Keyboards.

## Important iOS limitations

- iOS custom keyboards are not available in secure text fields and some system-controlled text fields.
- Some apps can reject third-party keyboards.
- The keyboard extension only inserts text into the currently focused field while it is active.
- The extension does not use network access or request Full Access.
- iOS does not allow an app to silently install or replace itself. Updates are distributed through Apple's supported distribution channels.

This is a source scaffold, not a signed IPA or App Store release. It must be built and tested with Xcode on macOS.
