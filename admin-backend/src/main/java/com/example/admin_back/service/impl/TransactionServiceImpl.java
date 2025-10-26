package com.example.admin_back.service.impl;

import com.example.admin_back.dto.TransactionDto;
import com.example.admin_back.entity.TransactionEntity;
import com.example.admin_back.mapper.TransactionMapper;
import com.example.admin_back.repository.TransactionRepository;
import com.example.admin_back.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    @Override
    public List<TransactionDto> getTransactions() {
        return transactionMapper.toDtoList(transactionRepository.findAll());
    }

    @Override
    public TransactionDto getTransactionById(UUID id) {
        TransactionEntity entity = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        return transactionMapper.toDto(entity);
    }
}