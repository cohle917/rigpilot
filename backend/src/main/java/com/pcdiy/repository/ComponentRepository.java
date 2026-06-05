package com.pcdiy.repository;

import com.pcdiy.entity.Component;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComponentRepository extends JpaRepository<Component, Long> {

    List<Component> findByCategoryIdAndStatusOrderByNameAsc(Integer categoryId, Integer status);

    List<Component> findByCategoryIdAndNameContainingAndStatusOrderByNameAsc(
            Integer categoryId, String name, Integer status);
}
