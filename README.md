# Aethelgard — 3D Idle RPG

**Aethelgard** è un Idle RPG dark fantasy per Android in **Kotlin**, **Jetpack Compose** e **OpenGL ES 2.0**, con arena 3D interattiva, progressione offline, equipaggiamento forgiabile, ascensione astrale, salvataggio su **Firebase Firestore** e classifica globale.

## Funzionalità Principali

- **Arena 3D in Tempo Reale (OpenGL ES 2.0)**: Eroe articolato, compagni cristallini orbitanti, mostri e drago boss animati, fendenti direzionali, particelle fisiche e monete d'oro 3D.
- **Controlli Attivi & Idle**: Tocca o scorri sull'arena per lanciare fendenti direzionali, accumulare Combo e contrattaccare i boss durante la carica; ruota la telecamera 3D trascinando sullo schermo.
- **Eroi & Compagni**: 5 classi eroiche, maestrie potenziabili e 5 compagni sbloccabili con moltiplicatori ai livelli traguardo.
- **Forgia delle Reliquie**: Forgia, equipaggia, potenzia o ricicla oggetti in 4 rarità e 4 slot.
- **Ascensione & Regno**: Rinascita Astrale con talenti permanenti, missioni a premi, guadagni offline e Hall of Fame globale.
- **Cloud Save & Sicurezza**: Accesso con Google tramite Jetpack Credential Manager e regole Firestore verificate.

## Generare l'APK

### 1. Da Google AI Studio
Usa il menu impostazioni di AI Studio per **generare/scaricare l'APK o AAB** oppure per **eseguire il push su GitHub**.

### 2. Automaticamente su GitHub (GitHub Actions)
Dopo aver fatto il push su GitHub, il workflow `.github/workflows/build-apk.yml` compila automaticamente il progetto e pubblica l'APK scaricabile negli **Artifacts** della scheda **Actions** (`Aethelgard-debug-apk`).

Per generare anche un **APK Release firmato** su GitHub Actions, aggiungi nei *Repository Secrets*:
- `KEYSTORE_BASE64`: il file `.jks` codificato in Base64 (alias `upload`)
- `STORE_PASSWORD`: password del keystore
- `KEY_PASSWORD`: password della chiave

### 3. Build Locale con Gradle
```bash
base64 -d debug.keystore.base64 > debug.keystore
./gradlew :app:assembleDebug
```
L'APK verrà generato in `app/build/outputs/apk/debug/app-debug.apk`.

## Analytics e Crash Report (Firebase Console)

Aethelgard integra **Firebase Analytics** e **Firebase Crashlytics** nel pieno rispetto della privacy del giocatore:
- **Consenso esplicito**: nessun dato viene raccolto finché il giocatore non accetta la telemetria anonima (e nessuna ID pubblicitaria / PII viene raccolta). Il consenso è modificabile in qualunque momento da *Eroe e Impostazioni*.
- **Crashlytics solo in Release**: i crash report sono attivi esclusivamente nelle build di produzione (`!BuildConfig.DEBUG`) e con consenso attivo.

### Dove consultare i dati su Firebase Console
1. Apri la [Firebase Console](https://console.firebase.google.com/) e seleziona il progetto Aethelgard.
2. **Eventi di gioco (Analytics)**: nel menu laterale vai su **Analytics → Events** per monitorare gli eventi (`first_launch`, `tutorial_completed`, `tutorial_skipped`, `first_boss_defeated`, `first_forge`, `first_ascension`, `first_mission_completed`, `first_pvp_battle`, `google_account_linked`, `return_after_24h`). Per test in tempo reale su dispositivo usa **Analytics → DebugView**.
3. **Report Crash (Crashlytics)**: nel menu laterale vai su **Release & Monitor → Crashlytics** per consultare gli stack trace aggregati, la percentuale di sessioni senza crash e la distribuzione per versione APK e dispositivo.

