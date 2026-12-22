package br.com.ordum.service;

import br.com.ordum.domain.*;
import br.com.ordum.dto.TransactionConfirmRequest;
import br.com.ordum.dto.TransactionRequest;
import br.com.ordum.dto.TransactionResponse;
import br.com.ordum.repository.AccountRepository;
import br.com.ordum.repository.CategoryRepository;
import br.com.ordum.repository.TransactionRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import java.time.Clock;

/**
 * Regras de negócio para cadastro, consulta, edição, exclusão e confirmação de lançamentos.
 */
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final Clock clock;

    public TransactionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository,
            CategoryRepository categoryRepository,
            Clock clock

    ) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
        this.clock = clock;
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        Account account = findAccountOrThrow(request.accountId());
        Category category = findCategoryOrThrow(request.categoryId());
        validateDateNotBeforeAccountReference(request.expectedDate(), account);

        Transaction transaction = new Transaction(
                request.description().trim(),
                request.amount(),
                request.type(),
                request.expectedDate(),
                request.paymentMethod(),
                normalizeOptionalText(request.counterparty()),
                account,
                category
        );

        validateCategoryType(category, request.type());

        Transaction saved = transactionRepository.saveAndFlush(transaction);
        return TransactionResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll(
            UUID accountId,
            LocalDate startDate,
            LocalDate endDate,
            TransactionType type,
            TransactionStatus status
    ) {
        Specification<Transaction> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (accountId != null) {
                predicates.add(cb.equal(root.get("account").get("id"), accountId));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("expectedDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("expectedDate"), endDate));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Sort sort = Sort.by(Sort.Order.desc("expectedDate"), Sort.Order.desc("createdAt"));
        return transactionRepository.findAll(spec, sort)
                .stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @Transactional
    public TransactionResponse update(UUID id, TransactionRequest request) {
        Transaction transaction = findTransactionOrThrow(id);
        Account account = findAccountOrThrow(request.accountId());
        Category category = findCategoryOrThrow(request.categoryId());
        validateDateNotBeforeAccountReference(request.expectedDate(), account);

        if (transaction.getStatus() == TransactionStatus.CONFIRMED) {
            validateDateNotBeforeAccountReference(transaction.getEffectiveDate(), account);
        }

               transaction.update(
                request.description().trim(),
                request.amount(),
                request.type(),
                request.expectedDate(),
                request.paymentMethod(),
                normalizeOptionalText(request.counterparty()),
                account,
                category
        );

        validateCategoryType(category, request.type());

        Transaction saved = transactionRepository.saveAndFlush(transaction);
        return TransactionResponse.from(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Transaction transaction = findTransactionOrThrow(id);
        transactionRepository.delete(transaction);
    }

    @Transactional
    public TransactionResponse confirm(UUID id, TransactionConfirmRequest request) {
        Transaction transaction = findTransactionOrThrow(id);
    
        if (transaction.getStatus() == TransactionStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O lançamento já está confirmado.");
        }

        LocalDate effectiveDate = request != null && request.effectiveDate() != null
                ? request.effectiveDate()
                : LocalDate.now(clock);

        validateDateNotBeforeAccountReference(effectiveDate, transaction.getAccount());
        transaction.confirm(effectiveDate);

        Transaction saved = transactionRepository.saveAndFlush(transaction);
        return TransactionResponse.from(saved);
    }

    @Transactional
    public TransactionResponse undoConfirmation(UUID id) {
        Transaction transaction = findTransactionOrThrow(id);
        transaction.undoConfirmation();

        Transaction saved = transactionRepository.saveAndFlush(transaction);
        return TransactionResponse.from(saved);
    }

    private Transaction findTransactionOrThrow(UUID id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lançamento não encontrado."));
    }

    private Account findAccountOrThrow(UUID accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conta não encontrada."));
    }

    private Category findCategoryOrThrow(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada."));
    }

    private void validateDateNotBeforeAccountReference(LocalDate date, Account account) {
        if (date.isBefore(account.getReferenceDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A data do lançamento não pode ser anterior à data de referência da conta."
            );
        }
    }

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
    
    private void validateCategoryType(Category category, TransactionType type) {
        if (category.getType() != type) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A categoria deve ser do mesmo tipo do lançamento.");
        }
    }    

}
