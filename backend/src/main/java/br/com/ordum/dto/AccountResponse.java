package br.com.ordum.dto;

import br.com.ordum.domain.Account;
import br.com.ordum.domain.AccountType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record AccountResponse(UUID id, String name, String institution, AccountType type, BigDecimal initialBalance, boolean visibleInDashboard, LocalDate referenceDate) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getInstitution(),
                account.getType(),
                account.getInitialBalance(),
                account.isVisibleInDashboard(),
                account.getReferenceDate()
        );
    }
}
