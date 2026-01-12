package com.example.bankcards.controller;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user/cards")
@RequiredArgsConstructor
public class UserCardController {

    private final CardService cardService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<CardResponse>> getMyCards(Authentication authentication,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Page<Card> cardsPage = cardService.getUserCards(user, PageRequest.of(page, size));

        List<CardResponse> cards = cardsPage.stream()
                .map(c -> new CardResponse(c.getMaskedCardNumber(),
                        c.getStatus().name(),
                        c.getExpirationDate(),
                        c.getBalance()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(cards);
    }

    @PostMapping("/request-block/{cardId}")
    public ResponseEntity<String> requestBlockCard(Authentication authentication, @PathVariable Long cardId) {
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Card card = cardService.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));

        if (!cardService.checkOwnership(card, user)) {
            return ResponseEntity.status(403).body("Эта карта не принадлежит вам");
        }

        cardService.blockCard(card);
        return ResponseEntity.ok("Карта заблокирована по запросу пользователя");
    }
}

