SecretStore: verified on-device via `./gradlew :app:connectedAndroidTest` (round-trip + encrypted-at-rest); not unit-testable (hardware Keystore absent on JVM).

DocumentTreeWriter: verify on-device with a picked SAF tree: send "2019/a.jpg" twice (overwrite, no "a (1).jpg"), confirm year folder created. Instrumentation stub: androidTest/.../DocumentTreeWriterTest.kt (needs a picker-granted URI).

- SFTP/SCP host-key TOFU: verify a changed key is rejected on reconnect once the learned fingerprint is persisted.
