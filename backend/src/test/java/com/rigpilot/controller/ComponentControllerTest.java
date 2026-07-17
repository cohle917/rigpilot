package com.rigpilot.controller;

import com.rigpilot.entity.Component;
import com.rigpilot.service.ComponentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ComponentController.class)
class ComponentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ComponentService componentService;

    @Test
    void shouldReturnComponentsByCategoryId() throws Exception {
        Component cpu = createComponent(1L, 1, "i5-14600KF 散片", "Intel", 1800, 2000);

        when(componentService.getComponentsByCategory(1)).thenReturn(List.of(cpu));

        mockMvc.perform(get("/api/components?categoryId=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].name").value("i5-14600KF 散片"));
    }

    @Test
    void shouldReturnUnifiedErrorWhenCategoryIdIsMissing() throws Exception {
        mockMvc.perform(get("/api/components"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("缺少必要参数: categoryId"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void shouldReturnSingleComponent() throws Exception {
        Component cpu = createComponent(1L, 1, "i5-14600KF 散片", "Intel", 1800, 2000);

        when(componentService.getComponentById(1L)).thenReturn(cpu);

        mockMvc.perform(get("/api/components/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.name").value("i5-14600KF 散片"));
    }

    @Test
    void shouldReturn404WhenComponentNotFound() throws Exception {
        when(componentService.getComponentById(999L)).thenReturn(null);

        mockMvc.perform(get("/api/components/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("配件不存在"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void shouldSearchComponents() throws Exception {
        Component cpu = createComponent(1L, 1, "i5-14600KF 散片", "Intel", 1800, 2000);

        when(componentService.searchComponents(1, "14600")).thenReturn(List.of(cpu));

        mockMvc.perform(get("/api/components/search?keyword=14600&categoryId=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].name").value("i5-14600KF 散片"));
    }

    private Component createComponent(Long id, Integer categoryId, String name,
                                       String brand, int min, int max) {
        Component c = new Component();
        c.setId(id);
        c.setCategoryId(categoryId);
        c.setName(name);
        c.setBrand(brand);
        c.setPriceMin(new BigDecimal(min));
        c.setPriceMax(new BigDecimal(max));
        c.setSearchKeyword(name);
        c.setStatus(1);
        return c;
    }
}
