<div align="center">

<img src="docs/assets/icon.png" width="128" alt="GatiCitas app icon: a calico cat on a pink background">

# GatiCitas

**The appointment book for a one-woman nail studio, kept by a cat.**

[![CI](https://github.com/SebastianVillegasVelasquez/gati-citas-kotlin/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/SebastianVillegasVelasquez/gati-citas-kotlin/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-8E3B59?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-8E3B59)
![Min SDK](https://img.shields.io/badge/minSdk-26-2F6B55)
![Status](https://img.shields.io/badge/status-stage_1_beta-2F6B55)

<img src="docs/assets/hero.png" alt="Design mockups of three GatiCitas screens: the day's agenda, a new appointment with an overlap notice, and a finished day">

<sub>Design mockups. The interface is in Spanish, the language of the person who uses it.</sub>

</div>

## The story

My mother is an independent manicurist. Her schedule lives in a paper notebook, and paper has two flaws: it doesn't notice when a client moves her appointment, and it never taps you on the shoulder.

GatiCitas is my replacement for that notebook. It has exactly one user, who checks it standing up, in a hurry, and sometimes with wet nail polish on her hands. Every decision starts there.

The name joins *gatito* (kitten) and *citas* (appointments).

## What it does

The stage 1 beta is complete.


- **Shows what's next.** The upcoming appointment sits at the top of the day, and it's the only card with cat ears.
- **Books quickly.** Who, what and when, with a free time already suggested.
- **Remembers returning clients.** Picking a name fills in her phone, last service and duration.
- **Shows the free hours.** The gaps between appointments, for today or any day ahead. There are no fixed working hours.
- **Gets in touch.** Call a client or open her WhatsApp chat from the appointment.
- **Points out overlaps without blocking them.** It says who the clash is with, then lets her decide.
- **Reminds her in time.** A morning summary, then a notice 1 hour and 30 minutes before each appointment.
- **Asks instead of assuming.** A past appointment is never marked as done automatically.
- **Finds any client** by name, ignoring accents and capitals.

There are no accounts, ads, servers or tracking.

## Screenshots

The app running on an emulator, with made-up demo data.

| Today | New appointment | Settings | Dark theme |
| :---: | :---: | :---: | :---: |
| <img src="docs/assets/screenshots/agenda.png" width="200" alt="Today's agenda with the next appointment highlighted"> | <img src="docs/assets/screenshots/form.png" width="200" alt="New appointment form"> | <img src="docs/assets/screenshots/settings.png" width="200" alt="Reminder settings"> | <img src="docs/assets/screenshots/agenda-dark.png" width="200" alt="Today's agenda in the dark theme"> |

## Design principles

These are the targets the design is built on. A full contrast, TalkBack and motion review is still pending.

| Principle | In practice |
| --- | --- |
| Readable at a glance | Large text, and a contrast of at least 4.5:1 in both themes |
| Easy to tap | Touch targets of 48 dp or more, with frequent actions within thumb's reach |
| Never color alone | Every status has an icon and a word |
| Calm motion | Short animations that play once |
| Everyday language | No jargon |

The design system, with tokens, components and screens, lives in [`docs/design`](docs/design/docs/design/0-guia.md) (in Spanish).

## Under the hood

```mermaid
flowchart LR
    UI["Compose UI"] --> VM["ViewModel"]
    VM --> R["Repository"]
    R --> DB[("Room / SQLite")]
    R --> C["Reminder coordinator"]
    C --> A["AlarmManager"]
    A --> RC["BroadcastReceiver"]
    RC --> C
    C --> N["Notifications"]
```

- **Kotlin** with **Jetpack Compose** and **Material 3**
- **Room 3** for local storage
- **AlarmManager** exact alarms for reminders
- `minSdk` 26, `targetSdk` 37
- Vector artwork and one bundled variable font, with no image or animation libraries

### Decisions worth explaining

- **"Needs review" is calculated, not stored.** It means the appointment has ended and is still pending or confirmed. Storing it would create a second truth that could contradict the first.
- **One pending alarm, not one per reminder.** When it rings, the app shows what is due and schedules the next one. There is no list of alarms to keep in sync ([ADR 001](docs/adr/001-reminder-alarms.md), in Spanish).
- **The summary arrives even on days off.** If it only came on busy days, silence could mean "nothing today" or "the phone killed the app". Now it can only mean something is wrong.
- **Notifications lead with the clock time.** "2:30 p. m." is still true if the phone delivers the notice late. "In 1 hour" might not be.
- **Dynamic color is off.** Status colors carry meaning, so the wallpaper doesn't get a vote.

## Getting started

You need a version of Android Studio that supports API 37, plus a device or emulator running Android 8.0 or later.

1. Clone this repository and open it in Android Studio.
2. Let Gradle sync, then run the `app` configuration.

From a terminal:

```bash
./gradlew installDebug        # build and install on a connected device
./gradlew testDebugUnitTest   # run the unit tests
./gradlew spotlessApply       # format the code
```

Debug builds start with demo appointments. Release builds start empty.

To run the format check before every commit:

```bash
git config core.hooksPath .githooks
```

Continuous integration runs the format check, unit tests, Android Lint and both builds on every push.

> [!NOTE]
> Xiaomi phones may close background apps to save battery, which can silence reminders. Enable autostart for GatiCitas and set its battery saver to "No restrictions".

## Project documents

Written in Spanish.

- [Requirements](docs/requisitos.md)
- [Architecture decisions](docs/adr)
- [Development journal](docs/bitacora)

## Roadmap

- [x] Design system, mascot and app icon
- [x] Theme and core components
- [x] Local storage and scheduling rules, with tests
- [x] Daily agenda
- [x] Create and edit appointments
- [x] Details, search and settings
- [x] Reminders, checked on an emulator and on a real Xiaomi with the app closed
- [x] Returning clients, free hours and WhatsApp contact
- [x] Backup policy: Android backup stays on
- [x] **Stage 1 beta complete**
- [ ] Reminders after a reboot of the Xiaomi
- [ ] Restoring a backup
- [ ] Motion and accessibility pass
- [ ] Retire the paper notebook

## Credits

Designed for my mother and built by [Sebastian Villegas](https://github.com/SebastianVillegasVelasquez).

Typeface: [Nunito](https://github.com/googlefonts/nunito), under the [SIL Open Font License 1.1](docs/design/docs/design/Nunito-OFL.txt).

<div align="center">
<br>
<sub>No cats were asked to work overtime.</sub>
</div>
