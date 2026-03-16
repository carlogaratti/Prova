-- Remove the fixed check constraint so customer_type can be any free-form value
ALTER TABLE customers DROP CONSTRAINT IF EXISTS customers_type_check;
