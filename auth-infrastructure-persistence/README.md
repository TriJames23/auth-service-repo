# Auth Infrastructure JPA

## Purpose

Persistence adapters and service-local Spring Data repositories for auth.

## Upstream Truth

- Shared platform default stays `EntityManager + @Bean`.
- `JpaRepository` is allowed here only as a service-specific JPA-lane exception.

## Boundaries

- Allowed: entities, repository adapters, Spring Data interfaces.
- Forbidden: transport adapters or application/domain framework leakage.
