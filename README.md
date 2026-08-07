# Inertia example apps

The same demo app, built three times — once per Inertia runtime. Four tabs (Home, Gallery,
Activity, Profile), the same cards, the same 300pt content column, and the same Inertia ids
(`card0`, `card1`, `person`, `homeCard`, `galleryFeature`, `activityStats`, `profileAvatar`)
in all three. One animation file drives all of them, which is the point: author keyframes
once in the editor, and SwiftUI, Compose and React play the same tracks on their own clocks.

Use these apps to try the editor without wiring up your own project, or as a reference for
how `InertiaContainer` / `Inertia` are meant to sit in a real view hierarchy.

| Path | Runtime | What it is |
| --- | --- | --- |
| `InertiaDemo/` | SwiftUI | `DemoApp.xcodeproj`, two schemes (editor / release) |
| `InertiaDemoCompose/DemoApp/` | Jetpack Compose | Gradle project, module `:app` |
| `InertiaDemoReact/inertia-demo-react-ts/` | React 18 + TypeScript | Create React App |
| `demo.inertia/` | — | The Inertia *project folder* the editor opens |

`demo.inertia/` is not source you build. It holds `meta.json` (project title and framework)
and `animations/animation.inertia`, the keyframe file the editor reads and writes. Each app
keeps its own copy of that file for standalone playback — see [Standalone
playback](#standalone-playback).

## How the pieces connect

The Inertia editor is a macOS app (built from `../editor`). It runs a WebSocket server on
`127.0.0.1:8070`. An app running in **dev mode** dials that server, reports its tagged view
hierarchy, and receives schema updates as you drag and scrub — so the thing you are animating
is the real running view, not a preview of it.

How the editor sees each runtime differs:

- **SwiftUI** — attaches to a booted iOS Simulator and streams its frames.
- **Compose** — attaches to a running Android emulator over `adb`, and installs the
  `adb reverse tcp:8070 tcp:8070` tunnel itself so `127.0.0.1` inside the emulator reaches
  your Mac. (`app/src/main/res/xml/network_security_config.xml` is what permits the
  cleartext connection.)
- **React** — loads your dev server (`http://localhost:3000`) in a web view.

In **release mode** none of that runs: the container loads the animation file itself and
plays it on the platform's own clock.

## Prerequisites

| For | You need |
| --- | --- |
| Editor | macOS, Xcode |
| SwiftUI demo | Xcode + an iOS Simulator; SSH access to `github.com/hpennington/Inertia` (the Swift package is pinned to an SSH remote in `Package.resolved`) |
| Compose demo | JDK 11+, Android SDK with platform-tools on `PATH` or `ANDROID_HOME` set, and an emulator. Pulls `com.github.hpennington:inertia-compose` from JitPack |
| React demo | Node 18+. Pulls `inertia-react` from npm |

## Running with the editor

1. Launch the editor, choose **Open Project**, and pick `example/demo.inertia`.
2. Start the app for the runtime you want (below), on a simulator/emulator/dev server that
   is already up.
3. The app appears in the editor's hierarchy tree; select a tagged view, drop keyframes,
   scrub. Saving writes back to `demo.inertia/animations/animation.inertia`.

Each app keys its container on the selected tab — `hierarchyId: "animation_\(selectedTab)"`
— so the editor only lists the actionables on the screen that is currently up. Switch tabs
in the app and the tree follows.

### SwiftUI

Open `InertiaDemo/DemoApp.xcodeproj` and run the **DemoAppInertiaEditor** scheme on a
simulator. That scheme defines the `INERTIA_EDITOR` compilation condition, which is what
`AppEnvironment.isInertiaEditor` in `InertiaDemoApp.swift` reads and passes as `dev:` to the
container in `ContentView.swift`. The plain **DemoApp** scheme is the release build.

### Jetpack Compose

Boot an emulator, then:

```bash
cd InertiaDemoCompose/DemoApp
./gradlew installDebug
```

Launch it from the emulator's launcher (or `adb shell am start -n
com.inertiagraphics.demoapp/.MainActivity`). `MainActivity.kt` hardcodes `dev = true` and
`baseURL = "ws://127.0.0.1:8070"`, so the debug build always looks for the editor.

Note `settings.gradle.kts` has a commented-out `includeBuild` that swaps the published
JitPack artifact for `../../../runtime-compose`. Uncomment it when you are changing the
Compose runtime alongside the demo.

### React

```bash
cd InertiaDemoReact/inertia-demo-react-ts
npm install
npm start
```

CRA serves on port 3000, which is the URL the editor's web view expects. Dev mode is on
unless `REACT_APP_INERTIA_DEV=false`.

## Standalone playback

Without the editor each runtime loads the animation for itself, from a different place:

| Runtime | Reads from | On a missing/bad file |
| --- | --- | --- |
| SwiftUI | `animation.inertia` bundled in the target | Traps during init — `[]` is valid, absent is a crash |
| Compose | `app/src/main/assets/animation.inertia` | Logs an error, views stay at their layout positions |
| React | `baseURL` over HTTP | Logs an error, views stay put |

So after authoring, copy what the editor wrote into the app you are shipping:

```bash
cp demo.inertia/animations/animation.inertia InertiaDemo/animation.inertia
cp demo.inertia/animations/animation.inertia \
   InertiaDemoCompose/DemoApp/app/src/main/assets/animation.inertia
```

For React, serve the animations folder and point the app at it:

```bash
cd demo.inertia/animations && python3 serve_animations.py   # port 8000, CORS wide open
```

```bash
REACT_APP_INERTIA_DEV=false REACT_APP_INERTIA_BASE_URL=http://localhost:8000 npm start
```

For SwiftUI, run the **DemoApp** scheme; for Compose, the app is dev-mode-only as written —
flip `dev` to `false` in `DemoRoot()` to play from `assets/`.

## Prebuilt bundles

The editor can install a build onto a simulator or emulator rather than you running it from
an IDE. The helper scripts one directory up produce those artifacts:

```bash
../scripts/build_ios.sh       # simulator .app  → ~/Downloads
../scripts/build_android.sh   # debug .apk      → ~/InertiaStorage
```

## Troubleshooting

- **The app runs but the editor's tree is empty.** The app is not connected. Check the app
  is in dev mode, that the editor is open with a project loaded, and that nothing else holds
  port 8070.
- **Compose connects on a device but not the emulator (or vice versa).** `127.0.0.1:8070`
  relies on the reverse tunnel; the stock emulator's route to the host is `10.0.2.2`. Both
  are allowed in `network_security_config.xml` — swap the `baseURL` if the tunnel is not up.
- **Motion looks different between runtimes.** Expected. SwiftUI fits a cubic spline across
  the whole track and can overshoot a keyframe; Compose and React solve each segment with a
  cubic ease-in-out and never do. The poses *at* keyframes are identical.

See the [top-level README](../README.md) and the [user
guides](https://hpennington.github.io/Inertia/) for the file format, the API side by side,
and the full list of differences between runtimes.
