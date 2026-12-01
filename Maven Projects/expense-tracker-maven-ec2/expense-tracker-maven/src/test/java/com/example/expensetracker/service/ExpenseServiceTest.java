package com.example.expensetracker.service;

import com.example.expensetracker.dto.ExpenseRequest;
import com.example.expensetracker.entity.Expense;
import com.example.expensetracker.entity.ExpenseCategory;
import com.example.expensetracker.exception.ResourceNotFoundException;
import com.example.expensetracker.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {
    @Mock
    private ExpenseRepository repository;

    @InjectMocks
    private ExpenseService service;

    @Test
    void getByIdReturnsExpenseWhenItExists() {
        Expense expense = new Expense("Lunch", "Team lunch",
                new BigDecimal("450.00"), ExpenseCategory.FOOD, LocalDate.now());
        when(repository.findById(1L)).thenReturn(Optional.of(expense));

        var result = service.getById(1L);

        assertEquals("Lunch", result.title());
        assertEquals(new BigDecimal("450.00"), result.amount());
    }

    @Test
    void getByIdThrowsWhenExpenseDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getById(99L));
    }
}
