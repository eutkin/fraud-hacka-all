package com.github.eutkin.sakuga.income;

import com.github.eutkin.sakuga.income.postgres.TransactionRecord;

import java.util.List;

public interface BulkWriter {

    void insertTransactions(List<TransactionRecord> transactions) throws BulkWriteException;
}
