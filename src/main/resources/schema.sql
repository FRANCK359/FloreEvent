-- Fix payment_type constraint for CARD_BANCAIRE
ALTER TABLE reservation DROP CONSTRAINT IF EXISTS reservation_payment_type_check;
ALTER TABLE reservation ADD CONSTRAINT reservation_payment_type_check CHECK (payment_type IN ('ONLINE', 'PICKUP', 'CARD_BANCAIRE'));