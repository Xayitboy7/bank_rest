package com.example.bankcards.controller;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.TransferService;
import com.example.bankcards.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/user/transfer")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;
    private final CardService cardService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferRequest request,
                                           Authentication authentication) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Card fromCard = cardService.findById(request.fromCardId())
                .orElseThrow(() -> new RuntimeException("Карта отправителя не найдена"));

        Card toCard = cardService.findById(request.toCardId())
                .orElseThrow(() -> new RuntimeException("Карта получателя не найдена"));

        if (!cardService.checkOwnership(fromCard, user) || !cardService.checkOwnership(toCard, user)) {
            return ResponseEntity.status(403).body("Переводы разрешены только между вашими картами");
        }

        Transaction transaction = transferService.transfer(fromCard, toCard, request.amount());
        return ResponseEntity.ok("Перевод успешен. Сумма: " + transaction.getAmount());
    }
}

