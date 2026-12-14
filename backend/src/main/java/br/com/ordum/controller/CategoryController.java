package br.com.ordum.controller;

import br.com.ordum.dto.CategoryRequest;
import br.com.ordum.dto.CategoryResponse;
import br.com.ordum.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Disponibiliza os endpoints de cadastro e listagem de categorias.
 */
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    // Recebe o serviço pelo construtor, usando a injeção do Spring.
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CategoryRequest request) {
        // Valida os dados recebidos e encaminha o cadastro ao serviço.
        return categoryService.create(request);
    }

    @GetMapping
    public List<CategoryResponse> findAll() {
        // Retorna as categorias ou uma lista vazia quando não houver registros.
        return categoryService.findAll();
    }
}