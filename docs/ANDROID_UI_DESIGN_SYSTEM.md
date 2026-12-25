# TypeFlow Android UI Design System

Status: proposal for Android 1.7.x and later  
Platform: native Android, Kotlin + Android SDK (minSdk 26)  
Implementation constraint: keep the existing native View-based architecture. Do not introduce a web view, React, Tailwind, Compose, or a third-party component framework as part of this visual refresh.

## Goals

- Make the editor the primary workflow and reduce visual noise.
- Keep the existing blue/white TypeFlow identity.
- Use consistent spacing, typography, surfaces, states, and iconography.
- Preserve accessibility, predictable input controls, and compatibility with Android 8+.
- Keep motion subtle and functional. Animation must never delay or block text input.

## Design tokens

Use the existing palette as the starting point:

| Token | Value | Use |
|---|---|---|
| Primary | `#2563EB` | Primary actions, selected navigation, links |
| Primary soft | `#60A5FA` | Secondary emphasis and slider thumb |
| Background | `#F8FAFC` | Screen background |
| Surface | `#FFFFFF` | Cards and input surfaces |
| Text primary | `#172033` | Headings and body text |
| Text secondary | `#64748B` | Supporting text |
| Border | `#E2E8F0` | Dividers and outlines |
| Success | `#16A34A` | Successful/ready state only |
| Danger | `#DC2626` | Stop/error/destructive state |

Spacing scale: 4, 8, 12, 16, 20, 24, 32 dp.  
Corner radii: 10 dp for inputs, 14 dp for buttons, 18 dp for cards, fully rounded only for compact status indicators.  
Touch targets: at least 48 x 48 dp.  
Typography: platform sans-serif; page title 23-24 sp, card title 15-16 sp, body 13-14 sp, metadata 11-12 sp. Respect user font-size preference in the editor.

## Screen structure

### Navigation

Keep three destinations: Beranda, Editor, Pengaturan. Use a stable bottom navigation bar with a clear selected state, readable labels, and consistent icons. Avoid Unicode symbols as icons; use one consistent outline icon family.

### Beranda

- Compact TypeFlow brand header and version.
- One primary card describing the main task, with a clear action to open Editor.
- Keyboard setup/status as a separate card with a state-specific action.
- Keep feature explanation short. Do not duplicate controls already available in Editor.

### Editor

- Make the text editor the largest and most visually prominent surface.
- Show character count near the editor title.
- Place Clear as a secondary/destructive action and require no confirmation for ordinary clearing, but make its effect clear.
- Group interval slider, current value, and estimated duration in one card.
- Show process status and progress with readable labels.
- Keep keyboard selection/help separate from text editing controls.
- Disable editor and interval controls while input is running or paused. A stopped/idle state restores editing.
- Restoring a draft must never start or resume input automatically.

### Pengaturan

Group preferences into clearly titled cards: editor appearance, updates/version, and privacy. State plainly when local draft persistence is disabled or enabled. Do not claim arbitrary editor text is automatically classified as sensitive.

## Component rules

- Cards: white surface, subtle 1 dp border, 18 dp radius, 16 dp internal padding.
- Primary action: blue filled surface with white label; one dominant primary action per section.
- Secondary action: light blue/white surface with blue label and visible boundary.
- Destructive action: red text or restrained red outline; do not use red for routine actions.
- Inputs: white surface, 1 dp border, clear focus state, minimum 48 dp control height.
- Sliders: show numeric value and endpoints; do not rely on color alone.
- Status: combine concise text with color; never communicate state by color alone.
- Empty state: explain what to do next, not just “Belum ada teks”.

## Iconography

Choose **Lucide** as the default icon source for the Android refresh. Tabler Icons is an acceptable alternative, but do not mix both families in one screen. Export only the individual SVG icons needed and convert them to Android VectorDrawable XML (or draw equivalent native vector assets). Keep icons monochrome, consistent in stroke weight, and decorative icons should not replace accessible text labels.

Suggested icon mapping:
- Beranda: house
- Editor: file-pen-line
- Pengaturan: settings
- Clear: trash-2
- Keyboard: keyboard
- Updates: refresh-cw
- Status ready: check-circle-2
- Running: play
- Paused: pause
- Stop: square

Check exact icon names against the chosen library release before importing assets.

## Motion and interaction

Use native Android animation APIs only. Motion is optional and should be restrained:
- 150-200 ms for selection and pressed-state feedback.
- 180-220 ms for small content transitions.
- Prefer alpha and small translation changes; avoid large spring/bounce effects.
- Respect system animation settings where practical.
- Do not animate character-by-character text entry in the editor.
- Do not add random delays, simulated typing behavior, or animations that change input timing.

## Reference repository usage

| Reference | Intended use | Not intended for |
|---|---|---|
| Penpot | Screen layouts, spacing, and component prototypes | Runtime dependency |
| Lucide | Primary icon source | Mixing multiple icon families |
| Tabler Icons | Alternative icon source | Adding a second icon set to the same UI |
| Uiverse Galaxy | Visual inspiration for restrained component details | Copying flashy effects into a productivity tool |
| Motion | Motion design principles | Adding the JavaScript Motion package to Android |
| screenshot-to-code | Exploring layout ideas from reference screenshots | Treating generated code as production-ready |
| daisyUI | Web UI reference only | Android native dependency |
| shadcn/ui | Component behavior and layout reference only | React dependency in the Android app |
| Onlook | Web visual editing reference only | Android native editor/runtime |

## Accessibility and quality checklist

- [ ] Every interactive control has a text label or accessible content description.
- [ ] Touch targets are at least 48 dp.
- [ ] Text remains readable at larger system font scales.
- [ ] Focus states are visible for keyboard and accessibility navigation.
- [ ] Selected, disabled, running, paused, success, and error states are distinguishable without color alone.
- [ ] Contrast is checked for primary, secondary, and muted text.
- [ ] Screen reader order follows the visual workflow.
- [ ] UI remains usable on narrow screens and Android 8+.
- [ ] No web-only dependency is added to the native Android app.
- [ ] Existing text-input, pause/resume, stop, and privacy behavior remains unchanged.

## Suggested implementation order

1. Add shared Android design tokens and reusable native UI helpers.
2. Replace Unicode navigation symbols with a consistent Lucide-derived vector icon set.
3. Refine the Editor screen first, then Beranda and Pengaturan.
4. Add only subtle native transitions after the static layout is stable.
5. Verify on Redmi 9T (Android 12 / MIUI 14) and an Android 8 emulator, including larger font scale and keyboard navigation.
6. Run unit tests and the Android debug build before considering the visual refresh complete.
