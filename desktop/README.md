# TypeFlow Desktop 1.0.0

Windows desktop text workspace built with C# and WPF on .NET 10.

## Features
- Multiline text editor with spelling assistance from Windows.
- Character count based on Unicode text elements.
- Adjustable interval estimator from 0 to 1000 ms.
- Copy the prepared text to the Windows clipboard.
- Clear the current draft.
- Draft text is held in application memory only; no account, network calls, analytics, or permanent history.

## Important behavior
This desktop foundation is an editor and clipboard utility. It does not inject keystrokes into other applications, imitate human typing, or attempt to bypass monitoring or security controls. The interval is used only to estimate duration.

## Requirements
- Windows 10 version 22H2 or later.
- .NET 10 SDK to build from source.

## Build
From the repository root:

```powershell
dotnet build desktop/TypeFlow.Desktop/TypeFlow.Desktop.csproj -c Release
```

The executable is produced under `desktop/TypeFlow.Desktop/bin/Release/net10.0-windows/`.
