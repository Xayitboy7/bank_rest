package com.example.bankcards.controller;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/cards")
@RequiredArgsConstructor
public class AdminCardController {

    private final CardService cardService;
    private final UserService userService;

    @PostMapping("/create/{username}")
    public ResponseEntity<CardResponse> createCard(@PathVariable String username,
                                                   @Valid @RequestBody CreateCardRequest request) {
        var user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // Здесь можно добавить шифрование номера карты и маску
        String maskedNumber = "**** **** **** " + request.cardNumber().substring(request.cardNumber().length() - 4);

        Card card = cardService.createCard(user,
                request.cardNumber(),   // encrypted в реальной реализации
                maskedNumber,
                request.expirationDate(),
                request.initialBalance());

        return ResponseEntity.ok(new CardResponse(card.getMaskedCardNumber(),
                card.getStatus().name(),
                card.getExpirationDate(),
                card.getBalance()));
    }

    @PostMapping("/block/{cardId}")
    public ResponseEntity<String> blockCard(@PathVariable Long cardId) {
        Card card = cardService.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));
        cardService.blockCard(card);
        return ResponseEntity.ok("Карта заблокирована");
    }

    @PostMapping("/activate/{cardId}")
    public ResponseEntity<String> activateCard(@PathVariable Long cardId) {
        Card card = cardService.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));
        cardService.activateCard(card);
        return ResponseEntity.ok("Карта активирована");
    }

    @DeleteMapping("/{cardId}")
    public ResponseEntity<String> deleteCard(@PathVariable Long cardId) {
        Card card = cardService.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));
        cardService.deleteCard(card);
        return ResponseEntity.ok("Карта удалена");
    }

    @GetMapping
    public ResponseEntity<List<CardResponse>> getAllCards() {
        List<CardResponse> cards = cardService.findAll().stream()
                .map(c -> new CardResponse(c.getMaskedCardNumber(),
                        c.getStatus().name(),
                        c.getExpirationDate(),
                        c.getBalance()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(cards);
    }
}

