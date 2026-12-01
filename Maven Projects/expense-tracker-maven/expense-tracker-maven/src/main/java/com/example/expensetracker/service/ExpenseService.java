package com.example.expensetracker.service;

import com.example.expensetracker.dto.*;
import com.example.expensetracker.entity.*;
import com.example.expensetracker.exception.ResourceNotFoundException;
import com.example.expensetracker.repository.ExpenseRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional
public class ExpenseService {
    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    public ExpenseResponse create(ExpenseRequest request) {
        Expense saved = repository.save(new Expense(
                request.title(), request.description(), request.amount(),
                request.category(), request.expenseDate()));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getAll(int page, int size, String sortBy, String direction) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be >= 0 and size must be between 1 and 100");
        }
        // Whitelist sortable fields to avoid invalid property names.
        if (!java.util.Set.of("id", "title", "amount", "category", "expenseDate").contains(sortBy)) {
            throw new IllegalArgumentException("Unsupported sortBy field");
        }
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        return repository.findAll(PageRequest.of(page, size, sort)).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getById(Long id) {
        return toResponse(findExpense(id));
    }

    public ExpenseResponse update(Long id, ExpenseRequest request) {
        Expense expense = findExpense(id);
        expense.update(request.title(), request.description(), request.amount(),
                request.category(), request.expenseDate());
        return toResponse(repository.save(expense));
    }

    public void delete(Long id) {
        repository.delete(findExpense(id));
    }

    @Transactional(readOnly = true)
    public java.util.List<ExpenseResponse> search(ExpenseCategory category,
                                                   LocalDate start, LocalDate end) {
        if (start != null && end != null && start.isAfter(end)) {
            throw new IllegalArgumentException("Start date must be on or before end date");
        }
        return repository.search(category, start, end).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ExpenseSummary summary() {
        Map<String, BigDecimal> byCategory = new LinkedHashMap<>();
        repository.calculateTotalsByCategory().forEach(row ->
                byCategory.put(row[0].toString(), (BigDecimal) row[1]));
        return new ExpenseSummary(repository.count(), repository.calculateTotal(), byCategory);
    }

    private Expense findExpense(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));
    }

    private ExpenseResponse toResponse(Expense e) {
        return new ExpenseResponse(e.getId(), e.getTitle(), e.getDescription(),
                e.getAmount(), e.getCategory(), e.getExpenseDate());
    }
}
