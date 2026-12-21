SecretStore: verified on-device via `./gradlew :app:connectedAndroidTest` (round-trip + encrypted-at-rest); not unit-testable (hardware Keystore absent on JVM).

DocumentTreeWriter: verify on-device with a picked SAF tree: send "2019/a.jpg" twice (overwrite, no "a (1).jpg"), confirm year folder created. Instrumentation stub: androidTest/.../DocumentTreeWriterTest.kt (needs a picker-granted URI).

- SFTP/SCP host-key TOFU: verify a changed key is rejected on reconnect once the learned fingerprint is persisted.

- Takeout create (MUST, known-unverified until device): `:google`'s `buildCreateRequest` f.req inner-array tail is a reconstruction. On a real device/account: sign in via SignInActivity, load Takeout in the WebView and capture the exact `f.req` inner-array tail of a real create, pin it into `buildCreateRequest` (own fix + test). Then call `TakeoutClient.create()`, confirm `isCreateAccepted` is true and a new export appears in `manage`. If Google rejects the reconstruction, adjust the `:google` payload and record it here.
- Tokens.read (WIZ_global_data SNlM0e/FdrFJe/cfb2h) and UrlConnectionTransport (cookie per redirect hop, Range resume) are on-device verified only.
- Expired-session detection: `:google` needs a signed-out/login-page detector (pin against real login HTML on-device); until then `currentAction()` on a dead session returns `CreateNew`. Task 8 must treat signed-out as paused-auth, not create.
