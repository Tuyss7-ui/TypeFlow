# TypeFlow Code Audit Log

**Branch:** docs/transparency-and-research-spec  
**Scope:** Static review of Android IME implementation. This is a focused review, not an exhaustive security verification.

| Area / finding | Decision | Reason |
|---|---|---|
| InputMethodService and InputConnection.commitText() | KEEP | Standard Android IME input path; no browser event spoofing. |
| Handler.postDelayed() and configured interval | KEEP | Scheduling and UI responsiveness; no evidence it is used to mimic human timing. |
| Sensitive-field checks | KEEP | Prevents automated insertion into password fields. |
| Focus/package/field identity checks | KEEP | Stops input when the selected target changes. |
| UnicodeText.splitGraphemes() | KEEP | Character integrity for emoji and combined Unicode sequences. |
| Browser isTrusted manipulation | NOT PRESENT IN REVIEWED FILES | No code found in inspected IME source; browser trust state is browser-controlled. |
| Stealth / anti-detect / bypass hooks | NOT PRESENT IN REVIEWED FILES | No such feature found in inspected IME source. |
| Target-site detector inspection | OUT OF SCOPE | TypeFlow does not introspect private target detection logic. |

## Review limitations

Reviewed files include TypeFlowImeService.kt, TypeFlowState.kt, MainActivity.kt, and method.xml on the base branch. A full repository-wide keyword scan and physical-device validation remain necessary. Findings above are not proof that every repository revision or dependency is free of such code.
