# PC DIY 攒机助手 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a PC component selection tool where users pick parts across 8 categories, see estimated price ranges, and jump to 识货 for actual price comparison.

**Architecture:** Vue 3 SPA frontend communicates with Spring Boot 3 REST API. MySQL stores component catalog. No authentication, no persistence of user selections — pure ephemeral builder tool.

**Tech Stack:** Vue 3 + Vite + Vue Router 4 + Pinia + Axios | Spring Boot 3 + Spring Data JPA + MySQL | Vitest + JUnit 5 + MockMvc

---

## File Structure

```
diy/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/pcdiy/
│       │   ├── PcDiyApplication.java
│       │   ├── config/
│       │   │   ├── CorsConfig.java
│       │   │   └── GlobalExceptionHandler.java
│       │   ├── entity/
│       │   │   ├── Category.java
│       │   │   └── Component.java
│       │   ├── repository/
│       │   │   ├── CategoryRepository.java
│       │   │   └── ComponentRepository.java
│       │   ├── service/
│       │   │   ├── CategoryService.java
│       │   │   ├── ComponentService.java
│       │   │   └── PriceLinkService.java
│       │   ├── controller/
│       │   │   ├── CategoryController.java
│       │   │   ├── ComponentController.java
│       │   │   └── PriceLinkController.java
│       │   └── dto/
│       │       ├── ComponentLinkDto.java
│       │       └── PriceLinkRequest.java
│       ├── main/resources/
│       │   ├── application.yml
│       │   ├── schema.sql
│       │   └── data.sql
│       └── test/java/com/pcdiy/
│           ├── service/
│           │   ├── CategoryServiceTest.java
│           │   ├── ComponentServiceTest.java
│           │   └── PriceLinkServiceTest.java
│           └── controller/
│               ├── CategoryControllerTest.java
│               ├── ComponentControllerTest.java
│               └── PriceLinkControllerTest.java
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── style.css
│       ├── router/
│       │   └── index.js
│       ├── stores/
│       │   └── build.js
│       ├── api/
│       │   └── index.js
│       ├── components/
│       │   ├── BuildList.vue
│       │   ├── ComponentCard.vue
│       │   ├── ComponentGrid.vue
│       │   ├── CategoryTabs.vue
│       │   └── PriceSummary.vue
│       ├── pages/
│       │   ├── BuilderPage.vue
│       │   └── ComparePage.vue
│       └── __tests__/
│           ├── buildStore.spec.js
│           └── ComponentCard.spec.js
└── docs/superpowers/
    ├── specs/2026-06-05-pc-diy-builder-design.md
    └── plans/2026-06-05-pc-diy-builder-plan.md
```

---

### Task 1: Backend Project Scaffolding

**Files:**
- Create: `backend/pom.xml`
- Create: `backend/src/main/java/com/pcdiy/PcDiyApplication.java`
- Create: `backend/src/main/resources/application.yml`

- [ ] **Step 1: Create pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.0</version>
    </parent>

    <groupId>com.pcdiy</groupId>
    <artifactId>pc-diy-builder</artifactId>
    <version>1.0.0</version>
    <name>PC DIY Builder</name>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Create application entry point**

```java
package com.pcdiy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PcDiyApplication {
    public static void main(String[] args) {
        SpringApplication.run(PcDiyApplication.class, args);
    }
}
```

- [ ] **Step 3: Create application.yml**

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/pc_diy?useUnicode=true&characterEncoding=utf-8&createDatabaseIfNotExist=true
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
  sql:
    init:
      mode: always
      schema-locations: classpath:schema.sql
      data-locations: classpath:data.sql
```

- [ ] **Step 4: Commit**

```bash
cd e:/Projects/diy && git add backend/ && git commit -m "feat: scaffold Spring Boot project"
```

---

### Task 2: Database Schema and Seed Data

**Files:**
- Create: `backend/src/main/resources/schema.sql`
- Create: `backend/src/main/resources/data.sql`

- [ ] **Step 1: Create schema.sql**

```sql
DROP TABLE IF EXISTS component;
DROP TABLE IF EXISTS category;

CREATE TABLE category (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(32) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE component (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    name VARCHAR(128) NOT NULL,
    brand VARCHAR(64) NOT NULL,
    specs TEXT,
    image_url VARCHAR(512),
    price_min DECIMAL(10,2) NOT NULL,
    price_max DECIMAL(10,2) NOT NULL,
    search_keyword VARCHAR(256) NOT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES category(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

- [ ] **Step 2: Create data.sql with 8 categories**

```sql
-- 品类
INSERT INTO category (id, name, sort_order) VALUES
(1, 'CPU', 1),
(2, '主板', 2),
(3, '显卡', 3),
(4, '内存', 4),
(5, '硬盘', 5),
(6, '机箱', 6),
(7, '电源', 7),
(8, '散热器', 8);
```

- [ ] **Step 3: Create data.sql with seed components**

Append to `data.sql`:

```sql
-- CPU
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(1, 'i5-14600KF 散片', 'Intel', '{"cores":14,"threads":20,"socket":"LGA1700"}', 1800, 2000, 'i5-14600KF 散片', 1),
(1, 'i7-14700KF 散片', 'Intel', '{"cores":20,"threads":28,"socket":"LGA1700"}', 2500, 2800, 'i7-14700KF 散片', 1),
(1, 'R5 7500F 散片', 'AMD', '{"cores":6,"threads":12,"socket":"AM5"}', 900, 1050, 'R5-7500F 散片', 1),
(1, 'R7 7800X3D 散片', 'AMD', '{"cores":8,"threads":16,"socket":"AM5"}', 2200, 2500, 'R7-7800X3D 散片', 1);

-- 主板
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(2, '华硕 TUF GAMING B760M-PLUS WIFI II', '华硕', '{"socket":"LGA1700","chipset":"B760","form_factor":"M-ATX"}', 1000, 1150, '华硕 TUF B760M-PLUS WIFI II', 1),
(2, '微星 MAG B760M MORTAR WIFI II', '微星', '{"socket":"LGA1700","chipset":"B760","form_factor":"M-ATX"}', 950, 1100, '微星 MAG B760M MORTAR WIFI II', 1),
(2, '技嘉 B650M AORUS ELITE AX', '技嘉', '{"socket":"AM5","chipset":"B650","form_factor":"M-ATX"}', 1100, 1250, '技嘉 B650M AORUS ELITE AX', 1);

-- 显卡
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(3, '七彩虹 iGame RTX 4070 SUPER Ultra W OC 12G', '七彩虹', '{"vram":"12GB","chip":"RTX 4070 SUPER"}', 4500, 4900, '七彩虹 RTX 4070 SUPER', 1),
(3, '华硕 TUF RTX 4070 Ti SUPER O16G GAMING', '华硕', '{"vram":"16GB","chip":"RTX 4070 Ti SUPER"}', 6200, 6700, '华硕 RTX 4070 Ti SUPER', 1),
(3, '微星 RTX 4060 Ti GAMING X 8G', '微星', '{"vram":"8GB","chip":"RTX 4060 Ti"}', 2800, 3100, '微星 RTX 4060 Ti', 1);

-- 内存
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(4, '金士顿 FURY Beast DDR5 6000 16GB×2', '金士顿', '{"type":"DDR5","speed":6000,"capacity":"32GB(16G×2)"}', 650, 750, '金士顿 DDR5 6000 16G×2', 1),
(4, '芝奇 Trident Z5 RGB DDR5 6400 16GB×2', '芝奇', '{"type":"DDR5","speed":6400,"capacity":"32GB(16G×2)"}', 750, 850, '芝奇 DDR5 6400 16G×2', 1),
(4, '光威 天策 DDR5 6000 16GB×2', '光威', '{"type":"DDR5","speed":6000,"capacity":"32GB(16G×2)"}', 550, 620, '光威 DDR5 6000 16G×2', 1);

-- 硬盘
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(5, '三星 990 PRO 1TB', '三星', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 600, 700, '三星 990 PRO 1TB', 1),
(5, '致态 TiPlus7100 1TB', '致态', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 450, 520, '致态 TiPlus7100 1TB', 1),
(5, '西部数据 SN770 1TB', '西部数据', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 420, 480, '西数 SN770 1TB', 1);

-- 机箱
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(6, '联力 LANCOOL 216', '联力', '{"form_factor":"ATX","type":"中塔"}', 400, 480, '联力 LANCOOL 216', 1),
(6, '乔思伯 D31 MESH', '乔思伯', '{"form_factor":"M-ATX","type":"紧凑型"}', 250, 320, '乔思伯 D31 MESH', 1),
(6, '先马 黑洞', '先马', '{"form_factor":"ATX","type":"中塔静音"}', 200, 260, '先马 黑洞', 1);

-- 电源
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(7, '海韵 FOCUS GX-750', '海韵', '{"wattage":750,"rating":"80Plus Gold","modular":"全模组"}', 650, 750, '海韵 FOCUS GX-750', 1),
(7, '振华 LEADEX III 650W', '振华', '{"wattage":650,"rating":"80Plus Gold","modular":"全模组"}', 500, 580, '振华 LEADEX III 650W', 1),
(7, '长城 G7 650W', '长城', '{"wattage":650,"rating":"80Plus Gold","modular":"全模组"}', 400, 480, '长城 G7 650W', 1);

-- 散热器
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(8, '利民 PA120 SE', '利民', '{"type":"风冷","height":155}', 130, 160, '利民 PA120 SE', 1),
(8, '九州风神 玄冰400', '九州风神', '{"type":"风冷","height":155}', 70, 90, '九州风神 玄冰400', 1),
(8, '瓦尔基里 C360', '瓦尔基里', '{"type":"360水冷","radiator":360}', 350, 420, '瓦尔基里 C360', 1);
```

- [ ] **Step 4: Commit**

```bash
git add backend/src/main/resources/schema.sql backend/src/main/resources/data.sql && git commit -m "feat: add database schema and seed data"
```

---

### Task 3: Entity Classes

**Files:**
- Create: `backend/src/main/java/com/pcdiy/entity/Category.java`
- Create: `backend/src/main/java/com/pcdiy/entity/Component.java`

- [ ] **Step 1: Create Category entity**

```java
package com.pcdiy.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 32)
    private String name;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    public Category() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
}
```

- [ ] **Step 2: Create Component entity**

```java
package com.pcdiy.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "component")
public class Component {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category_id", nullable = false)
    private Integer categoryId;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(nullable = false, length = 64)
    private String brand;

    @Column(columnDefinition = "TEXT")
    private String specs;

    @Column(name = "image_url", length = 512)
    private String imageUrl;

    @Column(name = "price_min", nullable = false, precision = 10, scale = 2)
    private BigDecimal priceMin;

    @Column(name = "price_max", nullable = false, precision = 10, scale = 2)
    private BigDecimal priceMax;

    @Column(name = "search_keyword", nullable = false, length = 256)
    private String searchKeyword;

    @Column(nullable = false)
    private Integer status = 1;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    public Component() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getSpecs() { return specs; }
    public void setSpecs(String specs) { this.specs = specs; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public BigDecimal getPriceMin() { return priceMin; }
    public void setPriceMin(BigDecimal priceMin) { this.priceMin = priceMin; }
    public BigDecimal getPriceMax() { return priceMax; }
    public void setPriceMax(BigDecimal priceMax) { this.priceMax = priceMax; }
    public String getSearchKeyword() { return searchKeyword; }
    public void setSearchKeyword(String searchKeyword) { this.searchKeyword = searchKeyword; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
```

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/java/com/pcdiy/entity/ && git commit -m "feat: add JPA entity classes"
```

---

### Task 4: Repository Interfaces

**Files:**
- Create: `backend/src/main/java/com/pcdiy/repository/CategoryRepository.java`
- Create: `backend/src/main/java/com/pcdiy/repository/ComponentRepository.java`

- [ ] **Step 1: Create CategoryRepository**

```java
package com.pcdiy.repository;

import com.pcdiy.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    List<Category> findAllByOrderBySortOrderAsc();
}
```

- [ ] **Step 2: Create ComponentRepository**

```java
package com.pcdiy.repository;

import com.pcdiy.entity.Component;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComponentRepository extends JpaRepository<Component, Long> {

    List<Component> findByCategoryIdAndStatusOrderByNameAsc(Integer categoryId, Integer status);

    List<Component> findByCategoryIdAndNameContainingAndStatusOrderByNameAsc(
            Integer categoryId, String name, Integer status);
}
```

- [ ] **Step 3: Commit**

```bash
git add -A && git commit -m "feat: add JPA repository interfaces"
```

---

### Task 5: Category Service & Tests

**Files:**
- Create: `backend/src/main/java/com/pcdiy/service/CategoryService.java`
- Create: `backend/src/test/java/com/pcdiy/service/CategoryServiceTest.java`

- [ ] **Step 1: Write the failing test**

```java
package com.pcdiy.service;

import com.pcdiy.entity.Category;
import com.pcdiy.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category cpu, motherboard;

    @BeforeEach
    void setUp() {
        cpu = new Category();
        cpu.setId(1);
        cpu.setName("CPU");
        cpu.setSortOrder(1);

        motherboard = new Category();
        motherboard.setId(2);
        motherboard.setName("主板");
        motherboard.setSortOrder(2);
    }

    @Test
    void shouldReturnAllCategoriesOrderedBySortOrder() {
        when(categoryRepository.findAllByOrderBySortOrderAsc())
                .thenReturn(List.of(cpu, motherboard));

        List<Category> result = categoryService.getAllCategories();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("CPU");
        assertThat(result.get(1).getName()).isEqualTo("主板");
    }
}
```

Run: `cd backend && mvn test -pl . -Dtest=CategoryServiceTest -DfailIfNoTests=false`
Expected: FAIL — `java: cannot find symbol: class CategoryService`

- [ ] **Step 2: Write minimal implementation**

```java
package com.pcdiy.service;

import com.pcdiy.entity.Category;
import com.pcdiy.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc();
    }
}
```

- [ ] **Step 3: Run test to verify it passes**

Run: `cd backend && mvn test -pl . -Dtest=CategoryServiceTest`
Expected: PASS

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat: add CategoryService with unit test"
```

---

### Task 6: Category Controller & Tests

**Files:**
- Create: `backend/src/main/java/com/pcdiy/controller/CategoryController.java`
- Create: `backend/src/test/java/com/pcdiy/controller/CategoryControllerTest.java`

- [ ] **Step 1: Write the failing test**

```java
package com.pcdiy.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pcdiy.entity.Category;
import com.pcdiy.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CategoryService categoryService;

    @Test
    void shouldReturnAllCategories() throws Exception {
        Category cpu = new Category();
        cpu.setId(1);
        cpu.setName("CPU");
        cpu.setSortOrder(1);

        Category mb = new Category();
        mb.setId(2);
        mb.setName("主板");
        mb.setSortOrder(2);

        when(categoryService.getAllCategories()).thenReturn(List.of(cpu, mb));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("CPU"))
                .andExpect(jsonPath("$[1].name").value("主板"));
    }
}
```

- [ ] **Step 2: Write minimal implementation**

```java
package com.pcdiy.controller;

import com.pcdiy.entity.Category;
import com.pcdiy.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<Category> getAllCategories() {
        return categoryService.getAllCategories();
    }
}
```

- [ ] **Step 3: Run test to verify it passes**

Run: `cd backend && mvn test -pl . -Dtest=CategoryControllerTest`
Expected: PASS

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat: add CategoryController with integration test"
```

---

### Task 7: Component Service & Tests

**Files:**
- Create: `backend/src/main/java/com/pcdiy/service/ComponentService.java`
- Create: `backend/src/test/java/com/pcdiy/service/ComponentServiceTest.java`

- [ ] **Step 1: Write the failing test**

```java
package com.pcdiy.service;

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
        when(componentRepository.findById(1L)).thenReturn(Optional.of(cpu1));

        Component result = componentService.getComponentById(1L);

        assertThat(result.getName()).isEqualTo("i5-14600KF 散片");
    }

    @Test
    void shouldReturnNullWhenComponentNotFound() {
        when(componentRepository.findById(999L)).thenReturn(Optional.empty());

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
```

- [ ] **Step 2: Write minimal implementation**

```java
package com.pcdiy.service;

import com.pcdiy.entity.Component;
import com.pcdiy.repository.ComponentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ComponentService {

    private final ComponentRepository componentRepository;

    public ComponentService(ComponentRepository componentRepository) {
        this.componentRepository = componentRepository;
    }

    public List<Component> getComponentsByCategory(Integer categoryId) {
        return componentRepository.findByCategoryIdAndStatusOrderByNameAsc(categoryId, 1);
    }

    public Component getComponentById(Long id) {
        return componentRepository.findById(id).orElse(null);
    }

    public List<Component> searchComponents(Integer categoryId, String keyword) {
        return componentRepository
                .findByCategoryIdAndNameContainingAndStatusOrderByNameAsc(categoryId, keyword, 1);
    }
}
```

- [ ] **Step 3: Run test to verify it passes**

Run: `cd backend && mvn test -pl . -Dtest=ComponentServiceTest`
Expected: PASS

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat: add ComponentService with unit tests"
```

---

### Task 8: Component Controller & Tests

**Files:**
- Create: `backend/src/main/java/com/pcdiy/controller/ComponentController.java`
- Create: `backend/src/test/java/com/pcdiy/controller/ComponentControllerTest.java`

- [ ] **Step 1: Write the failing test**

```java
package com.pcdiy.controller;

import com.pcdiy.entity.Component;
import com.pcdiy.service.ComponentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("i5-14600KF 散片"));
    }

    @Test
    void shouldReturnSingleComponent() throws Exception {
        Component cpu = createComponent(1L, 1, "i5-14600KF 散片", "Intel", 1800, 2000);

        when(componentService.getComponentById(1L)).thenReturn(cpu);

        mockMvc.perform(get("/api/components/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("i5-14600KF 散片"));
    }

    @Test
    void shouldReturn404WhenComponentNotFound() throws Exception {
        when(componentService.getComponentById(999L)).thenReturn(null);

        mockMvc.perform(get("/api/components/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldSearchComponents() throws Exception {
        Component cpu = createComponent(1L, 1, "i5-14600KF 散片", "Intel", 1800, 2000);

        when(componentService.searchComponents(1, "14600")).thenReturn(List.of(cpu));

        mockMvc.perform(get("/api/components/search?keyword=14600&categoryId=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("i5-14600KF 散片"));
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
```

- [ ] **Step 2: Write minimal implementation**

```java
package com.pcdiy.controller;

import com.pcdiy.entity.Component;
import com.pcdiy.service.ComponentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/components")
public class ComponentController {

    private final ComponentService componentService;

    public ComponentController(ComponentService componentService) {
        this.componentService = componentService;
    }

    @GetMapping
    public List<Component> getComponents(@RequestParam Integer categoryId) {
        return componentService.getComponentsByCategory(categoryId);
    }

    @GetMapping("/search")
    public List<Component> searchComponents(
            @RequestParam String keyword,
            @RequestParam(required = false) Integer categoryId) {
        return componentService.searchComponents(categoryId, keyword);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Component> getComponent(@PathVariable Long id) {
        Component component = componentService.getComponentById(id);
        if (component == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(component);
    }
}
```

- [ ] **Step 3: Run test to verify it passes**

Run: `cd backend && mvn test -pl . -Dtest=ComponentControllerTest`
Expected: PASS

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat: add ComponentController with integration tests"
```

---

### Task 9: PriceLink Service & Controller & DTOs

**Files:**
- Create: `backend/src/main/java/com/pcdiy/dto/PriceLinkRequest.java`
- Create: `backend/src/main/java/com/pcdiy/dto/ComponentLinkDto.java`
- Create: `backend/src/main/java/com/pcdiy/service/PriceLinkService.java`
- Create: `backend/src/main/java/com/pcdiy/controller/PriceLinkController.java`
- Create: `backend/src/test/java/com/pcdiy/service/PriceLinkServiceTest.java`
- Create: `backend/src/test/java/com/pcdiy/controller/PriceLinkControllerTest.java`

- [ ] **Step 1: Create DTOs**

```java
package com.pcdiy.dto;

import java.util.List;

public class PriceLinkRequest {
    private List<Long> componentIds;

    public List<Long> getComponentIds() { return componentIds; }
    public void setComponentIds(List<Long> componentIds) { this.componentIds = componentIds; }
}
```

```java
package com.pcdiy.dto;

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
```

- [ ] **Step 2: Write PriceLinkService test**

```java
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
```

- [ ] **Step 3: Write PriceLink service**

```java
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
```

Run: `cd backend && mvn test -pl . -Dtest=PriceLinkServiceTest`
Expected: PASS

- [ ] **Step 4: Write PriceLinkController test**

```java
package com.pcdiy.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pcdiy.dto.ComponentLinkDto;
import com.pcdiy.dto.PriceLinkRequest;
import com.pcdiy.service.PriceLinkService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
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
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].url").isNotEmpty())
                .andExpect(jsonPath("$[0].priceMin").value(1800));
    }
}
```

- [ ] **Step 5: Write PriceLink controller**

```java
package com.pcdiy.controller;

import com.pcdiy.dto.ComponentLinkDto;
import com.pcdiy.dto.PriceLinkRequest;
import com.pcdiy.service.PriceLinkService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/price")
public class PriceLinkController {

    private final PriceLinkService priceLinkService;

    public PriceLinkController(PriceLinkService priceLinkService) {
        this.priceLinkService = priceLinkService;
    }

    @PostMapping("/links")
    public List<ComponentLinkDto> generateLinks(@RequestBody PriceLinkRequest request) {
        return priceLinkService.generateLinks(request.getComponentIds());
    }
}
```

Run: `cd backend && mvn test -pl . -Dtest=PriceLinkControllerTest`
Expected: PASS

- [ ] **Step 6: Commit**

```bash
git add -A && git commit -m "feat: add PriceLink service and controller with DTOs"
```

---

### Task 10: Global Exception Handler & CORS Config

**Files:**
- Create: `backend/src/main/java/com/pcdiy/config/GlobalExceptionHandler.java`
- Create: `backend/src/main/java/com/pcdiy/config/CorsConfig.java`

- [ ] **Step 1: Create global exception handler**

```java
package com.pcdiy.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParam(
            MissingServletRequestParameterException e) {
        return ResponseEntity.badRequest().body(Map.of(
                "code", 400,
                "message", "缺少必要参数: " + e.getParameterName()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "code", 500,
                "message", "服务器内部错误"
        ));
    }
}
```

- [ ] **Step 2: Create CORS config**

```java
package com.pcdiy.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:5173")
                        .allowedMethods("GET", "POST")
                        .allowedHeaders("*");
            }
        };
    }
}
```

- [ ] **Step 3: Run all backend tests**

Run: `cd backend && mvn test`
Expected: ALL PASS

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat: add global exception handler and CORS config"
```

---

### Task 11: Frontend Project Scaffolding

**Files:**
- Create: `frontend/package.json`
- Create: `frontend/vite.config.js`
- Create: `frontend/index.html`

- [ ] **Step 1: Create package.json**

```json
{
  "name": "pc-diy-frontend",
  "version": "1.0.0",
  "private": true,
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview",
    "test": "vitest run",
    "test:watch": "vitest"
  },
  "dependencies": {
    "vue": "^3.4.0",
    "vue-router": "^4.3.0",
    "pinia": "^2.1.0",
    "axios": "^1.6.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.0",
    "vite": "^5.4.0",
    "vitest": "^2.0.0",
    "@vue/test-utils": "^2.4.0",
    "jsdom": "^24.0.0"
  }
}
```

- [ ] **Step 2: Create vite.config.js**

```js
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  test: {
    environment: 'jsdom'
  }
})
```

- [ ] **Step 3: Create index.html**

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>攒机助手</title>
</head>
<body>
  <div id="app"></div>
  <script type="module" src="/src/main.js"></script>
</body>
</html>
```

- [ ] **Step 4: Install dependencies**

```bash
cd frontend && npm install
```

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat: scaffold Vue 3 frontend project"
```

---

### Task 12: Frontend API Layer

**Files:**
- Create: `frontend/src/api/index.js`

- [ ] **Step 1: Write API module**

```js
import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 5000
})

api.interceptors.response.use(
  response => response.data,
  error => {
    const message = error.response?.data?.message || '网络错误，请稍后重试'
    console.error('API Error:', message)
    return Promise.reject(error)
  }
)

export function fetchCategories() {
  return api.get('/categories')
}

export function fetchComponents(categoryId) {
  return api.get('/components', { params: { categoryId } })
}

export function fetchComponent(id) {
  return api.get(`/components/${id}`)
}

export function searchComponents(keyword, categoryId) {
  return api.get('/components/search', { params: { keyword, categoryId } })
}

export function generatePriceLinks(componentIds) {
  return api.post('/price/links', { componentIds })
}
```

- [ ] **Step 2: Commit**

```bash
git add -A && git commit -m "feat: add frontend API layer with axios"
```

---

### Task 13: Pinia Build Store & Tests

**Files:**
- Create: `frontend/src/stores/build.js`
- Create: `frontend/src/__tests__/buildStore.spec.js`

- [ ] **Step 1: Write the failing store test**

```js
import { describe, it, expect, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useBuildStore } from '../../stores/build.js'

describe('buildStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('starts with empty selection', () => {
    const store = useBuildStore()
    expect(store.selectedComponents).toEqual({})
  })

  it('selectComponent sets component by category', () => {
    const store = useBuildStore()
    const cpu = { id: 1, categoryId: 1, name: 'i5-14600KF', priceMin: 1800, priceMax: 2000, brand: 'Intel' }

    store.selectComponent(1, cpu)

    expect(store.selectedComponents[1]).toEqual(cpu)
  })

  it('removeComponent clears selection for a category', () => {
    const store = useBuildStore()
    const cpu = { id: 1, categoryId: 1, name: 'i5-14600KF', priceMin: 1800, priceMax: 2000, brand: 'Intel' }

    store.selectComponent(1, cpu)
    expect(store.selectedComponents[1]).toBeDefined()

    store.removeComponent(1)
    expect(store.selectedComponents[1]).toBeUndefined()
  })

  it('totalPriceMin sums all selected component priceMin values', () => {
    const store = useBuildStore()
    store.selectComponent(1, { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 })
    store.selectComponent(2, { id: 10, categoryId: 2, name: 'MB', priceMin: 1000, priceMax: 1150 })

    expect(store.totalPriceMin).toBe(2800)
  })

  it('totalPriceMax sums all selected component priceMax values', () => {
    const store = useBuildStore()
    store.selectComponent(1, { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 })
    store.selectComponent(3, { id: 30, categoryId: 3, name: 'GPU', priceMin: 4500, priceMax: 4900 })

    expect(store.totalPriceMax).toBe(6900)
  })

  it('selectedIds returns array of selected component ids', () => {
    const store = useBuildStore()
    store.selectComponent(1, { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 })
    store.selectComponent(3, { id: 30, categoryId: 3, name: 'GPU', priceMin: 4500, priceMax: 4900 })

    expect(store.selectedIds).toEqual([1, 30])
  })

  it('selectedCategoriesCount returns count of selected categories', () => {
    const store = useBuildStore()
    store.selectComponent(1, { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 })
    store.selectComponent(3, { id: 30, categoryId: 3, name: 'GPU', priceMin: 4500, priceMax: 4900 })

    expect(store.selectedCategoriesCount).toBe(2)
  })

  it('clearAll resets everything', () => {
    const store = useBuildStore()
    store.selectComponent(1, { id: 1, categoryId: 1, name: 'CPU', priceMin: 1800, priceMax: 2000 })
    store.clearAll()

    expect(store.selectedComponents).toEqual({})
    expect(store.totalPriceMin).toBe(0)
  })
})
```

- [ ] **Step 2: Run test to verify it fails**

Run: `cd frontend && npx vitest run`
Expected: FAIL

- [ ] **Step 3: Write the store**

```js
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useBuildStore = defineStore('build', () => {
  const selectedComponents = ref({})

  const totalPriceMin = computed(() =>
    Object.values(selectedComponents.value)
      .reduce((sum, c) => sum + (c.priceMin || 0), 0)
  )

  const totalPriceMax = computed(() =>
    Object.values(selectedComponents.value)
      .reduce((sum, c) => sum + (c.priceMax || 0), 0)
  )

  const selectedIds = computed(() =>
    Object.values(selectedComponents.value).map(c => c.id)
  )

  const selectedCategoriesCount = computed(() =>
    Object.keys(selectedComponents.value).length
  )

  function selectComponent(categoryId, component) {
    selectedComponents.value = {
      ...selectedComponents.value,
      [categoryId]: component
    }
  }

  function removeComponent(categoryId) {
    const next = { ...selectedComponents.value }
    delete next[categoryId]
    selectedComponents.value = next
  }

  function clearAll() {
    selectedComponents.value = {}
  }

  return {
    selectedComponents,
    totalPriceMin,
    totalPriceMax,
    selectedIds,
    selectedCategoriesCount,
    selectComponent,
    removeComponent,
    clearAll
  }
})
```

- [ ] **Step 4: Run test to verify it passes**

Run: `cd frontend && npx vitest run`
Expected: ALL PASS

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat: add Pinia build store with unit tests"
```

---

### Task 14: Router

**Files:**
- Create: `frontend/src/router/index.js`

- [ ] **Step 1: Write router**

```js
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'builder',
    component: () => import('../pages/BuilderPage.vue')
  },
  {
    path: '/compare',
    name: 'compare',
    component: () => import('../pages/ComparePage.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
```

- [ ] **Step 2: Commit**

```bash
git add -A && git commit -m "feat: add Vue Router configuration"
```

---

### Task 15: CategoryTabs Component

**Files:**
- Create: `frontend/src/components/CategoryTabs.vue`

- [ ] **Step 1: Write CategoryTabs component**

```vue
<template>
  <div class="category-tabs">
    <button
      v-for="cat in categories"
      :key="cat.id"
      :class="['tab', { active: cat.id === activeCategoryId }]"
      @click="$emit('select', cat.id)"
    >
      {{ cat.name }}
    </button>
  </div>
</template>

<script setup>
defineProps({
  categories: { type: Array, required: true },
  activeCategoryId: { type: Number, required: true }
})

defineEmits(['select'])
</script>

<style scoped>
.category-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.tab {
  padding: 8px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  background: #fff;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.2s;
}
.tab:hover {
  border-color: #409eff;
  color: #409eff;
}
.tab.active {
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}
</style>
```

- [ ] **Step 2: Commit**

```bash
git add -A && git commit -m "feat: add CategoryTabs component"
```

---

### Task 16: ComponentCard Component & Tests

**Files:**
- Create: `frontend/src/components/ComponentCard.vue`
- Create: `frontend/src/__tests__/ComponentCard.spec.js`

- [ ] **Step 1: Write the failing test**

```js
import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import ComponentCard from '../../components/ComponentCard.vue'

describe('ComponentCard', () => {
  const defaultProps = {
    component: {
      id: 1,
      name: 'i5-14600KF 散片',
      brand: 'Intel',
      priceMin: 1800,
      priceMax: 2000
    },
    selected: false
  }

  it('renders component name and brand', () => {
    const wrapper = mount(ComponentCard, { props: defaultProps })

    expect(wrapper.text()).toContain('i5-14600KF 散片')
    expect(wrapper.text()).toContain('Intel')
  })

  it('renders price range', () => {
    const wrapper = mount(ComponentCard, { props: defaultProps })

    expect(wrapper.text()).toContain('¥1800 ~ ¥2000')
  })

  it('applies selected style when selected', () => {
    const wrapper = mount(ComponentCard, {
      props: { ...defaultProps, selected: true }
    })

    expect(wrapper.classes()).toContain('selected')
  })

  it('emits select event on click', async () => {
    const wrapper = mount(ComponentCard, { props: defaultProps })

    await wrapper.trigger('click')

    expect(wrapper.emitted('select')).toBeTruthy()
  })
})
```

- [ ] **Step 2: Run test to verify it fails**

Run: `cd frontend && npx vitest run`
Expected: FAIL for ComponentCard

- [ ] **Step 3: Write ComponentCard**

```vue
<template>
  <div
    :class="['component-card', { selected }]"
    @click="$emit('select', component)"
  >
    <div class="brand">{{ component.brand }}</div>
    <div class="name">{{ component.name }}</div>
    <div class="price">
      ¥{{ component.priceMin }} ~ ¥{{ component.priceMax }}
    </div>
  </div>
</template>

<script setup>
defineProps({
  component: { type: Object, required: true },
  selected: { type: Boolean, default: false }
})

defineEmits(['select'])
</script>

<style scoped>
.component-card {
  padding: 12px 16px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.component-card:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.15);
}
.component-card.selected {
  border-color: #409eff;
  background: #ecf5ff;
}
.brand {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}
.name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
}
.price {
  font-size: 14px;
  color: #e6a23c;
}
</style>
```

- [ ] **Step 4: Run test to verify it passes**

Run: `cd frontend && npx vitest run`
Expected: ALL PASS

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat: add ComponentCard component with tests"
```

---

### Task 17: ComponentGrid & BuildList & PriceSummary Components

**Files:**
- Create: `frontend/src/components/ComponentGrid.vue`
- Create: `frontend/src/components/BuildList.vue`
- Create: `frontend/src/components/PriceSummary.vue`

- [ ] **Step 1: Write ComponentGrid**

```vue
<template>
  <div class="component-grid">
    <div v-if="components.length === 0" class="empty">
      当前品类暂无配件
    </div>
    <ComponentCard
      v-for="comp in components"
      :key="comp.id"
      :component="comp"
      :selected="selectedId === comp.id"
      @select="$emit('select', comp)"
    />
  </div>
</template>

<script setup>
import ComponentCard from './ComponentCard.vue'

defineProps({
  components: { type: Array, required: true },
  selectedId: { type: Number, default: null }
})

defineEmits(['select'])
</script>

<style scoped>
.component-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 12px;
}
.empty {
  color: #999;
  font-size: 14px;
  padding: 40px;
  text-align: center;
}
</style>
```

- [ ] **Step 2: Write BuildList**

```vue
<template>
  <div class="build-list">
    <h3 class="title">我的配置单</h3>
    <div class="slots">
      <div
        v-for="cat in categories"
        :key="cat.id"
        :class="['slot', { filled: selectedComponents[cat.id] }]"
        @click="$emit('select-category', cat.id)"
      >
        <template v-if="selectedComponents[cat.id]">
          <span class="slot-name">{{ selectedComponents[cat.id].name }}</span>
          <span class="slot-price">
            ¥{{ selectedComponents[cat.id].priceMin }} ~ ¥{{ selectedComponents[cat.id].priceMax }}
          </span>
        </template>
        <template v-else>
          <span class="slot-placeholder">选择{{ cat.name }}</span>
        </template>
        <button
          v-if="selectedComponents[cat.id]"
          class="remove-btn"
          @click.stop="$emit('remove', cat.id)"
        >
          ×
        </button>
      </div>
    </div>
    <PriceSummary
      :total-min="totalPriceMin"
      :total-max="totalPriceMax"
    />
    <button
      class="compare-btn"
      :disabled="selectedCategoriesCount === 0"
      @click="$emit('compare')"
    >
      一键比价
    </button>
  </div>
</template>

<script setup>
import PriceSummary from './PriceSummary.vue'

defineProps({
  categories: { type: Array, required: true },
  selectedComponents: { type: Object, required: true },
  totalPriceMin: { type: Number, required: true },
  totalPriceMax: { type: Number, required: true },
  selectedCategoriesCount: { type: Number, required: true }
})

defineEmits(['select-category', 'remove', 'compare'])
</script>

<style scoped>
.build-list {
  padding: 20px;
}
.title {
  font-size: 18px;
  margin-bottom: 16px;
  color: #333;
}
.slots {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.slot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 14px;
  border: 2px dashed #ddd;
  border-radius: 8px;
  cursor: pointer;
  min-height: 48px;
  transition: border-color 0.2s;
}
.slot:hover { border-color: #409eff; }
.slot.filled {
  border-style: solid;
  border-color: #c0c0c0;
  cursor: default;
}
.slot-placeholder { color: #bbb; font-size: 14px; }
.slot-name { font-size: 14px; font-weight: 500; color: #333; }
.slot-price { font-size: 13px; color: #e6a23c; }
.remove-btn {
  border: none;
  background: none;
  font-size: 18px;
  color: #ccc;
  cursor: pointer;
  padding: 0 4px;
}
.remove-btn:hover { color: #e74c3c; }
.compare-btn {
  width: 100%;
  margin-top: 16px;
  padding: 12px;
  background: #409eff;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s;
}
.compare-btn:hover { background: #337ecc; }
.compare-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}
</style>
```

- [ ] **Step 3: Write PriceSummary**

```vue
<template>
  <div class="price-summary">
    <div class="total-label">参考总价</div>
    <div class="total-range">¥{{ totalMin }} ~ ¥{{ totalMax }}</div>
  </div>
</template>

<script setup>
defineProps({
  totalMin: { type: Number, required: true },
  totalMax: { type: Number, required: true }
})
</script>

<style scoped>
.price-summary {
  text-align: center;
  padding: 14px;
  margin-top: 12px;
  background: #fef0d5;
  border-radius: 8px;
}
.total-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}
.total-range {
  font-size: 22px;
  font-weight: 700;
  color: #e6a23c;
}
</style>
```

- [ ] **Step 4: Commit**

```bash
git add -A && git commit -m "feat: add ComponentGrid, BuildList, PriceSummary components"
```

---

### Task 18: BuilderPage

**Files:**
- Create: `frontend/src/pages/BuilderPage.vue`

- [ ] **Step 1: Create BuilderPage**

```vue
<template>
  <div class="builder-page">
    <aside class="sidebar">
      <BuildList
        :categories="categories"
        :selected-components="store.selectedComponents"
        :total-price-min="store.totalPriceMin"
        :total-price-max="store.totalPriceMax"
        :selected-categories-count="store.selectedCategoriesCount"
        @select-category="switchCategory"
        @remove="store.removeComponent"
        @compare="goCompare"
      />
    </aside>
    <main class="main">
      <CategoryTabs
        :categories="categories"
        :active-category-id="activeCategoryId"
        @select="switchCategory"
      />
      <input
        v-model="keyword"
        class="search-input"
        type="text"
        placeholder="搜索当前品类..."
        @input="onSearch"
      />
      <ComponentGrid
        :components="displayedComponents"
        :selected-id="selectedIdForCurrentCategory"
        @select="onSelect"
      />
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useBuildStore } from '../stores/build.js'
import { fetchCategories, fetchComponents, searchComponents } from '../api/index.js'
import BuildList from '../components/BuildList.vue'
import CategoryTabs from '../components/CategoryTabs.vue'
import ComponentGrid from '../components/ComponentGrid.vue'

const store = useBuildStore()
const router = useRouter()

const categories = ref([])
const components = ref([])
const activeCategoryId = ref(1)
const keyword = ref('')

async function loadCategories() {
  categories.value = await fetchCategories()
}

async function loadComponents(categoryId) {
  keyword.value = ''
  components.value = await fetchComponents(categoryId)
}

async function onSearch() {
  if (!keyword.value.trim()) {
    await loadComponents(activeCategoryId.value)
    return
  }
  components.value = await searchComponents(keyword.value, activeCategoryId.value)
}

const displayedComponents = computed(() => components.value)

const selectedIdForCurrentCategory = computed(() =>
  store.selectedComponents[activeCategoryId.value]?.id ?? null
)

async function switchCategory(categoryId) {
  activeCategoryId.value = categoryId
  await loadComponents(categoryId)
}

function onSelect(component) {
  store.selectComponent(activeCategoryId.value, component)
}

function goCompare() {
  router.push('/compare')
}

onMounted(async () => {
  await loadCategories()
  if (categories.value.length > 0) {
    activeCategoryId.value = categories.value[0].id
    await loadComponents(activeCategoryId.value)
  }
})
</script>

<style scoped>
.builder-page {
  display: flex;
  height: 100vh;
  overflow: hidden;
}
.sidebar {
  width: 340px;
  border-right: 1px solid #eee;
  overflow-y: auto;
  flex-shrink: 0;
}
.main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}
.search-input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  margin-bottom: 16px;
  outline: none;
}
.search-input:focus {
  border-color: #409eff;
}
</style>
```

- [ ] **Step 2: Commit**

```bash
git add -A && git commit -m "feat: add BuilderPage"
```

---

### Task 19: ComparePage

**Files:**
- Create: `frontend/src/pages/ComparePage.vue`

- [ ] **Step 1: Write ComparePage**

```vue
<template>
  <div class="compare-page">
    <div class="header">
      <button class="back-btn" @click="$router.push('/')">← 返回选配</button>
      <h2>去识货比价</h2>
    </div>

    <div class="summary">
      共 {{ components.length }} 件配件 | 参考总价 ¥{{ store.totalPriceMin }} ~ ¥{{ store.totalPriceMax }}
    </div>

    <table class="compare-table">
      <thead>
        <tr>
          <th>品牌</th>
          <th>型号</th>
          <th>参考价格</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="comp in components" :key="comp.id">
          <td>{{ comp.brand }}</td>
          <td>{{ comp.name }}</td>
          <td class="price-cell">¥{{ comp.priceMin }} ~ ¥{{ comp.priceMax }}</td>
          <td>
            <a
              :href="links[comp.id]"
              target="_blank"
              class="compare-link"
              @click="markClicked(comp.id)"
            >
              {{ clickedIds.has(comp.id) ? '已查看 ✓' : '去识货比价 →' }}
            </a>
          </td>
        </tr>
      </tbody>
    </table>

    <div v-if="components.length === 0" class="empty">
      还没有添加配件，<router-link to="/">去选配</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useBuildStore } from '../stores/build.js'
import { generatePriceLinks } from '../api/index.js'

const store = useBuildStore()
const links = ref({})
const clickedIds = ref(new Set())

const components = computed(() =>
  Object.values(store.selectedComponents)
)

async function loadLinks() {
  if (store.selectedIds.length === 0) return
  try {
    const result = await generatePriceLinks(store.selectedIds)
    result.forEach(link => {
      links.value[link.componentId] = link.url
    })
  } catch (e) {
    console.error('获取比价链接失败', e)
  }
}

function markClicked(id) {
  clickedIds.value = new Set([...clickedIds.value, id])
}

onMounted(loadLinks)
</script>

<style scoped>
.compare-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
}
.header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}
.back-btn {
  border: none;
  background: none;
  color: #409eff;
  cursor: pointer;
  font-size: 14px;
}
h2 { margin: 0; font-size: 20px; color: #333; }
.summary {
  padding: 14px 18px;
  background: #fef0d5;
  border-radius: 8px;
  margin-bottom: 24px;
  font-size: 15px;
  color: #e6a23c;
}
.compare-table {
  width: 100%;
  border-collapse: collapse;
}
.compare-table th, .compare-table td {
  padding: 12px 14px;
  text-align: left;
  border-bottom: 1px solid #eee;
}
.compare-table th {
  font-size: 13px;
  color: #999;
  font-weight: 500;
}
.price-cell { color: #e6a23c; }
.compare-link {
  color: #409eff;
  text-decoration: none;
  font-size: 14px;
}
.compare-link:hover { text-decoration: underline; }
.empty {
  text-align: center;
  color: #999;
  margin-top: 80px;
  font-size: 16px;
}
</style>
```

- [ ] **Step 2: Commit**

```bash
git add -A && git commit -m "feat: add ComparePage"
```

---

### Task 20: App.vue, main.js, and Global Styles

**Files:**
- Create: `frontend/src/main.js`
- Create: `frontend/src/App.vue`
- Create: `frontend/src/style.css`

- [ ] **Step 1: Write main.js**

```js
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router/index.js'
import './style.css'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.mount('#app')
```

- [ ] **Step 2: Write App.vue**

```vue
<template>
  <div id="app-root">
    <router-view />
  </div>
</template>
```

- [ ] **Step 3: Write global styles (style.css)**

```css
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC",
    "Hiragino Sans GB", "Microsoft YaHei", "Helvetica Neue", Helvetica, Arial,
    sans-serif;
  color: #333;
  background: #fafafa;
}

a {
  color: #409eff;
  text-decoration: none;
}
```

- [ ] **Step 4: Run all tests**

```bash
cd frontend && npx vitest run
```

Expected: ALL PASS

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "feat: add App.vue, main.js, and global styles"
```

---

### Task 21: Full Integration Verification

- [ ] **Step 1: Start MySQL and create database**

```bash
mysql -u root -proot -e "CREATE DATABASE IF NOT EXISTS pc_diy DEFAULT CHARACTER SET utf8mb4;"
```

- [ ] **Step 2: Start backend**

```bash
cd backend && mvn spring-boot:run
```
Expected: Application starts on port 8080, tables created, seed data inserted.

- [ ] **Step 3: Verify backend APIs**

```bash
# Test categories
curl http://localhost:8080/api/categories
# Expected: JSON array with 8 categories

# Test components by category
curl "http://localhost:8080/api/components?categoryId=1"
# Expected: JSON array with 4 CPUs

# Test search
curl "http://localhost:8080/api/components/search?keyword=14600&categoryId=1"
# Expected: JSON array with i5-14600KF

# Test single component
curl http://localhost:8080/api/components/1
# Expected: single component JSON

# Test price links
curl -X POST http://localhost:8080/api/price/links \
  -H "Content-Type: application/json" \
  -d '{"componentIds": [1, 5]}'
# Expected: JSON array with 2 links with shihuo URLs
```

- [ ] **Step 4: Start frontend and verify in browser**

```bash
cd frontend && npm run dev
```

Open `http://localhost:5173` and verify:
- 8 category tabs visible
- Clicking tabs loads components
- Clicking a component selects it, appears in left sidebar
- Price summary updates
- Search filters components
- "一键比价" navigates to compare page
- Compare page shows links to 识货

- [ ] **Step 5: Commit**

```bash
git add -A && git commit -m "docs: integration verification notes"
```

---

## Self-Review Checklist

- [x] Spec coverage: Category list API ✓, Component list/search/detail APIs ✓, Price link API ✓, Builder page ✓, Compare page ✓, Error handling ✓, CORS ✓
- [x] Placeholder scan: No TBD, TODO, or vague references
- [x] Type consistency: `ComponentLinkDto.componentId` matches everywhere, `priceMin`/`priceMax` use `BigDecimal` in Java and `Number` in JS consistently, store properties match between definition and usage in components
