-- Rename legacy ADMIN role to OPERATIONS_ADMIN
-- SUPER_ADMIN remains unchanged
UPDATE admin_users SET role = 'OPERATIONS_ADMIN' WHERE role = 'ADMIN';
