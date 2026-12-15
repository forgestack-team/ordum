package br.com.ordum.service;

import br.com.ordum.domain.Account;
import br.com.ordum.dto.AccountRequest;
import br.com.ordum.dto.AccountResponse;
import br.com.ordum.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    @Transactional(readOnly = true)
    public List<AccountResponse> findAll() {
        return accountRepository.findAll()
                .stream()
                .map(AccountResponse::from)
                .toList();
    }
}
