package com.rigpilot.repository;

import com.rigpilot.entity.Component;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComponentRepository extends JpaRepository<Component, Long> {

    List<Component> findByCategoryIdAndStatusOrderByNameAsc(Integer categoryId, Integer status);

    List<Component> findByCategoryIdAndNameContainingAndStatusOrderByNameAsc(
            Integer categoryId, String name, Integer status);

    Optional<Component> findByIdAndStatus(Long id, Integer status);
}
