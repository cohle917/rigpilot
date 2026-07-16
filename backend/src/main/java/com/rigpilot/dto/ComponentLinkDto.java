package com.rigpilot.dto;

import java.math.BigDecimal;

public class ComponentLinkDto {
    private Long componentId;
    private String name;
    private String brand;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String url;

    public ComponentLinkDto() {}

    public ComponentLinkDto(Long componentId, String name, String brand,
                             BigDecimal priceMin, BigDecimal priceMax, String url) {
        this.componentId = componentId;
        this.name = name;
        this.brand = brand;
        this.priceMin = priceMin;
        this.priceMax = priceMax;
        this.url = url;
    }

    public Long getComponentId() { return componentId; }
    public void setComponentId(Long componentId) { this.componentId = componentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public BigDecimal getPriceMin() { return priceMin; }
    public void setPriceMin(BigDecimal priceMin) { this.priceMin = priceMin; }
    public BigDecimal getPriceMax() { return priceMax; }
    public void setPriceMax(BigDecimal priceMax) { this.priceMax = priceMax; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}
