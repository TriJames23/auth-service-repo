# Auth Infrastructure Web

## Purpose

HTTP adapters for `auth-service`.

## Upstream Truth

- Controllers stay in the transport layer and talk to application ports only.
- HTTP error normalization belongs to transport.

## Boundaries

- Allowed: request/response mapping, validation entrypoints, exception handling.
- Forbidden: direct repository access or persistence coupling.
