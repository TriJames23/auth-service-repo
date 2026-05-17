# Auth Domain

## Purpose

Pure domain model and invariants for auth.

## Upstream Truth

- Depends on `shared-kernel-domain`.
- Must stay free of Spring, JPA, HTTP, gRPC, and runtime adapter concerns.

## Boundaries

- Allowed: domain entities, value objects, domain rules.
- Forbidden: transport mapping, repository implementations, framework annotations.

## Current Truth

- `RoleName` and `PermissionCode` protect invariants at the domain boundary.
- `SystemRole` is the public fixed-role contract for this wave.
- Raw strings are only allowed at transport and persistence mapping edges.
