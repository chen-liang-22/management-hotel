-- Add checkout settlement fields while preserving the original booked checkout date and order amount.
-- The helper procedure checks INFORMATION_SCHEMA so this migration can be reapplied safely.
DELIMITER //
CREATE PROCEDURE add_checkout_settlement_columns()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'hm_order' AND COLUMN_NAME = 'actual_check_out_date'
    ) THEN
        ALTER TABLE hm_order ADD COLUMN actual_check_out_date DATE NULL AFTER check_out_date;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'hm_order' AND COLUMN_NAME = 'checkout_room_fee'
    ) THEN
        ALTER TABLE hm_order ADD COLUMN checkout_room_fee DECIMAL(10,2) NULL AFTER total_price;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'hm_order' AND COLUMN_NAME = 'checkout_total'
    ) THEN
        ALTER TABLE hm_order ADD COLUMN checkout_total DECIMAL(10,2) NULL AFTER checkout_room_fee;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'hm_order' AND COLUMN_NAME = 'refunded_amount'
    ) THEN
        ALTER TABLE hm_order ADD COLUMN refunded_amount DECIMAL(10,2) NOT NULL DEFAULT 0 AFTER extra_charges;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'hm_order' AND COLUMN_NAME = 'supplemented_amount'
    ) THEN
        ALTER TABLE hm_order ADD COLUMN supplemented_amount DECIMAL(10,2) NOT NULL DEFAULT 0 AFTER refunded_amount;
    END IF;

    UPDATE hm_order o
    SET o.refunded_amount = COALESCE((
            SELECT SUM(p.amount) FROM hm_payment_record p
            WHERE p.order_id = o.id AND p.payment_type = 'refund'
        ), 0),
        o.supplemented_amount = COALESCE((
            SELECT SUM(p.amount) FROM hm_payment_record p
            WHERE p.order_id = o.id AND p.payment_type = 'final_payment'
        ), 0)
    WHERE EXISTS (SELECT 1 FROM hm_payment_record p WHERE p.order_id = o.id);
END//
CALL add_checkout_settlement_columns()//
DROP PROCEDURE add_checkout_settlement_columns//
DELIMITER ;
