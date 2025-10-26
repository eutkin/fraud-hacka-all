package com.example.admin_back.service;

import com.example.admin_back.dto.TransactionDto;

import java.util.List;
import java.util.UUID;

public interface TransactionService {
    List<TransactionDto> getTransactions();
    TransactionDto getTransactionById(UUID id);
}