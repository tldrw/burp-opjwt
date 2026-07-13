# OpJWT

[![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=flat&logo=openjdk)](https://adoptium.net/)
[![Burp](https://img.shields.io/badge/Burp-Montoya%20API-orange?style=flat)](https://portswigger.net/burp)
[![License](https://img.shields.io/badge/license-MIT-green)](LICENSE)

A Burp Suite extension for JWT security assessment. OpJWT automatically detects JWT tokens in proxy traffic, decodes them, and performs dictionary-based secret cracking with algorithm confusion attack support.

English | [简体中文](README_zh-CN.md)

## Features

- **Passive scanning** — detects and cracks JWTs from HTTP traffic in real time
- **Dashboard** — table view of all discovered tokens with request/response inspection
- **Decode panel** — manual JWT decoder with live signature verification and timestamp parsing
- **Config panel** — customizable dictionary path, brute-force mode, and log output
- **Algorithm confusion** — RS/ES/PS/EdDSA algorithms are tested as HMAC
- **Encoding variants** — None, Base64 encode, Base64 decode, MD5
- **Dictionary-based** — one secret per line, mixed formats supported

## Tabs

### Dashboard

Automatically captures JWT tokens from proxied traffic. Displays URL, algorithm, cracked secret, encoding mode, and issue status. Right-click a row to copy the secret or send it to the Decode panel. Select any row to view the original HTTP request and response.

### Decode

Manual JWT analysis tool. Paste a token to instantly decode its header and payload, parse `iat`/`nbf`/`exp` timestamps, and verify the signature against a known secret. Supports all encoding modes.

### Config

| Setting | Default | Description |
|---|---|---|
| BRUTE_MODE | ALL | Which encodings to try (ALL / None / Base64 (Enc) / Base64 (Dec) / MD5) |
| Dictionary File Path | `jwt.txt` | Path to the wordlist file |
| Result Log Path | `opjwt_log.yaml` | Where to append cracking results |

## Install

### Download

Grab the latest pre-built JAR from the [Releases](https://github.com/opsqw/burp-opjwt/releases) page and load it in Burp Suite's **Extender** tab.

### Build from Source

Requires JDK 17+ and Gradle.

```bash
git clone https://github.com/opsqw/burp-opjwt.git
cd burp-opjwt
./gradlew build
```

Load the generated JAR from `build/libs/` in Burp Suite's Extender tab.

## Dictionary

One secret candidate per line. The brute-forcer tests each candidate with the selected encoding mode(s):

```
password
5f4dcc3b5aa765d61d8327deb882cf99
cGFzc3dvcmQ=
```

## License

[MIT](LICENSE)
