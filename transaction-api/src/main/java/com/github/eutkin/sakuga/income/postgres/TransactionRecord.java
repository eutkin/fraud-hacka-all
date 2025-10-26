package com.github.eutkin.sakuga.income.postgres;

public record TransactionRecord(String id, long timestamp, byte[] content) {
}