# Architecture Decisions — Sprint 01

1. Android is native Kotlin + Jetpack Compose.
2. Backend starts as a modular NestJS application; split into independently deployable services only when justified by load or team ownership.
3. PostgreSQL is the source of truth for transactional data.
4. Prisma manages schema and migrations for the initial backend.
5. Media binaries live in object storage, not PostgreSQL.
6. Redis, Kafka, CDN, search infrastructure and ML ranking are planned integration points, not required to boot Sprint 01.
7. JWT access tokens are used for the initial auth flow. Refresh-token rotation is a required follow-up before production.
8. Android emulator reaches the Windows host through `10.0.2.2`.
