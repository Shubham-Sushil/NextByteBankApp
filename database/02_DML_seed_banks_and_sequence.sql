USE nextbyte_bank;
GO

IF NOT EXISTS (SELECT 1 FROM Finance.Banks WHERE bankCode = 'HDFC')
    INSERT INTO Finance.Banks (bankCode, bankName, isActive) VALUES ('HDFC', 'HDFC Bank', 1);

IF NOT EXISTS (SELECT 1 FROM Finance.Banks WHERE bankCode = 'SBI')
    INSERT INTO Finance.Banks (bankCode, bankName, isActive) VALUES ('SBI', 'State Bank of India (SBI)', 1);

IF OBJECT_ID(N'Finance.accountSeq', N'SO') IS NULL
CREATE SEQUENCE Finance.accountSeq AS BIGINT START WITH 1001 INCREMENT BY 1;
GO