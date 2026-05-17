# Auth Infrastructure

## Purpose

Spring Boot bootstrap module for auth runtime composition.

## Upstream Truth

- `shared-services` owns starter wiring and runtime lanes.
- This module composes service-owned adapters and application handlers.

## Boundaries

- Allowed: bootstrapping, lane composition, actuator/kafka/runtime assembly.
- Forbidden: putting transport contracts or domain logic directly in bootstrap.
