# Auth Service

`auth-service` follows two upstream sources of truth:

- `shared-kernel` owns framework-agnostic domain, application, contract primitives, results, and context abstractions.
- `shared-services` owns runtime lanes, starter wiring, transport ownership, operational guardrails, and shared persistence defaults.

## Service Rules

- Transport adapters own transport error mapping and logging.
- Shared platform persistence defaults stay in `shared-services`; service-local `JpaRepository` usage is a service-specific JPA-lane exception only.
- Contract modules must be lane-specific.
- `auth-contract` = transport-agnostic business contract boundary.
- `auth-contract-grpc` = protobuf transport contract for gRPC consumers.
- Public role shape is enum-only for this wave; system roles are exposed as fixed values rather than free-form role ids.

## Build Contract

- Use `auth-service/.mvn/maven.config` for `${revision}` during local module builds.
- Use `auth-service/.mvn/settings.xml` or `identity-service/.mvn/settings.xml` so both services share the same local Maven repository at `E:\MyProject\SharedMicro\.m2-codex-shared`.
- Local end-to-end chain is: platform artifacts -> `identity-contract` + `auth-contract-grpc` -> `identity-service`.

## Local Truth Files

- [VIOLATIONS.md](./VIOLATIONS.md)
- Module READMEs under each module directory

## Current Runtime Defaults

- Local messaging remains Kafka-first.
- Standalone `dev` is HTTP-first.
- gRPC server and Redisson-backed lanes are opt-in, not ambient defaults.
- Standalone `dev` keeps inbox/outbox command-worker lanes disabled unless the service owns the matching capability beans.
- Runtime boundary is explicit:
  - `identity-service` owns authentication, session lifecycle, and JWT issuance
  - `auth-service` owns authorization profile, authorization decision, role/permission consistency, and inbound identity events

## Runtime Delivery

- Root `Dockerfile` packages `auth-infrastructure` as the deployable image.
- Root `Jenkinsfile` is the canonical per-service CI shape:
  - build
  - test
  - scan
  - docker build/push
  - update `config-repo/environments/<env>/auth-service/values.yaml`
- GitOps deploys `auth-service` independently through one ArgoCD application per environment.
- Shared observability stack scrapes this service through:
  - `/actuator/health`
  - `/actuator/info`
  - `/actuator/prometheus`

## Semantic Port Rules

- `IRoleRepository` is the aggregate command-side port and now extends `IAggregateRepository`.
- `IAuthorizationReadRepository` is the read-side port and now extends `IReadRepository` through `AuthorizationSubjectId`, returning `AuthorizationProfileView` instead of application DTOs.
- `IAuthorizationSubjectVersionRepository` and `IAuthorizationProfileCachePort` are support ports for profile-version consistency and cache invalidation.
- `IPermissionRepository` and `IUserRoleRepository` stay service-specific support ports because they model support lookups/writes rather than aggregate lifecycle or stable projection access.
- Messaging and saga boundaries must stay explicit through `IIntegrationEventHandler`, `IIntegrationCommandTypeRegistry`, and `ICommandDispatcher`.
- Service code emits semantic metrics only; Prometheus, Alertmanager, and raw metric names stay platform-owned.

## Authorization Shape

- Application lanes are now:
  - `command/` for role and permission management
  - `query/` for profile lookup and compatibility permission checks
  - `decision/` for context-aware authorization decisions via `IQueryBus`
- Canonical permission format is lower-case `resource:action`.
- Authorization profile contract now includes `roles`, `permissions`, `claims`, and `version`.
