IF DB_ID(N'nextbyte_bank') IS NULL
    CREATE DATABASE [nextbyte_bank];
GO

USE nextbyte_bank;
GO

IF SCHEMA_ID(N'Finance') IS NULL
    EXEC(N'CREATE SCHEMA Finance;');
GO

CREATE TABLE Finance.Banks (
                               bankId        BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Finance_Banks PRIMARY KEY,
                               bankCode      VARCHAR(20)          NOT NULL CONSTRAINT UQ_Finance_Banks_bankCode UNIQUE,
                               bankName      VARCHAR(120)         NOT NULL,
                               isActive      BIT                  NOT NULL CONSTRAINT DF_Finance_Banks_isActive DEFAULT (1)
);

CREATE TABLE Finance.Customers (
                                   customerId    BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Finance_Customers PRIMARY KEY,
                                   fullName      VARCHAR(120)         NOT NULL,
                                   email         VARCHAR(150)         NOT NULL CONSTRAINT UQ_Finance_Customers_email UNIQUE,
                                   contactNumber VARCHAR(20)          NOT NULL,
                                   dob           DATE                 NULL
);

CREATE TABLE Finance.BankAccounts (
                                      accountId     BIGINT IDENTITY(1,1) NOT NULL CONSTRAINT PK_Finance_BankAccounts PRIMARY KEY,
                                      accountNumber VARCHAR(50)          NOT NULL CONSTRAINT UQ_Finance_BankAccounts_accountNumber UNIQUE,
                                      customerId    BIGINT               NOT NULL CONSTRAINT FK_Finance_BankAccounts_customerId
                                          REFERENCES Finance.Customers(customerId),
                                      bankId        BIGINT               NOT NULL CONSTRAINT FK_Finance_BankAccounts_bankId
                                          REFERENCES Finance.Banks(bankId),
                                      accountType   VARCHAR(20)          NOT NULL
                                          CONSTRAINT CK_Finance_BankAccounts_accountType CHECK (accountType IN ('SAVINGS', 'CURRENT')),
                                      balanceAmount DECIMAL(15, 2)       NOT NULL CONSTRAINT DF_Finance_BankAccounts_balanceAmount DEFAULT (0.00),
                                      openedAtIst   DATETIMEOFFSET(3)    NOT NULL
                      CONSTRAINT DF_Finance_BankAccounts_openedAtIst DEFAULT (SWITCHOFFSET(SYSDATETIMEOFFSET(), '+05:30')),
                                      accountStatus VARCHAR(20)          NOT NULL CONSTRAINT DF_Finance_BankAccounts_accountStatus DEFAULT ('ACTIVE')
                      CONSTRAINT CK_Finance_BankAccounts_accountStatus CHECK (accountStatus IN ('ACTIVE', 'FROZEN', 'CLOSED')),
                                      CONSTRAINT CK_Finance_BankAccounts_balanceAmount_nonneg CHECK (balanceAmount >= 0)
);
GO