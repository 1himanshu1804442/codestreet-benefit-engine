-- Insert Benefit Rules
INSERT INTO benefit_rules (benefit_type, target_category, min_amount, max_days_since_transaction) VALUES
('PURCHASE_PROTECTION', 'ELECTRONICS', 100.00, 90),
('PURCHASE_PROTECTION', 'APPLIANCES', 150.00, 90);

-- Insert Seed Transactions
INSERT INTO transactions (user_id, merchant_name, category, amount, transaction_date) VALUES
(1, 'Best Buy', 'ELECTRONICS', 1299.99, CURRENT_TIMESTAMP - INTERVAL '10' DAY),
(1, 'Home Depot', 'APPLIANCES', 850.00, CURRENT_TIMESTAMP - INTERVAL '45' DAY),
(1, 'Starbucks', 'FOOD', 5.50, CURRENT_TIMESTAMP - INTERVAL '1' DAY),
(1, 'Apple Store', 'ELECTRONICS', 2499.00, CURRENT_TIMESTAMP - INTERVAL '120' DAY); -- Should fail the 90 day rule

-- (Optional) Insert one pre-detected benefit to show on the dashboard immediately
INSERT INTO detected_benefits (transaction_id, rule_id, status, justification_text, claim_draft) VALUES
(1, 1, 'UNCLAIMED', 'This Best Buy purchase of $1299.99 qualifies for Purchase Protection because it is an Electronics purchase over $100 within the last 90 days.', 'I am filing a claim under my Purchase Protection benefit for a recent electronics purchase at Best Buy for the amount of $1299.99.');
