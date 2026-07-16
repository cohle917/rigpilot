package com.rigpilot.service;

import com.rigpilot.entity.Category;
import com.rigpilot.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category cpu, motherboard;

    @BeforeEach
    void setUp() {
        cpu = new Category();
        cpu.setId(1);
        cpu.setName("CPU");
        cpu.setSortOrder(1);

        motherboard = new Category();
        motherboard.setId(2);
        motherboard.setName("主板");
        motherboard.setSortOrder(2);
    }

    @Test
    void shouldReturnAllCategoriesOrderedBySortOrder() {
        when(categoryRepository.findAllByOrderBySortOrderAsc())
                .thenReturn(List.of(cpu, motherboard));

        List<Category> result = categoryService.getAllCategories();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("CPU");
        assertThat(result.get(1).getName()).isEqualTo("主板");
    }
}
