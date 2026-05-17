-- V2: Refine Security Schema
-- Enhance roles and permissions with descriptive metadata for Backoffice management.

ALTER TABLE auth.roles ADD COLUMN IF NOT EXISTS description VARCHAR(255);
ALTER TABLE auth.roles ADD COLUMN IF NOT EXISTS is_system BOOLEAN NOT NULL DEFAULT false;

ALTER TABLE auth.permissions ADD COLUMN IF NOT EXISTS description VARCHAR(255);
