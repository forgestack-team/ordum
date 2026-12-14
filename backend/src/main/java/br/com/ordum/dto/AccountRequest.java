package br.com.ordum.dto;

import br.com.ordum.domain.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountRequest(

        @NotBlank(message = "O nome da conta é obrigatório.")
        @Size(max = 100, message = "O nome da conta deve ter até 100 caracteres.")
        String name,

        @NotBlank(message = "O nome da instituição é obrigatório.")
        @Size(max = 100, message = "O nome da instituição deve ter até 100 caracteres.")
        String institution,

        @NotNull(message = "O tipo da conta é obrigatório.")
        AccountType type,

        BigDecimal initialBalance,

        boolean visibleInDashboard,

        @NotNull(message = "A Data da referência é obrigatória.")
        LocalDate referenceDate

) {
}
