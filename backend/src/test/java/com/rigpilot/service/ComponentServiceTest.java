package com.rigpilot.service;

import com.rigpilot.entity.Component;
import com.rigpilot.repository.ComponentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComponentServiceTest {

    @Mock
    private ComponentRepository componentRepository;

    @InjectMocks
    private ComponentService componentService;

    private Component cpu1, cpu2;

    @BeforeEach
    void setUp() {
        cpu1 = new Component();
        cpu1.setId(1L);
        cpu1.setCategoryId(1);
        cpu1.setName("i5-14600KF 散片");
        cpu1.setBrand("Intel");
        cpu1.setPriceMin(new BigDecimal("1800"));
        cpu1.setPriceMax(new BigDecimal("2000"));
        cpu1.setStatus(1);

        cpu2 = new Component();
        cpu2.setId(2L);
        cpu2.setCategoryId(1);
        cpu2.setName("R5 7500F 散片");
        cpu2.setBrand("AMD");
        cpu2.setPriceMin(new BigDecimal("900"));
        cpu2.setPriceMax(new BigDecimal("1050"));
        cpu2.setStatus(1);
    }

    @Test
    void shouldReturnComponentsByCategoryId() {
        when(componentRepository.findByCategoryIdAndStatusOrderByNameAsc(1, 1))
                .thenReturn(List.of(cpu1, cpu2));

        List<Component> result = componentService.getComponentsByCategory(1);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("i5-14600KF 散片");
    }

    @Test
    void shouldReturnComponentById() {
        when(componentRepository.findByIdAndStatus(1L, 1)).thenReturn(Optional.of(cpu1));

        Component result = componentService.getComponentById(1L);

        assertThat(result.getName()).isEqualTo("i5-14600KF 散片");
    }

    @Test
    void shouldReturnNullWhenComponentNotFound() {
        when(componentRepository.findByIdAndStatus(999L, 1)).thenReturn(Optional.empty());

        Component result = componentService.getComponentById(999L);

        assertThat(result).isNull();
    }

    @Test
    void shouldSearchComponentsByKeyword() {
        when(componentRepository
            .findByCategoryIdAndNameContainingAndStatusOrderByNameAsc(eq(1), eq("14600"), eq(1)))
            .thenReturn(List.of(cpu1));

        List<Component> result = componentService.searchComponents(1, "14600");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getBrand()).isEqualTo("Intel");
    }
}
