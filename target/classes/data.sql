-- Sample accounts for ATM demo application
-- These accounts are pre-loaded for testing purposes

-- Account with substantial balance
INSERT INTO accounts (account_number, account_holder_name, balance) VALUES ('1001', 'John Doe', 1000.00);

-- Account with moderate balance
INSERT INTO accounts (account_number, account_holder_name, balance) VALUES ('1002', 'Jane Smith', 500.50);

-- Account with low balance
INSERT INTO accounts (account_number, account_holder_name, balance) VALUES ('1003', 'Bob Johnson', 50.00);

-- Account with zero balance
INSERT INTO accounts (account_number, account_holder_name, balance) VALUES ('1004', 'Alice Williams', 0.00);

-- Account with high balance for large transaction testing
INSERT INTO accounts (account_number, account_holder_name, balance) VALUES ('1005', 'Charlie Brown', 10000.00);

-- Account with exact amount for boundary testing
INSERT INTO accounts (account_number, account_holder_name, balance) VALUES ('1006', 'Diana Prince', 100.00);
