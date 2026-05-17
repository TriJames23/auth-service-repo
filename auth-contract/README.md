# Auth Contract

## Purpose

Transport-agnostic contract boundary for `auth-service`.

## Upstream Truth

- Contract modules must be lane-specific.
- This module owns protobuf definitions and generated gRPC stubs only.

## Boundaries

- Allowed: transport-agnostic business records and shared contract surfaces.
- Forbidden: `.proto` files, generated stubs, runtime adapters, business orchestration, persistence concerns.

gRPC transport contracts now live in `auth-contract-grpc`.
