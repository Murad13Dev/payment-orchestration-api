-- §3.2 of epic does not include websiteUrl/mcc for merchants
ALTER TABLE merchants
    DROP COLUMN IF EXISTS website_url,
    DROP COLUMN IF EXISTS mcc;

-- §3.2 of epic does not include providerType/providerBrand for providers
-- (providerBrand on psp_terminals is kept — it IS in epic §4.2)
DROP INDEX IF EXISTS idx_providers_type;
ALTER TABLE providers
    DROP COLUMN IF EXISTS provider_type,
    DROP COLUMN IF EXISTS provider_brand;
