# BloomCare technical design

## Scope
Native Android wellness tracker using Java activities and XML views. Firebase provides authentication, persistence and AI integration. This is not a medical device.

## Component and data flow
```mermaid
flowchart TD
  U[Android user] --> A[Firebase Authentication]
  A --> D[MainActivity dashboard]
  D --> T[Tracker activities]
  T --> R[RecoveryScoreCalculator]
  T --> F[(Firebase Realtime Database)]
  D --> F
  F --> D
  D --> G[Firebase AI Logic / Gemini]
  G --> D
  D --> F
  C[Firebase App Check] -. app attestation .-> F
  C -. app attestation .-> G
```

## Implementation decisions
- MainActivity obtains the authenticated UID and scopes reads to users/{uid}. ValueEventListener updates dashboard fields as data changes.
- Hydration and recovery updates use multi-location updateChildren calls to store current values and history together. History records use server timestamps and push IDs.
- RecoveryScoreCalculator is isolated from Android dependencies for JVM testing. Sleep contributes 4, 7 or 10 points; energy, mood and comfort scores are added and scaled to 100. This heuristic has no clinical validation.
- Database rules restrict each user's subtree to that authenticated UID. Debug App Check and release Play Integrity are described in the README; enforcement in a deployed Firebase project must be checked separately.
- AI guidance uses saved wellness context. Prompt instructions are not a guarantee of safe or accurate output.

## Trade-offs and improvement opportunities
- Activities directly access Firebase: a repository layer and lifecycle-aware listeners would improve isolation and testability.
- Hydration uses a locally read count plus one, so concurrent increments can be lost. A transaction or atomic increment is a future improvement.
- Current database rules enforce ownership but do not validate field types and ranges. Add validation and emulator security tests.
- Validate finite sleep input and score ranges before persistence.
- Review AI consent, data minimization, failure handling and output safety before distributing outside a demo environment.

## Evidence
See [source code](../app/src/main/java/com/samiksha/bloomcare), [unit tests](../app/src/test/java/com/samiksha/bloomcare), [database rules](../database.rules.json) and [benchmark notes](BENCHMARK.md). This document is based on source inspection, not an end-to-end execution or security certification.
