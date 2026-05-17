# Auth Infrastructure Messaging

## Purpose

Messaging adapters for consumed integration events and command dispatch into auth application handlers.

## Upstream Truth

- Runtime ownership follows `shared-services` messaging/inbox rules.
- Cross-service contracts are external dependencies, not reactor-local modules.

## Boundaries

- Allowed: integration-event handlers, message-to-command mapping.
- Forbidden: business logic in handlers or transport/persistence leakage.
