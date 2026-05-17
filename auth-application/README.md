# Auth Application

## Purpose

Application use cases, ports, and orchestration for auth.

## Upstream Truth

- Depends on `shared-kernel-application`.
- May depend on `auth-domain` and transport-agnostic `auth-contract` contracts.

## Boundaries

- Allowed: command/query handlers, ports, `Result<T>`-based orchestration.
- Forbidden: Spring MVC, gRPC servers, JPA repositories, transport status mapping.
