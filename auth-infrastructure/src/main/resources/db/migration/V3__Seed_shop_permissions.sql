-- V3: Seed Canonical Authorization Data
-- Seeds baseline Roles and Permissions for the platform.

-- 1. Seed Roles
INSERT INTO auth.roles (id, name, description, is_system, created_at, updated_at, version, deleted)
VALUES 
    ('00000000-0000-0000-0000-000000000001', 'ADMIN', 'System Administrator with full backoffice access', true, now(), now(), 0, false),
    ('00000000-0000-0000-0000-000000000002', 'USER', 'Standard registered user', true, now(), now(), 0, false),
    ('00000000-0000-0000-0000-000000000003', 'SELLER', 'Merchant / Shop owner', true, now(), now(), 0, false)
ON CONFLICT (id) DO UPDATE SET 
    name = EXCLUDED.name, 
    description = EXCLUDED.description, 
    is_system = EXCLUDED.is_system;

-- 2. Seed Permissions
INSERT INTO auth.permissions (id, code, description)
VALUES
    ('f0000000-0000-0000-0000-000000000001', 'user:manage', 'Manage users and their roles'),
    ('f0000000-0000-0000-0000-000000000002', 'seller:apply', 'Apply to become a seller'),
    ('f0000000-0000-0000-0000-000000000003', 'seller:verify', 'Verify seller applications'),
    ('f0000000-0000-0000-0000-000000000004', 'seller:reject', 'Reject seller applications'),
    ('f0000000-0000-0000-0000-000000000005', 'shop:manage', 'Manage own shop'),
    ('f0000000-0000-0000-0000-000000000006', 'shop:publish-online', 'Make shop visible to public'),
    ('f0000000-0000-0000-0000-000000000007', 'shop:temporatily-cease', 'Temporarily close shop'),
    ('f0000000-0000-0000-0000-000000000008', 'shop:permanently-cease', 'Permanently close shop'),
    ('f0000000-0000-0000-0000-000000000009', 'shop:update-branding', 'Update shop logo, banner, etc')
ON CONFLICT (id) DO UPDATE SET 
    code = EXCLUDED.code, 
    description = EXCLUDED.description;

-- 3. Map Permissions to Roles
DELETE FROM auth.role_permissions;

-- ADMIN gets everything
INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT '00000000-0000-0000-0000-000000000001', id FROM auth.permissions;

-- USER gets user:manage
INSERT INTO auth.role_permissions (role_id, permission_id)
VALUES ('00000000-0000-0000-0000-000000000002', 'f0000000-0000-0000-0000-000000000001');

-- SELLER gets shop permissions
INSERT INTO auth.role_permissions (role_id, permission_id)
VALUES 
    ('00000000-0000-0000-0000-000000000003', 'f0000000-0000-0000-0000-000000000005'),
    ('00000000-0000-0000-0000-000000000003', 'f0000000-0000-0000-0000-000000000006'),
    ('00000000-0000-0000-0000-000000000003', 'f0000000-0000-0000-0000-000000000007'),
    ('00000000-0000-0000-0000-000000000003', 'f0000000-0000-0000-0000-000000000008'),
    ('00000000-0000-0000-0000-000000000003', 'f0000000-0000-0000-0000-000000000009');
