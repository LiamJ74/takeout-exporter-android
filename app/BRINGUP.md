SecretStore: verified on-device via `./gradlew :app:connectedAndroidTest` (round-trip + encrypted-at-rest); not unit-testable (hardware Keystore absent on JVM).

DocumentTreeWriter: verify on-device with a picked SAF tree: send "2019/a.jpg" twice (overwrite, no "a (1).jpg"), confirm year folder created. Instrumentation stub: androidTest/.../DocumentTreeWriterTest.kt (needs a picker-granted URI).

- SFTP/SCP host-key TOFU (option a, persisted by DestRepo): add an SFTP dest, Test (fingerprint pinned on first connect, no confirm UI: trust-on-first-use), change the server host key, Test again -> must show host_key_changed. Pin is never overwritten; delete + re-add the destination to re-trust.

- Takeout create (MUST, known-unverified until device): `:google`'s `buildCreateRequest` f.req inner-array tail is a reconstruction. On a real device/account: sign in via SignInActivity, load Takeout in the WebView and capture the exact `f.req` inner-array tail of a real create, pin it into `buildCreateRequest` (own fix + test). Then call `TakeoutClient.create()`, confirm `isCreateAccepted` is true and a new export appears in `manage`. If Google rejects the reconstruction, adjust the `:google` payload and record it here.
- Tokens.read (WIZ_global_data SNlM0e/FdrFJe/cfb2h) and UrlConnectionTransport (cookie per redirect hop, Range resume) are on-device verified only.
- Expired-session detection: `:google` needs a signed-out/login-page detector (pin against real login HTML on-device); until then `currentAction()` on a dead session returns `CreateNew`. Task 8 must treat signed-out as paused-auth, not create.

- UI visual parity (Task 9): compare the 6 screens against the mockup on a folded device (Compact = single column) and unfolded (Medium/Expanded = two panes: destinations left, step right). Check POST_NOTIFICATIONS prompt, SAF folder picker (LOCAL dest), and CTA -> foreground service start (unmetered) or WorkManager (metered).
- Offscreen WebView token fetch (`fetchTokensBlocking`): on-device only; verify create() works from the Preparing(created=false) screen and that a dead session lands on Expired.
- Layout is fixed to YEAR_MONTH in v1 (no picker); engine resume re-downloads from part 0 (anti-dup keeps it safe).
