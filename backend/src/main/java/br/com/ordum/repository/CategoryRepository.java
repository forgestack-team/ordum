package br.com.ordum.repository;

import br.com.ordum.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Acessa as categorias persistidas no banco.
 */
public interface CategoryRepository extends JpaRepository<Category, UUID> {
}