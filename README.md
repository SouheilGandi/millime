<div align="center">

# Millime

**A mobile wallet and payment platform, with fully digital eKYC onboarding.**

Open an account from your phone in minutes: ID card scan → selfie and liveness check → e-signature → wallet ready.
Then pay bills, send money, recharge and withdraw cash at an ATM, with no bank branch and no paperwork.

![Flutter](https://img.shields.io/badge/Flutter-3.8-02569B?logo=flutter&logoColor=white)
![Dart](https://img.shields.io/badge/Dart-3-0175C2?logo=dart&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1-6DB33F?logo=springboot&logoColor=white)
![Keycloak](https://img.shields.io/badge/Keycloak-21-4D4D4D?logo=keycloak&logoColor=white)
![MQTT](https://img.shields.io/badge/MQTT-EMQX-660066?logo=mqtt&logoColor=white)
![Node.js](https://img.shields.io/badge/Node.js-Face%20matching-339933?logo=node.js&logoColor=white)

[Overview](#overview) · [My role](#my-role) · [Features](#features) · [Architecture](#architecture) · [Onboarding flow](#digital-onboarding-ekyc) · [Getting started](#getting-started) · [Engineering notes](#engineering-notes)

</div>

---

## Overview

Millime is a mobile money platform: each customer holds an electronic wallet that works like a lightweight bank account. The project covers the whole chain:

- a **Flutter mobile app** (Android and iOS) for customers, in Arabic, French and English
- a **Spring Boot backend** that holds the business rules: accounts, KYC levels, transactions, clearing and back office
- a **face recognition service** (Node.js + TensorFlow) for selfie-to-ID matching and liveness detection
- **Keycloak** for identity and access management, and **MQTT** for real-time notifications

Three customer types are supported, each with its own onboarding flow and required documents: **individuals** (*personne physique*), **companies** (*personne morale*) and **legal representatives** (*mandataires*).

## My role

Millime is a **team project**. I joined as a software engineer from February to July 2026, on a codebase that was already in place (original backend authors are credited in the source). My work during that period:

**Mobile app (Flutter)**
- Built and extended customer screens across the onboarding (eKYC) flow and the wallet: dashboard, transactions, bill payment
- Implemented the app's theme system with a light/dark mode toggle, and fixed the dashboard not reacting to theme changes
- Fixed crashes in the transfer flow caused by async calls finishing after the screen was closed (disposed-provider guard plus cancellation checks after each `await`)

**Backend (Spring Boot)**
- Recharge module: admin and client recharge endpoints, with their entities and DTOs
- Interbank clearing: clearing file tracking (`MClearing`) and compensation file validation
- Automatic RIB number generation (sequence and initializer)

## Features

### Customer app

| Area | What it does |
|---|---|
| **Digital onboarding** | Account type and account level selection, ID card capture with on-device OCR and barcode reading, selfie and liveness check, address proof, handwritten e-signature, generated contract (PDF) |
| **Wallet** | Balance and account dashboard, transaction history and details, account statements |
| **Payments** | Wallet-to-wallet transfers, bill payment (electricity, water, internet, motorway, school…), mobile recharge, QR code payments, favorites |
| **Cash out** | Cardless ATM withdrawal through the interbank switch |
| **Security** | OIDC login via Keycloak, tokens in secure storage, OTP verification, account recovery |
| **Notifications** | Real-time push over MQTT (EMQX) for transactions and account events |
| **Localization** | Arabic (RTL), French and English, including the legal documents (terms, privacy policy, FAQ) |

### Back office and platform

| Area | What it does |
|---|---|
| **KYC levels** | Account tiers (`NiveauCompte`) with ceilings and the documents each tier requires; upgrade requests reviewed by agents |
| **Compliance** | Screening against a national AML blacklist at onboarding, plus oppositions, legal status and rejection reasons |
| **Network** | Agencies, agents, cash desks (*caisses*), commissions and fee tiers (*paliers*) |
| **Clearing** | Generation and validation of interbank clearing files (fixed-length format), and reconciliation of sent, received and rejected batches |
| **Operations** | Account opening and closing requests, address changes, complaints with history, scheduled jobs (statement generation, account indicators) |

## Architecture

```mermaid
flowchart LR
    subgraph Client
        APP["📱 Millime app<br/>Flutter · Provider"]
    end

    subgraph Identity
        KC["🔐 Keycloak<br/>OIDC / JWT"]
    end

    subgraph Core["Spring Boot backend (ms-inscription)"]
        API["REST API<br/>controllers"]
        SVC["Services<br/>KYC · wallet · transactions · clearing"]
        JOBS["Schedulers<br/>statements · indicators · batches"]
    end

    DB[("PostgreSQL / MySQL<br/>(H2 in dev)")]
    FACE["🧠 Face service<br/>Node.js · TensorFlow"]
    MQ["📡 EMQX<br/>MQTT broker"]
    EXT["External systems<br/>interbank switch · bill issuers · SMS"]

    APP -- "login" --> KC
    APP -- "HTTPS + Bearer JWT" --> API
    API -- "validates JWT" --> KC
    API --> SVC --> DB
    JOBS --> DB
    SVC -- "selfie + ID photo" --> FACE
    SVC -- "publish events" --> MQ -- "WebSocket" --> APP
    SVC -- "OpenFeign" --> EXT
```

### Digital onboarding (eKYC)

```mermaid
sequenceDiagram
    autonumber
    actor U as Customer
    participant A as Mobile app
    participant B as Backend
    participant F as Face service
    participant K as Keycloak

    U->>A: Choose account type and level
    A->>A: Scan ID card (ML Kit OCR + barcode)
    A->>B: Personal data + ID images
    B->>B: AML blacklist screening
    U->>A: Selfie + head movements (left, right, up, down)
    A->>B: Selfie frames
    B->>F: Match selfie ↔ ID photo, liveness
    F-->>B: Similarity scores
    U->>A: OTP + handwritten signature
    A->>B: Signature, terms accepted
    B->>B: Generate contract PDF, open wallet
    B->>K: Create the user account
    B-->>A: Wallet ready
```

### Repository structure

```
millime/
├── mobile/            # Flutter app (Android, iOS, web)
│   └── lib/
│       ├── enrol/     # onboarding screens: account type, identity verification, OTP, signature…
│       ├── features/  # dashboard, transactions, bills, favorites, notifications, profile
│       ├── core/      # providers, repositories, services (token, HTTP, MQTT), utils
│       └── localizationMillime/   # ar / fr / en
├── backend/           # Spring Boot 3 service (Java 17)
│   └── src/main/java/com/proxy/pay/
│       ├── controllers/   # REST endpoints (~90 resources)
│       ├── services/      # business logic
│       ├── entities/      # JPA entities
│       ├── repositories/  # Spring Data JPA
│       ├── security/      # Keycloak / OAuth2 resource server
│       └── helpers/       # AES encryption, fixed-length clearing files, CSV, PDF
├── face-recognition/  # Express + @vladmandic/human: face matching and liveness
└── infra/             # docker-compose for the MQTT broker
```

## Tech stack

| Layer | Technologies |
|---|---|
| Mobile | Flutter 3.8, Dart 3, Provider, Google ML Kit (text recognition, face detection, barcode), camera, image cropper, signature pad, flutter_secure_storage, mqtt_client, mobile_scanner, qr_flutter, pdf/printing, WebView |
| Backend | Java 17, Spring Boot 3.1 (Web, Data JPA, Security, Validation, Mail, Integration), OAuth2 resource server, Keycloak 21 admin client, Spring Cloud OpenFeign, MapStruct, Lombok, Spring Integration MQTT, Apache POI, OpenCSV, Jaffree (FFmpeg), Zip4j |
| Face service | Node.js, Express, Multer, @vladmandic/human, TensorFlow.js (Node), sharp |
| Data | PostgreSQL or MySQL in production, H2 for local development |
| Infra | Keycloak, EMQX (MQTT over TCP and WebSocket), Docker Compose |

## Getting started

> No credentials, customer data or partner files are included. Every secret is read from an environment variable with a safe local default.

### Prerequisites

- Flutter 3.8 or later, with Android Studio or Xcode
- JDK 17 and Maven 3.9 (or the bundled `./mvnw`)
- Node.js 18 (TensorFlow.js Node 3.x does not support newer Node versions)
- Docker, for Keycloak and the MQTT broker

### 1. Infrastructure

```bash
# MQTT broker
docker compose -f infra/docker-compose.mqtt.yml up -d

# Keycloak (dev mode)
docker run -d --name keycloak -p 8180:8080 \
  -e KEYCLOAK_ADMIN=admin -e KEYCLOAK_ADMIN_PASSWORD=admin \
  quay.io/keycloak/keycloak:21.1.2 start-dev
```

Then create a realm named `millime`, a confidential client `millime-backend` (copy its secret) and a public client for the mobile app.

### 2. Backend

```bash
cd backend
cp config.properties.example config.properties
export KEYCLOAK_CLIENT_SECRET=...           # see the table below for the full list
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev-h2      # or dev-pg / dev-mysql
```

On first start, the backend generates its AES key file (`secretKey.txt`). Never commit it.

| Variable | Purpose | Default |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Database connection (`dev-pg` / `dev-mysql` profiles) | local database |
| `KEYCLOAK_URL`, `KEYCLOAK_REALM`, `KEYCLOAK_CLIENT`, `KEYCLOAK_CLIENT_SECRET` | Identity provider | `http://localhost:8180`, `millime` |
| `FACE_RECOGNITION_URL`, `PROOF_OF_LIFE_URL` | Face service | `http://localhost:3002` |
| `MQTT_URL` | MQTT broker | `tcp://localhost:1883` |
| `PDF_SERVICE_URL`, `CONNEXION_URL`, `SWITCH_URL`, `N2W_URL`, `PAYSMART_URL` | Internal and partner services | localhost |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP | placeholders |
| `SMS_API_KEY`, `SMS_API_SECRET` | SMS gateway | placeholders |
| `CHIFCO_API_URL`, `CHIFCO_API_EMAIL`, `CHIFCO_API_PASSWORD` | Recharge provider | placeholders |

### 3. Face recognition service

```bash
cd face-recognition
npm install
npm start            # http://localhost:3002
```

| Endpoint | Purpose |
|---|---|
| `POST /facerecog` | Compare a selfie with the ID card photo and return a similarity score |
| `POST /lifeness` | Liveness check from head-movement frames (left, right, up, down) |
| `POST /lifeness2` | Liveness check plus a match against two reference faces |

### 4. Mobile app

```bash
cd mobile
flutter pub get
flutter run
```

The backend address can be changed from the in-app settings screen. The default is `10.0.2.2`, which is how the Android emulator reaches your machine.

## Engineering notes

- **Data protection by design.** Sensitive account data is encrypted with AES, using a key file that lives outside the code and the repository. Identity documents are stored per customer and per document type, and the MQTT broker rejects anonymous clients.
- **Liveness over a static photo.** A photo of a photo can fool a single selfie match. The app captures the face from several head positions, and the service checks that every frame belongs to the same person and matches the ID card. The result is a set of similarity scores (mean, variance, min and max), not a single yes/no, so the backend can tune its decision thresholds.
- **On-device document capture.** ML Kit reads the ID card text and barcode directly on the phone, so the user gets instant feedback and blurry or wrong documents are caught before upload.
- **Delegated identity.** Keycloak owns users, passwords and tokens, and the backend is a stateless OAuth2 resource server that only validates JWTs. Customer accounts are created in Keycloak at the end of onboarding through the admin client.
- **Safe async state in Flutter.** Long operations such as transfers can finish after the user has left the screen. Providers guard every `notifyListeners()` with a disposed flag and check a cancellation flag after each `await`, which removed a class of "used after dispose" crashes.
- **Legacy-compatible clearing.** Interbank exchange still relies on fixed-length text files. A small file manager driven by a layout descriptor (`structure.txt`) writes and parses them, and a configurable scheduled job processes the outgoing transfer batches and the incoming acknowledgement files.

## Author

README and portfolio packaging by **Souheil Gandi**, Mobile and Backend Software Engineer ([GitHub](https://github.com/SouheilGandi)). Built with the Millime engineering team; see the `@author` tags in the source for the original backend authors.

## License

No license is granted. This code is shared for portfolio purposes only and may not be used, copied or deployed.
