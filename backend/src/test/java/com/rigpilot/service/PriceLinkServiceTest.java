package com.rigpilot.service;

import com.rigpilot.dto.ComponentLinkDto;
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

        when(componentRepository.findByIdAndStatus(1L, 1)).thenReturn(Optional.of(cpu));

        List<ComponentLinkDto> links = priceLinkService.generateLinks(List.of(1L));

        assertThat(links).hasSize(1);
        assertThat(links.get(0).getUrl())
                .contains("https://search.jd.com/Search?keyword=")
                .contains("i5-14600KF");
        assertThat(links.get(0).getName()).isEqualTo("i5-14600KF 散片");
    }

    @Test
    void shouldSkipMissingComponents() {
        when(componentRepository.findByIdAndStatus(999L, 1)).thenReturn(Optional.empty());

        List<ComponentLinkDto> links = priceLinkService.generateLinks(List.of(999L));

        assertThat(links).isEmpty();
    }

    @Test
    void shouldReturnEmptyListForNullIds() {
        assertThat(priceLinkService.generateLinks(null)).isEmpty();
    }
}
