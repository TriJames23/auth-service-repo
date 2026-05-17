# Auth Service - Features and Business Flows

## Mission
- Auth answers `what can you do?`
- It owns authorization profiles, authorization decisions, fixed system-role semantics, and inbound identity-driven initialization
- It does not own authentication, session lifecycle, or JWT issuance; that boundary stays in `identity-service`

## Owned Flows
- Resolve authorization profile
- Decide whether an action is allowed
- Check one or more permissions through compatibility aliases
- Initialize default permissions when a user is registered
- Manage system roles such as `ADMIN`, `USER`, and `SELLER`

## Contract Rules
- Public role contract is enum-only
- Public transport contracts must not leak role UUIDs
- Canonical permission wire format is lower-case `resource:action`
- Messaging handlers emit application intent, not persistence-specific seeded ids

## Messaging Rule
- Inbox/event handlers only extract business identity and dispatch intent commands
- Messaging must not know seeded persistence ids directly

## Runtime Defaults
- Local `dev` is HTTP-first
- gRPC server and Redisson are opt-in lanes
- Kafka remains the default broker when messaging is enabled

## Decision Model
- Authorization decision flow is:
  1. load `AuthorizationProfile`
  2. RBAC match on canonical `resource:action`
  3. optional context rule evaluation
  4. return `ALLOW` or `DENY`
- Compatibility `CheckPermission` remains available, but it delegates to the same decision core with empty resource context.

## Consistency Notes
- `AuthorizationProfile` now carries `roles`, `permissions`, `claims`, and `version`.
- `AssignRoleToUser`, `InitializeUserPermissions`, and `GrantPermissionToRole` bump subject profile version and evict cached profile entries.
- `identity-service` embeds `roles`, `permissions`, `claims`, and `profile_version` into JWT access tokens, while token issuance still belongs to identity.

## Source-of-Truth Links
- `shared-kernel`: domain invariants through value objects and aggregate roots
- `shared-services`: runtime lane ownership, transport error mapping, starter defaults, messaging/outbox/inbox behavior
