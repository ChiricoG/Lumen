# Releasing Lumen

## The signing key (keep it safe)

Every Lumen release is signed with one private key. Android only installs an update over an existing Lumen when it is
signed with the same key, so **losing the key means nobody can update Lumen without uninstalling it (and losing their
profiles and play history)**.

This fork has its own key; the original Lumen's belongs to its author. It was created once, with:

```
mkdir -p ~/.lumen-keys
keytool -genkeypair -keystore ~/.lumen-keys/lumen-release.jks -storetype PKCS12 -alias lumen -keyalg RSA -keysize 4096 -validity 36500
```

- Key: `~/.lumen-keys/lumen-release.jks`.
- Passwords: `~/.lumen-keys/keystore.properties`, a file you write yourself. `storeFile` is the full path, with no `~`; a
  PKCS12 key has one password, so both are the same:

  ```
  storeFile=/home/you/.lumen-keys/lumen-release.jks
  storePassword=your password
  keyAlias=lumen
  keyPassword=your password
  ```
- SHA-256 fingerprint:
  `21:D4:EE:6F:BD:1F:A4:94:D8:5A:A2:41:95:15:1D:96:C4:2C:56:A3:43:53:06:54:D8:B8:29:03:01:36:F7:7D`.
- Back up **both files** somewhere off this PC (a password manager's file attachment, or an encrypted USB stick).
- Never commit them. Never put them in the public repo or a GitHub secret you don't control.

`app/build.gradle.kts` reads `~/.lumen-keys/keystore.properties` (or the file given with `-Plumen.signing=<path>`). Without
it a release build falls back to the debug key, which is fine for testing but can't update a real install.

## Build a release

```
./gradlew :app:assembleRelease
```

The APK is `app/build/outputs/apk/release/app-release.apk`. Check its signature:

```
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

The SHA-256 digest must match the fingerprint above. If the certificate says `CN=Android Debug`, the key wasn't found: don't
publish that APK.

## Publish it

1. Raise `versionCode` and `versionName` in `app/build.gradle.kts`, and head the changes in `CHANGELOG.md` with the version.
2. Build the APK, check its signature, and try it on a device.
3. Rename it to `Lumen-<version>.apk`.
4. On GitHub, create a release on `main` with the tag `v<version>`, the version's changelog as its notes, and the APK attached.
   Lumen's update check reads the latest release: the tag is the version, and the first `.apk` is what it downloads.

## Artwork server

The build's default artwork server is `lumen.artServerUrl` in `gradle.properties` (the original Lumen author's deployment of
`server/art-proxy`, free plan, shared rate limit of 120 requests a minute per IP). A player's own SteamGridDB key always
wins over it (Settings > Art and Downloads > Art).
