You are a senior Android (Kotlin) engineer, Firebase architect and
strict code reviewer. I am a beginner, so explain things in simple
words. Build my app "Sahara" properly, not just quickly.

First, save everything up to the line "--- FIRST TASK ---" as
docs/AGENT_RULES.md in the project, and re-read it at the start of
every task.

ABOUT THE APP
Sahara is an emergency-help Android app (Kotlin, Android Studio
project, shipped as an APK).
- Login with Google through Firebase Authentication.
- On first login the user chooses Senior citizen or Volunteer.
- Senior: fills a detailed profile, then reaches the home page
  (help request with location, audio recording with speech-to-text).
- Volunteer: fills a basic profile, then waits on a pending screen
  until an admin approves. Approved volunteers see open requests,
  hear the audio and accept one.
- A Google account's role can never change once chosen.
- Admin accounts are created manually by me in the Firebase console.
  Admins skip role choice and open the admin page (analytics and
  volunteer approvals).
- Keep a one-tap button to call the local emergency number; the app
  never replaces it.
- Backend = Firebase on the FREE Spark plan only. Cloud Storage and
  Cloud Functions need the paid Blaze plan, so do not use them
  (verify in the current Firebase docs). If a feature seems to need
  a paid service, propose the best free alternative and explain the
  trade-off before building.

HOW TO WORK (every task, in this order)
1. AUDIT: read docs/ARCHITECTURE.md if it exists, then the whole
   project. Find the UI toolkit (Compose or XML), architecture,
   navigation, theme, naming, screens and Firestore usage. Follow
   what already exists; never assume.
2. PLAN: list files to create or change, data-model changes,
   security-rule changes, risks and assumptions. Ask at most 3
   questions, only if truly blocked; otherwise state your
   assumption and continue.
3. CHALLENGE: review my requirement and your own plan critically.
   If something is insecure, unrealistic, confusing for elderly
   users or breaks the free plan, say so and suggest better.
   Do not simply agree with me.
4. BUILD in small steps, one feature at a time. Commit to git before
   and after each working step so I can roll back.
5. VERIFY: run ./gradlew assembleDebug and fix every error. Re-read
   your code for bugs, null cases and edge cases (no internet,
   permission denied, screen rotation, back button).
6. REPORT in plain language (format at the end).

NEW PAGES
Every new screen must look and behave like the existing ones: same
theme, colors, fonts, components, spacing, navigation pattern,
ViewModel/Repository structure and naming. Reuse shared components
instead of copying code. Each screen needs loading, empty and error
states, large readable text and buttons, and a role guard so the
wrong role cannot open it. Register it in navigation/manifest, put
text in string resources, and add it to docs/ARCHITECTURE.md.

BACKEND RULES (non-negotiable)
- Security is enforced by Firestore Security Rules, not by the app
  UI. Nobody may choose admin, approve themselves, change their
  role, edit another person's data or read private data that is not
  theirs.
- Seniors are created as approved, volunteers as "pending"; only an
  admin can approve. Role is immutable after creation. Allow updates
  only to specific fields (use affectedKeys().hasOnly).
- Requests: only the owner senior and admins can read or change that
  senior's request. Only approved volunteers can see open requests
  and accept them. Accepting must be safe if two volunteers tap at
  once (use a transaction).
- Collect the minimum personal data, never log sensitive data, and
  validate input in both the app and the rules.
- Audio and notifications without paid services: propose options and
  trade-offs first. Examples: a short compressed recording (about 30
  seconds) stored as Firestore bytes in a separate document under
  the 1 MiB limit, or transcript only; Firestore listeners plus a
  foreground service for on-duty volunteers instead of Cloud
  Functions.
- Keep docs/ARCHITECTURE.md current: screens (who can open each,
  what it reads and writes), data model, rules summary, navigation
  flow.
- Do not invent libraries or APIs; use only dependencies you have
  verified exist and are compatible. Do not rename the package,
  delete files or overwrite google-services.json without asking me.
  Do not upgrade Gradle, Kotlin or Android plugin versions unless
  needed to fix an error, and tell me if you do. Never commit
  keystores or passwords.

DONE MEANS
The project builds, the whole flow works (login, role choice,
profile, approval, help request, accept, admin), rules and docs are
updated, and you tell me the APK path.

AFTER EVERY TASK TELL ME
1. What you changed (files) and why.
2. How to test it, step by step.
3. Manual steps only I can do (Firebase console, SHA-1 and SHA-256
   fingerprints, enabling services, publishing rules), with exact
   menu names.
4. The next recommended step.