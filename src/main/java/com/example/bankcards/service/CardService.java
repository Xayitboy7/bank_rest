package com.example.bankcards.service;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;

    // Получение страниц карточек пользователя
    public Page<Card> getUserCards(User owner, Pageable pageable) {
        return cardRepository.findByOwner(owner, pageable);
    }

    // Создание новой карты
    @Transactional
    public Card createCard(User owner, String encryptedCardNumber, String maskedCardNumber, LocalDate expirationDate, BigDecimal initialBalance) {
        Card card = new Card();
        card.setOwner(owner);
        card.setMaskedCardNumber(encryptedCardNumber);
        card.setMaskedCardNumber(maskedCardNumber);
        card.setExpirationDate(expirationDate);
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(initialBalance);
        return cardRepository.save(card);
    }

    // Блокировка карты
    @Transactional
    public void blockCard(Card card) {
        card.setStatus(CardStatus.BLOCKED);
        cardRepository.save(card);
    }

    // Активация карты
    @Transactional
    public void activateCard(Card card) {
        card.setStatus(CardStatus.ACTIVE);
        cardRepository.save(card);
    }

    // Удаление карты
    @Transactional
    public void deleteCard(Card card) {
        cardRepository.delete(card);
    }

    // Проверка принадлежности карты пользователю
    public boolean checkOwnership(Card card, User owner) {
        return card.getOwner().getId().equals(owner.getId());
    }

    // Проверка достаточного баланса на карте
    public boolean hasSufficientBalance(Card card, BigDecimal amount) {
        return card.getBalance().compareTo(amount) >= 0;
    }

    // Изменение баланса карты
    @Transactional
    public void adjustBalance(Card card, BigDecimal amount) {
        card.setBalance(card.getBalance().add(amount));
        cardRepository.save(card);
    }

    // Найти карту по ID
    public Optional<Card> findById(Long cardId) {
        return cardRepository.findById(cardId);
    }

    // Получить все карты
    public List<Card> findAll() {
        return cardRepository.findAll();
    }

}
