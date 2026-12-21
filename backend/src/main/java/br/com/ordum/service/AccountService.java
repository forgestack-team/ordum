package br.com.ordum.service;

import br.com.ordum.domain.Account;
import br.com.ordum.dto.AccountRequest;
import br.com.ordum.dto.AccountResponse;
import br.com.ordum.repository.AccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public AccountResponse create(AccountRequest request) {
        Account account = new Account(request.name(), request.institution(), request.type(), request.initialBalance(), request.visibleInDashboard(), request.referenceDate());

        Account saved = accountRepository.saveAndFlush(account);

        return AccountResponse.from(saved);
    }

    @Transactional
    public AccountResponse update(UUID id, AccountRequest request) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Conta não encontrada"
                ));

        BigDecimal newBalance = request.initialBalance() == null ? BigDecimal.ZERO : request.initialBalance();

        if (account.getInitialBalance().compareTo(newBalance) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Saldo inicial não pode ser alterado"
            );
        }

        if (!account.getReferenceDate().equals(request.referenceDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Data de refererência não pode ser alterada."
            );
        }

        account.update(
                request.name(),
                request.institution(),
                request.type(),
                request.initialBalance(),
                request.visibleInDashboard(),
                request.referenceDate()
        );

        return AccountResponse.from(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> findAll() {
        return accountRepository.findAll()
                .stream()
                .map(AccountResponse::from)
                .toList();
    }


}
