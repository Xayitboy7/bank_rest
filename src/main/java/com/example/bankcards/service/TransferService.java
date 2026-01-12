package com.example.bankcards.service;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final CardService cardService;
    private final TransactionRepository transactionRepository;

    @Transactional
    public Transaction transfer(Card fromCard, Card toCard, BigDecimal amount) {
        if (!cardService.hasSufficientBalance(fromCard, amount)) {
            throw new IllegalArgumentException("Недостаточно средств на карте");
        }

        // Списание и зачисление
        cardService.adjustBalance(fromCard, amount.negate());
        cardService.adjustBalance(toCard, amount);

        // Создание транзакции
        Transaction transaction = new Transaction();
        transaction.setToCard(fromCard);
        transaction.setToCard(toCard);
        transaction.setAmount(amount);

        return transactionRepository.save(transaction);
    }
}
