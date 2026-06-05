package com.pcdiy.service;

import com.pcdiy.dto.ComponentLinkDto;
import com.pcdiy.entity.Component;
import com.pcdiy.repository.ComponentRepository;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class PriceLinkService {

    private static final String SHIHUO_SEARCH_URL = "https://www.shihuo.cn/search?k=";

    private final ComponentRepository componentRepository;

    public PriceLinkService(ComponentRepository componentRepository) {
        this.componentRepository = componentRepository;
    }

    public List<ComponentLinkDto> generateLinks(List<Long> componentIds) {
        List<ComponentLinkDto> links = new ArrayList<>();
        for (Long id : componentIds) {
            componentRepository.findById(id).ifPresent(component -> {
                String encodedKeyword = URLEncoder.encode(
                        component.getSearchKeyword(), StandardCharsets.UTF_8);
                links.add(new ComponentLinkDto(
                        component.getId(),
                        component.getName(),
                        component.getBrand(),
                        component.getPriceMin(),
                        component.getPriceMax(),
                        SHIHUO_SEARCH_URL + encodedKeyword
                ));
            });
        }
        return links;
    }
}
