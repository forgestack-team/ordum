package br.com.ordum.service;

import br.com.ordum.domain.Category;
import br.com.ordum.dto.CategoryRequest;
import br.com.ordum.dto.CategoryResponse;
import br.com.ordum.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Coordena o cadastro e a listagem de categorias.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // Recebe o repositório pelo construtor, usando a injeção do Spring.
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        // O construtor da entidade também protege as regras de criação.
        Category category = new Category(request.name(), request.type());

        // Executa a inserção para recuperar o UUID gerado pelo banco.
        Category saved = categoryRepository.saveAndFlush(category);

        return CategoryResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        // Converte as entidades consultadas para os dados da resposta.
        return categoryRepository.findAll()
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }
}