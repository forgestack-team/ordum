package br.com.ordum.controller;

import br.com.ordum.domain.TransactionStatus;
import br.com.ordum.domain.TransactionType;
import br.com.ordum.dto.TransactionConfirmRequest;
import br.com.ordum.dto.TransactionRequest;
import br.com.ordum.dto.TransactionResponse;
import br.com.ordum.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Disponibiliza os endpoints de lançamentos financeiros em /api/v1/transactions.
 */
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<TransactionResponse> findAll(
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) TransactionStatus status
    ) {
        return transactionService.findAll(accountId, startDate, endDate, type, status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@Valid @RequestBody TransactionRequest request) {
        return transactionService.create(request);
    }

    @PutMapping("/{id}")
    public TransactionResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody TransactionRequest request
    ) {
        return transactionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        transactionService.delete(id);
    }

    @PatchMapping("/{id}/confirm")
    public TransactionResponse confirm(
            @PathVariable UUID id,
            @RequestBody(required = false) TransactionConfirmRequest request
    ) {
        return transactionService.confirm(id, request);
    }

    @PatchMapping("/{id}/undo-confirmation")
    public TransactionResponse undoConfirmation(@PathVariable UUID id) {
        return transactionService.undoConfirmation(id);
    }
}
