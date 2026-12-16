package br.com.ordum.repository;

import br.com.ordum.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repositório JPA para consulta de contas.
 */
public interface AccountRepository extends JpaRepository<Account, UUID> {
}
