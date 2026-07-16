package com.rigpilot.service;

import com.rigpilot.dto.ComponentLinkDto;
import com.rigpilot.entity.Component;
import com.rigpilot.repository.ComponentRepository;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class PriceLinkService {

    private static final String JD_SEARCH_URL = "https://search.jd.com/Search?keyword=";

    private final ComponentRepository componentRepository;

    public PriceLinkService(ComponentRepository componentRepository) {
        this.componentRepository = componentRepository;
    }

    public List<ComponentLinkDto> generateLinks(List<Long> componentIds) {
        if (componentIds == null || componentIds.isEmpty()) {
            return List.of();
        }
        List<ComponentLinkDto> links = new ArrayList<>();
        for (Long id : componentIds) {
            componentRepository.findByIdAndStatus(id, 1).ifPresent(component -> {
                String encodedKeyword = URLEncoder.encode(
                        component.getSearchKeyword(), StandardCharsets.UTF_8);
                links.add(new ComponentLinkDto(
                        component.getId(),
                        component.getName(),
                        component.getBrand(),
                        component.getPriceMin(),
                        component.getPriceMax(),
                        JD_SEARCH_URL + encodedKeyword
                ));
            });
        }
        return links;
    }
}
