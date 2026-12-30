# Probability Puzzles: Light Phone Edition

This is a version of [Probability Puzzles](https://github.com/atorch/probability_puzzles)
for the [Light Phone III](https://www.thelightphone.com/),
built as a LightOS "tool" with Light's SDK, [lightphone/light-sdk](https://github.com/lightphone/light-sdk).

## The big picture

[Probability Puzzles](https://github.com/atorch/probability_puzzles) is an Android app
([Google Play](https://play.google.com/store/apps/details?id=atorch.statspuzzles))
that I first released in July 2014.
It is a collection of probability puzzles, in levels ranging from "easy peasy" to "outrageous,"
and nearly all of them can be solved by hand, with pen and paper.
You answer with a number or an expression like `1/2 + (1/2)*49/99`,
and each puzzle has a hint if you get stuck.

The Light Phone III is a minimalist phone, designed to be used intentionally: no web browser, no social media, no infinite feeds.
Instead of apps, its operating system (LightOS) has "tools," and in 2026 Light opened it up so that anyone can build tools
with their open source SDK and submit them to Light's Tool Library.

Puzzles seem like a good fit for that: there is a finite set of them, no feed, no ads, no tracking,
nothing that needs the internet, and no reason to keep checking back.
The goal of this repo is to bring the same puzzles to the Light Phone, with a black-and-white design that fits in with the rest of LightOS.

## Related repos

- [atorch/probability_puzzles](https://github.com/atorch/probability_puzzles):
  the original Android app.
  The puzzles, hints, answers and translations are defined in its
  [strings.xml](https://github.com/atorch/probability_puzzles/blob/master/app/src/main/res/values/strings.xml).
- [atorch/probability_puzzles_solutions](https://github.com/atorch/probability_puzzles_solutions):
  R simulations (Monte Carlo) that check the solutions to some of the puzzles.
- [lightphone/light-sdk](https://github.com/lightphone/light-sdk):
  Light's SDK for building tools, which this repo started from.

## Status

This is a work in progress: the puzzles are playable, with the pictures they need. The plan:

- [x] Bring the puzzles, hints, answers and translations over from probability_puzzles:
  see [Puzzles and translations](#puzzles-and-translations)
- [x] Write the UI in Kotlin and Compose, using Light's UI components
  (the Android app is Java with XML layouts, and LightOS tools can't use most of the Android framework APIs it relies on):
  see [The tool](#the-tool)
- [x] Replace [mXparser](https://github.com/mariuszgromada/MathParser.org-mXparser),
  which isn't on the SDK's dependency allowlist, with a small answer evaluator that is tested against every answer:
  see [`AnswerExpression.kt`](tool/src/main/kotlin/atorch/statspuzzles/AnswerExpression.kt)
- [x] Redraw the puzzle images as monochrome line art, or drop the ones a puzzle doesn't need:
  see [`Illustration.kt`](tool/src/main/kotlin/atorch/statspuzzles/Illustration.kt)
- [ ] Submit the tool to Light's Tool Library

## How this repo is organized

Light expects most tools to be built from a copy of the SDK repo,
so this repo started as a copy of [lightphone/light-sdk](https://github.com/lightphone/light-sdk), including its history.

- [`tool/`](tool) is the Light Phone edition itself. This is where all of the work in this repo happens.
- Everything else (`sdk/`, `plugin/`, `lint-rules/`, `builder/`, `examples/`, and so on) is Light's SDK,
  left as is so that we can pull in updates from upstream.

When Light builds and signs a tool, their build server only reads `gradle.properties` (for `sdkVersion`),
`tool/lighttool.toml`, `tool/build.gradle.kts` and `tool/src/main/`,
and compiles them against a pinned copy of the SDK.
See Light's notes on [required files](docs/repo/README.md#required-files).

Light's own README covers setting up the emulator, sideloading onto a phone, and submitting a tool:
see the [light-sdk README](https://github.com/lightphone/light-sdk#readme) and the [docs](docs) directory.

## The tool

It works like the Android app, with Light's UI components in place of Android's:

- The main menu lists the four levels, with how many puzzles in each you've solved.
- A level opens at its first unsolved puzzle, and you swipe between puzzles.
  Tap the answer to type it, with the phone's keyboard, and submit it to check it.
- The hint button at the bottom opens the puzzle's hint.
- Puzzles that need a picture, like a chart or a diagram, show it redrawn as line art in Light's colors.
  The Android app's other pictures, like clip art, are left out.
- Solved puzzles are saved in the tool's DataStore, under the same keys as the Android app's.

The code is in [`tool/src/main/kotlin/atorch/statspuzzles`](tool/src/main/kotlin/atorch/statspuzzles),
in the same package as the Android app, and the tool's id is `atorch.statspuzzles.light`.
The Android app's Gemini, sharing, app rating and settings don't apply to a LightOS tool, so they're left out.

## Puzzles and translations

The puzzles, hints and answers are in [`tool/src/main/res/values/puzzles.xml`](tool/src/main/res/values/puzzles.xml),
and the messages the tool shows, like the congratulations, are in [`messages.xml`](tool/src/main/res/values/messages.xml).
Their translations in Spanish, German and Arabic are in `values-es`, `values-de` and `values-ar`.
They're copied from probability_puzzles, so make any changes to them there, then copy them over again:

```bash
git -C ../probability_puzzles fetch  # expects a clone of probability_puzzles next to this repo
python3 tool/scripts/import_puzzles.py
```

The one exception is [`illustrations.xml`](tool/src/main/res/values/illustrations.xml):
the few words in the drawings, like "red" under the dice, which the Android app has in its images instead.
Those are edited here.

The tool shows the puzzles in the phone's language, falling back to English, as an Android app does.
At launch, though, LightOS was only available in English, so for now the translations may only show up in the
[LightOS emulator](docs/system_app), with its Android Virtual Device set to Spanish, German or Arabic.
The tool can't have a language setting of its own: that would need Android APIs that the SDK blocks.

## Building

```bash
./gradlew :tool:assembleDebug
```

The APK ends up in `tool/build/outputs/apk/debug/`.
To run it, see Light's docs on the [LightOS emulator](docs/system_app)
and on [installing tools on a Light Phone](docs/sideloading).

`./gradlew :tool:assembleRelease` builds what Light's build server builds, minified with R8,
in `tool/build/outputs/apk/release/`. It's about a third the size of the debug APK, so it's quicker to upload to a phone.
Both are signed with the SDK's development key. That's fine in an emulator, but anyone can sign with it,
since the key and its password are public. A phone that trusts it as a developer key
trusts every other tool signed with it, too.
So for a real phone, sign the release APK with a key of your own, kept out of this repo.
Make the key once, and keep it and its password: every update needs the same key.

```bash
keytool -genkeypair -keystore ~/probability-puzzles.jks -alias tool \
    -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=Probability Puzzles"
```

Then sign each build with it:

```bash
export PATH="$ANDROID_HOME/build-tools/36.0.0:$PATH"  # for apksigner; any recent version will do
apksigner sign --ks ~/probability-puzzles.jks --out tool/build/probability-puzzles.apk \
    tool/build/outputs/apk/release/tool-release.apk
```

And in the same terminal, write the key's fingerprint to a file, for the phone to trust:

```bash
apksigner verify --print-certs tool/build/probability-puzzles.apk \
    | sed -n 's/^Signer #1 certificate SHA-256 digest: //p' | tr a-f A-F | tee tool/build/signing-key.txt
```

[Light's docs](docs/sideloading) cover connecting the phone over USB and opening its Tool Manager in a browser. There,
upload `signing-key.txt` under Developer Keys first, and then `probability-puzzles.apk` under Upload Tools:
the phone deletes an APK whose key it doesn't trust yet, without saying so.
(`:tool:uploadTool` won't work for this: it expects the Wi-Fi version of the Tool Manager,
and it uploads the debug APK, signed with the development key.)

Android won't update a tool to one signed with a different key, so switching keys means uninstalling it,
which loses the saved progress. That includes switching to a version from Light's Tool Library, which Light signs.

To run the tests:

```bash
./gradlew :tool:testDebugUnitTest
```

## Pulling in SDK updates

Light's SDK changes often. To merge their latest changes:

```bash
git remote add upstream https://github.com/lightphone/light-sdk  # once
git fetch upstream
git merge upstream/main
```

This README replaces Light's, so if a merge conflicts on `README.md`,
keep this version (`git checkout --ours README.md && git add README.md`)
and read Light's changes [upstream](https://github.com/lightphone/light-sdk#readme).

## License

The Light SDK code in this repo is MIT-licensed by Light (see [LICENSE](LICENSE)).
The puzzles come from [probability_puzzles](https://github.com/atorch/probability_puzzles),
which is licensed under the GPL-3.0.
