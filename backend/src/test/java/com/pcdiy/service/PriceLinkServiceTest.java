package com.pcdiy.service;

import com.pcdiy.dto.ComponentLinkDto;
import com.pcdiy.entity.Component;
import com.pcdiy.repository.ComponentRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriceLinkServiceTest {

    @Mock
    private ComponentRepository componentRepository;

    @InjectMocks
    private PriceLinkService priceLinkService;

    @Test
    void shouldGenerateLinksForGivenIds() {
        Component cpu = new Component();
        cpu.setId(1L);
        cpu.setName("i5-14600KF 散片");
        cpu.setBrand("Intel");
        cpu.setPriceMin(new BigDecimal("1800"));
        cpu.setPriceMax(new BigDecimal("2000"));
        cpu.setSearchKeyword("i5-14600KF 散片");

        when(componentRepository.findById(1L)).thenReturn(Optional.of(cpu));

        List<ComponentLinkDto> links = priceLinkService.generateLinks(List.of(1L));

        assertThat(links).hasSize(1);
        assertThat(links.get(0).getUrl())
                .isEqualTo("https://www.shihuo.cn/search?k=i5-14600KF+%E6%95%A3%E7%89%87");
        assertThat(links.get(0).getName()).isEqualTo("i5-14600KF 散片");
    }

    @Test
    void shouldSkipMissingComponents() {
        when(componentRepository.findById(999L)).thenReturn(Optional.empty());

        List<ComponentLinkDto> links = priceLinkService.generateLinks(List.of(999L));

        assertThat(links).isEmpty();
    }
}
