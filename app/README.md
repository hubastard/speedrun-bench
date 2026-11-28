# Speedrun Bench

An app made to be tested: a React Native (Expo) app whose screens cover what flows do in real
apps, and the flows that drive it. It is both speedrun's regression suite (every command and
selector speedrun supports, on Android and iOS, with the same flow files) and a benchmark
against Maestro on hard, real-world screens.

## What's in it

| Area | Screens | What the flows exercise |
|---|---|---|
| Sign in | Onboarding pager, phone number (formatted as typed), one-time code (one box per digit), "Welcome back" (keychain) | `swipe`, `inputText`, `eraseText`, `runFlow` conditions, a popup that hides the screen behind it, `clearState` vs `clearKeychain` |
| Home | A ticker that never stops, spinning story rings, a skeleton loader, a banner that pushes the feed down, likes, pull to refresh, more posts at the end | Endless animations, `doubleTapOn`, `scrollUntilVisible` with loading, `swipe` to refresh |
| Shop | Debounced search, category chips, product page (photo carousel, color, size, quantity, gift wrap), cart (swipe to remove, a promo code that fails once), checkout (keyboard over a sticky footer), confirmation with confetti | `pressKey`, `selected`/`checked`/`enabled`, `repeat`, `retry`, `hideKeyboard`, `copyTextFrom`, `inputRandom*`, popups after an order |
| Chats | A bot that "types" (bouncing dots) before answering, a long-press menu, double tap to react | `longPressOn`, `doubleTapOn`, `setClipboard`, `pasteText`, `tapOn` at a point |
| Profile | Edit form (validation on blur), settings (switches, a native alert, a long list), PIN on a custom keypad under a loading overlay for its first 1.5 s | Native alerts, keypads, a layout that moves under the keypad, a see-through overlay that takes the taps |
| Lab | One screen per kind of animation, gestures, selectors, inputs and keys, device APIs, and one in the platform's own UI toolkit (Jetpack Compose, SwiftUI) | See below |

The lab:

- **Animations**: a still screen, then a Reanimated loop, `Animated` loops (native driver and
  JavaScript), Lottie, a spinner, a ticker (100 ms), a number changing every frame, a marquee,
  skeletons, an auto-advancing carousel, a progress bar, confetti, a button that turns on late,
  a layout shift, a busy JavaScript thread. Each has a Tap button and its count.
- **Gestures**: swipe in four directions, tap at a point of an element, single / double / long
  press. **Drag and scroll**: a slider, drag and drop, a horizontal list, a 500-row list with
  sticky headers.
- **Selectors**: `index`, `below`, `above`, `leftOf`, `childOf`, `containsChild`,
  `containsDescendants`, `enabled`, `selected`, `checked`, `focused`, `optional`; texts with
  non-breaking spaces and line breaks for Java's regex syntax (`\u00A0`, `(?s)`), a "Show
  more" toggle that its own tap moves down, and on Android a Toast.
- **Inputs and keys**: Enter, Backspace, Android's back button, erasing, copy and paste, random
  text, a draft that survives `stopApp` / `killApp` (not `clearState`).
- **Keyboard taps**: a field and a button in a `ScrollView` left at React Native's default
  `keyboardShouldPersistTaps`, which takes a tap as the one that dismisses the keyboard until
  JavaScript has heard it go ([#26](https://github.com/hubastard/speedrun/issues/26): the tap
  after `hideKeyboard`, on Android).
- **Device**: launch arguments, location (`setLocation`, `travel`), permissions
  (`setPermissions`), photos (`addMedia`), orientation, dark mode, airplane mode (Android),
  app lifecycle (`pressKey: Home`, `stopApp`, `killApp`), screenshots and recordings.
- **Native UI** (`modules/native-lab`): the same screen in Jetpack Compose on Android and in
  SwiftUI on iOS, with the same texts and ids, outside React Native. Compose sends test tools
  no accessibility events, so a node past the first ~50 of a read can stay as a tool cached
  it: below 120 numbers, a count that changes, a line shown and hidden, and a progress
  indicator that comes and goes, all in boxes that never resize. SwiftUI animates on its own
  clock and decides itself what takes a touch: a button that springs in, a loading overlay
  that takes the taps for 1.5 s. And a lazy list, scrolled to its 80th row, and a form whose
  second text field takes the focus from a tap, its third's test tag on a column around it
  with a label (Compose BOM 2026.05.01, Material 3 1.5.0-alpha18; the first field takes the
  focus on entry).
- **Transitions**: a list closing as React Navigation's JavaScript stack closed a screen before
  version 7, the JavaScript thread busy for 800 ms after the choice: the tree shows the form
  at once, while the faded-out list still takes the touches (Android) or nothing does (iOS),
  where the amount field is. The second choice starts all that after 150 ms of idle
  JavaScript, as a navigation's steps can come apart. And a field under a see-through layer
  that takes its first touch, nothing changing: a lost tap, the amount field keeping the focus.

## Running it

```sh
./bench.sh install ios        # or android: the prebuilt app for this checkout, installed
./bench.sh build ios          # or build it yourself (Node): expo prebuild, a Release build
./bench.sh test ios           # the suite with speedrun
./bench.sh compare ios        # speedrun, then Maestro: results/ios.md
./bench.sh maestro ios        # Maestro alone, merged with speedrun's last results
./bench.sh table ios          # results/ios.md again, from the last results
./bench.sh test ios flows/chat.yaml        # one flow
```

`bench.sh` uses the booted simulator or the first adb device (`DEVICE=<id>` picks one). For
Android numbers, shut the iOS simulator down first (`../../speedrun --stop-agent`, then
`xcrun simctl shutdown all`): an emulator next to a simulator runs short of memory.

## Results

`./bench.sh compare android` and `./bench.sh compare ios` (or `./bench.sh test`, against
Maestro's last results). A failed flow's time stops at its failure; ~: what it would have taken
had it finished the flow, estimated as Maestro's time up to the failing step, then speedrun's
time for the rest of the flow at Maestro's pace on that flow so far (`bench.sh` computes it from
both tools' per-command times). Maestro's rows are from its 2026-10-27 run; the drag and
onboarding flows changed after it (sideways `scrollUntilVisible`), and its rows for them were
measured again on their own, the same day. The popups flow gained checks for popups that never
show on 2026-10-31 (7 s in either tool): its rows are from before. These tables come from
[`../results`](../results), written again on every full run, where each flow's time in
Speedrun's last runs is too; this README takes them when Speedrun ships a version.

<!-- results:app-android -->
Speedrun v0.4.12 on 2026-11-11 and Maestro 2.11 on 2026-10-27, on Apple M1 Pro (16 GB) with the Medium_Phone emulator (Android 17):

| Flow (android) | Speedrun | Maestro | Speedup |
|---|---:|---:|---:|
| A JavaScript stack's screen closing while the JavaScript thread is busy | 7 s | – |  |
| A remembered account survives clearState on iOS, but not clearKeychain | 10 s | 34 s | 3.4x |
| Buy twice, with search, options, a promo code that fails once and the popups after | 54 s | 232 s | 4.3x |
| Cart lines, steppers and swipe to remove | 15 s | 75 s | 5.0x |
| Chat with the bot, long press and double tap a message, paste, quick replies | 17 s | 76 s | 4.5x |
| Confetti, a button that turns on late, a layout shift, a busy JavaScript thread | 12 s | 66 s | 5.5x |
| Dark mode, screenshots and a recording | 7 s | 48 s | 7.4x |
| Deep links to a product, a lab screen and the cart | 25 s | 36 s | 1.4x |
| Drag a slider and a card, scroll sideways, a long list with sticky headers | 17 s | 50 s ✗ (~60 s) | ~3.5x |
| Edit the profile, change settings, set a PIN, sign out | 22 s | 150 s | 6.9x |
| Elements told apart by place (index, relative, parent, child) and by state | 22 s | 62 s | 2.8x |
| Feed with a ticker, stories, likes, a double tap, more posts and pull to refresh | 30 s | 82 s ✗ (~125 s) | ~4.2x |
| Launch arguments, location, permissions, photos, orientation, app lifecycle, airplane mode | 24 s | 73 s | 3.1x |
| Native UI (Jetpack Compose, SwiftUI): texts that change, views that come and go, a spring, a loading overlay, a lazy list | 17 s | – |  |
| Onboarding pages, and no onboarding on the next launch | 5 s | 28 s ✗ (~24 s) | ~5.1x |
| Popups that come one after another (native modals, a sheet) | 29 s | 56 s | 1.9x |
| Scripts, env, conditions, repeat and retry | 12 s | 37 s | 3.2x |
| Sign in with a phone number and a code, a wrong one first | 8 s | 40 s | 4.8x |
| Swipes in four directions, taps at a point, single, double and long press | 7 s | 44 s | 6.0x |
| Taps on screens that never stop moving | 37 s | 1450 s | 39.1x |
| Typing, keys, erasing, copy and paste, random text, a draft kept across restarts | 25 s | 159 s | 6.3x |
| **All flows** | **401 s** | **2798 s** | **7.0x** |
| **Flows both passed (16)** | **326 s** | **2638 s** | **8.1x** |
| **All flows, Maestro's failures estimated** | **401 s** | **~2847 s** | **~7.1x** |
| **Wall clock** | **402 s** | **2816 s** | **7.0x** |

Passed: Speedrun 21/21, Maestro 16/19. ✗: failed (its time up to the failure); ~: estimated, had Maestro finished the flow.
<!-- /results:app-android -->

<!-- results:app-ios -->
Speedrun on 2026-10-29 (`--animations off`) and Maestro 2.11 on 2026-10-27, on Apple M1 Pro (16 GB) with the iPhone 17 Pro simulator (iOS 26.2):

| Flow (ios) | Speedrun | Maestro | Speedup |
|---|---:|---:|---:|
| A remembered account survives clearState on iOS, but not clearKeychain | 18 s | 78 s | 4.3x |
| Buy twice, with search, options, a promo code that fails once and the popups after | 70 s | 73 s ✗ (~270 s) | ~3.9x |
| Cart lines, steppers and swipe to remove | 19 s | 51 s ✗ (~98 s) | ~5.2x |
| Chat with the bot, long press and double tap a message, paste, quick replies | 23 s | 59 s ✗ (~81 s) | ~3.5x |
| Confetti, a button that turns on late, a layout shift, a busy JavaScript thread | 15 s | 70 s ✗ (~68 s) | ~4.5x |
| Dark mode, screenshots and a recording | 9 s | 45 s | 5.0x |
| Deep links to a product, a lab screen and the cart | 27 s | 43 s | 1.6x |
| Drag a slider and a card, scroll sideways, a long list with sticky headers | 39 s | 60 s ✗ (~160 s) | ~4.1x |
| Edit the profile, change settings, set a PIN, sign out | 30 s | 86 s ✗ (~137 s) | ~4.6x |
| Elements told apart by place (index, relative, parent, child) and by state | 28 s | 62 s ✗ (~105 s) | ~3.8x |
| Feed with a ticker, stories, likes, a double tap, more posts and pull to refresh | 63 s | 96 s ✗ (~338 s) | ~5.4x |
| Launch arguments, location, permissions, photos, orientation, app lifecycle, airplane mode | 28 s | 96 s | 3.4x |
| Onboarding pages, and no onboarding on the next launch | 12 s | 51 s ✗ (~50 s) | ~4.2x |
| Popups that come one after another (native modals, a sheet) | 26 s | 60 s | 2.3x |
| Scripts, env, conditions, repeat and retry | 15 s | 44 s | 2.9x |
| Sign in with a phone number and a code, a wrong one first | 20 s | 48 s | 2.4x |
| Swipes in four directions, taps at a point, single, double and long press | 12 s | 48 s | 4.0x |
| Taps on screens that never stop moving | 63 s | 1231 s ✗ (~724 s) | ~11.5x |
| Typing, keys, erasing, copy and paste, random text, a draft kept across restarts | 46 s | 107 s ✗ (~201 s) | ~4.4x |
| **All flows** | **563 s** | **2408 s** | **4.3x** |
| **Flows both passed (8)** | **155 s** | **462 s** | **3.0x** |
| **All flows, Maestro's failures estimated** | **563 s** | **~2694 s** | **~4.8x** |
| **Wall clock** | **573 s** | **2419 s** | **4.2x** |

Passed: Speedrun 19/19, Maestro 8/19. ✗: failed (its time up to the failure); ~: estimated, had Maestro finished the flow.
<!-- /results:app-ios -->

Why Maestro failed:

- **Screens that never stop moving** (both): each step waits for a still screen until its
  timeout: 20–24 minutes for the flow against 1.1–1.6 minutes. On iOS a tap on the
  auto-advancing carousel was not counted, then the flow ended with "Unknown error".
- **Long lists** (Android): `scrollUntilVisible` ran out of time on the feed that loads more
  posts as it scrolls (and on the 500-row list with sticky headers, before the drag flow
  changed).
- **A list away from the screen's center** (both): `scrollUntilVisible` swipes across the
  screen's center, below the drag screen's card list, so card 25 never comes (drag).
  Speedrun drags across the list.
- **A paging list** (both): on Android, Maestro's sideways swipes from the center did not
  bring the onboarding's first page back in 8 tries; on iOS each swipe then waited 11–15 s
  for the floating illustration to settle, and the scroll ran out of its 20 s after two.
- **React Native checkboxes and radio buttons** (iOS): iOS reads their state as part of their
  value ("checkbox, checked"); Maestro does not take that as `checked` (selectors, shop,
  profile).
- **Double tap** (iOS): its two taps arrive too far apart for a 300 ms double-tap window, so
  a post or a message is never liked (feed, chat).
- **A row half under a list's edge** (iOS): Maestro taps the center of the row's whole frame,
  which lies outside the list: the tap focused the search field above it (cart). Speedrun
  cuts frames to the list that shows them and taps the visible part.
- **A layout shift** (iOS): a banner arriving a moment after the screen pushed the button
  down between the lookup and the tap (timing).
- **`hideKeyboard`** (iOS): it could not put the keyboard away on one screen (inputs).

## Things the app shows about real apps

- **iOS hides what a popup covers.** While a full-screen overlay is up, iOS leaves the screen
  behind it out of the accessibility tree: a check for the home screen waits until the popup
  is closed. The sign-in flow waits for "home or the prompt", then dismisses the prompt.
- **On iOS, a React Native view with a `testID` is not the parent of its content** in the
  accessibility tree: its children sit beside it. `childOf` / `containsChild` need a native
  container (a `ScrollView` here), on Maestro as on speedrun.
- **Simulators may ask "Open in …?"** when a link opens the app from outside: the deep-link
  flow answers it when it shows.
- **Relative selectors keep the text filter's order**: `{text: Choose, rightOf: {text: Pro}}`
  is the first "Choose" right of "Pro" in the tree, not the nearest (Maestro's semantics).
- **A "dismiss it if it shows" check costs up to 7 s when nothing shows.** The flows start
  each run with `clearState` and `clearKeychain` instead of checking for a remembered
  account, and answer the notification prompt with "Not now"; `remember_me.yaml` and
  `sign_in.yaml` test those screens on their own.
- **Android:**
  - Asking for a precise location makes Google's "turn on Location Accuracy" dialog show
    where that setting is off; the app passes `mayShowUserSettingsDialog: false`.
  - The app is edge to edge (React Native's default on recent Android): the window does not
    shrink for the keyboard, so a field low on the screen ends up under it, and the keyboard
    covers the chat's Send button unless the screen avoids it.
  - Pull to refresh only refreshes when the pull starts at the top of the list (iOS scrolls
    up and refreshes in one drag): the feed flow pulls until it refreshes.
  - A revoked permission reads as "undetermined" until the app asks for it.
  - A Reanimated entering animation did not show the toast when it came in the same update
    as a menu closing or a screen going back, and a fade-in from a shared value once never
    started on iOS's CI simulator (the toast stayed invisible): it only slides in now,
    visible from its first frame.
