package com.rigpilot.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rigpilot.dto.ComponentLinkDto;
import com.rigpilot.dto.PriceLinkRequest;
import com.rigpilot.service.PriceLinkService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PriceLinkController.class)
class PriceLinkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PriceLinkService priceLinkService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldGenerateLinks() throws Exception {
        ComponentLinkDto link = new ComponentLinkDto(
                1L, "i5-14600KF 散片", "Intel",
                new BigDecimal("1800"), new BigDecimal("2000"),
                "https://www.shihuo.cn/search?k=i5-14600KF+%E6%95%A3%E7%89%87");

        when(priceLinkService.generateLinks(any())).thenReturn(List.of(link));

        PriceLinkRequest request = new PriceLinkRequest();
        request.setComponentIds(List.of(1L));

        mockMvc.perform(post("/api/price/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].url").isNotEmpty())
                .andExpect(jsonPath("$.data[0].priceMin").value(1800));
    }

    @Test
    void shouldRejectEmptyComponentIds() throws Exception {
        PriceLinkRequest request = new PriceLinkRequest();
        request.setComponentIds(List.of());

        mockMvc.perform(post("/api/price/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("至少选择一个配件"))
                .andExpect(jsonPath("$.data").doesNotExist());
    }
}
