# Auth Architecture Tests

## Purpose

Service-level guardrails for `auth-service`.

## Upstream Truth

- Mirrors the same intent already enforced for `identity-service`.
- Ensures application/domain stay framework-agnostic and transport stays out of the JPA lane.
