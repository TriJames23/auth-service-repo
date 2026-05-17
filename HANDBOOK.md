# Auth Service Handbook

## Purpose

Operational and architectural index for `auth-service`.

## Runtime Defaults

- Messaging broker: Kafka in `application-dev.yaml`
- Standalone `dev`: HTTP-first
- gRPC server, saga, and Redisson-backed lanes are opt-in
- `/actuator/health`, `/actuator/info`, and `/actuator/prometheus` are the required runtime exposure surfaces
- `platform.outbox.commands.enabled=false` and `platform.inbox.commands.enabled=false` are the default local standalone path until the service owns concrete command-worker capability beans

## Semantic Ports

- `IRoleRepository` extends `IAggregateRepository`
- `IAuthorizationReadRepository` extends `IReadRepository`
- `IPermissionRepository` and `IUserRoleRepository` are documented support ports, not generic repository placeholders
- Messaging/event reaction stays on `IIntegrationEventHandler`
- Command lanes require explicit service ownership of `IIntegrationCommandTypeRegistry` and `ICommandDispatcher`
- Every command/query feature keeps the six-class package shape:
  - marker
  - request
  - result
  - validator
  - handler
  - factory
- Marker-level `@IAuthorize` is the canonical authorization declaration.
- Query handlers may use `IExecutionContext` for current-subject defaulting, but not for manual role or policy checks.

## Guardrails

- Domain/application stay framework-agnostic
- Top-level persistence lane is `auth-infrastructure-persistence`
- JPA stays inside the persistence lane as an implementation detail
- Public role contracts are enum-only
- Messaging handlers translate event -> intent and do not leak seeded persistence ids
- Saga/command-worker lanes must not be ambient in standalone `dev`
- Contract boundary:
  - `auth-contract` = transport-agnostic business contract boundary
  - `auth-contract-grpc` = protobuf transport contracts only
- `.proto` files and generated gRPC stubs must never be colocated with `auth-contract`

## CI And GitOps

- `Dockerfile` at the repo root packages `auth-infrastructure` for deployment
- `Jenkinsfile` at the repo root is the canonical per-service CI flow
- Jenkins must update exactly one file in the multi-service config repo:
  - `config-repo/environments/<env>/auth-service/values.yaml`
- ArgoCD deploys this service independently with one application per environment
- Build agents resolve platform packages during the build; the Kubernetes runtime only pulls the resulting image
