# Auth Infrastructure gRPC

## Purpose

gRPC adapters for `auth-service`.

## Upstream Truth

- Transport adapters own transport error mapping and logging.
- Depends on `auth-contract-grpc` for public gRPC contracts.

## Boundaries

- Allowed: gRPC server adapters, request/response mapping, transport interceptors.
- Forbidden: direct JPA access or application bypass.
