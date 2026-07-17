# RigPilot Compatibility Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add Flyway-managed structured component specifications and six explainable compatibility rules, surface their results in the builder UI, and verify the conflict flow in CI.

**Architecture:** Keep the Spring Boot application as a modular monolith. A new `compatibility` package owns immutable result records, six stateless rule components, selection validation, and one API endpoint; the Vue application owns a separate compatibility store and presentation component. The browser continues to persist the editable build in `localStorage`; this phase does not add shared-build persistence or recommendations.

**Tech Stack:** Java 17, Spring Boot 3.3, Spring Data JPA, Bean Validation, Flyway, MySQL 8, Vue 3, Pinia, Axios, Vitest, Playwright, GitHub Actions.

## Global Constraints

- Keep the existing module as one Spring Boot deployable; do not add microservices, a message queue, authentication, or Kubernetes.
- Preserve the unified API body `{ "code": number, "message": string, "data": value }` and correct HTTP status codes.
- Treat compatibility `WARNING` and `CONFLICT` as successful HTTP 200 business results.
- Keep editable drafts in the existing `rigpilot-build` `localStorage` key.
- Use only the six approved rules: CPU/socket, memory generation, motherboard/case, GPU/case, cooler/case, and PSU headroom.
- A missing selected counterpart omits that rule result; missing required specification data produces `WARNING`.
- Use TDD for domain rules and services; run focused tests before the complete suite.
- Do not implement shared-build persistence, recommendations, filters, OpenAPI, Actuator, Docker Compose, or production deployment in this plan.

---

## File Map

### Backend files created

- `backend/src/main/resources/db/migration/V1__initial_schema.sql` — current schema baseline.
- `backend/src/main/resources/db/migration/V2__add_compatibility_columns.sql` — nullable structured-spec columns.
- `backend/src/main/resources/db/migration/V3__seed_catalog.sql` — current 72-item seed plus normalized compatibility values.
- `backend/src/main/resources/db/migration/V4__enforce_category_code.sql` — final category-code constraints.
- `backend/src/main/java/com/rigpilot/compatibility/ComponentCategory.java` — stable category IDs and codes.
- `backend/src/main/java/com/rigpilot/compatibility/CompatibilityLevel.java` — severity ordering.
- `backend/src/main/java/com/rigpilot/compatibility/CompatibilityRule.java` — rule interface.
- `backend/src/main/java/com/rigpilot/compatibility/CompatibilityRuleResult.java` — one explainable result.
- `backend/src/main/java/com/rigpilot/compatibility/CompatibilityReport.java` — aggregate API value.
- `backend/src/main/java/com/rigpilot/compatibility/rule/*.java` — six stateless rules.
- `backend/src/main/java/com/rigpilot/compatibility/CompatibilityService.java` — selection validation and rule aggregation.
- `backend/src/main/java/com/rigpilot/compatibility/InvalidBuildSelectionException.java` — bad-selection exception mapped to 400.
- `backend/src/main/java/com/rigpilot/controller/CompatibilityController.java` — `POST /api/compatibility/check`.
- `backend/src/main/java/com/rigpilot/dto/CompatibilityCheckRequest.java` — validated request DTO.
- `backend/src/test/java/com/rigpilot/compatibility/CompatibilityFixtures.java` — focused rule fixtures.
- Focused tests under `backend/src/test/java/com/rigpilot/compatibility/` and `backend/src/test/java/com/rigpilot/controller/CompatibilityControllerTest.java`.

### Backend files modified or moved

- `backend/pom.xml` — add Flyway.
- `backend/src/main/resources/application.yml` — enable Flyway and disable SQL initializer.
- Move `backend/src/main/resources/schema.sql` to migration V1.
- Move `backend/src/main/resources/data.sql` to migration V3.
- `backend/src/main/java/com/rigpilot/entity/Category.java` — add category code.
- `backend/src/main/java/com/rigpilot/entity/Component.java` — add structured compatibility fields.
- `backend/src/main/java/com/rigpilot/repository/ComponentRepository.java` — add active bulk lookup.
- `backend/src/main/java/com/rigpilot/config/GlobalExceptionHandler.java` — map invalid selections to 400.

### Frontend and CI files

- `frontend/src/stores/compatibility.js` — request lifecycle and stale-response protection.
- `frontend/src/components/CompatibilityPanel.vue` — accessible status and rule details.
- `frontend/src/__tests__/compatibilityStore.spec.js` and `CompatibilityPanel.spec.js` — frontend unit coverage.
- `frontend/src/api/index.js`, `BuildList.vue`, and `BuilderPage.vue` — integration points.
- `frontend/playwright.config.js` and `frontend/e2e/compatibility.spec.js` — one real conflict flow.
- `frontend/package.json` and `frontend/package-lock.json` — Playwright test runner and scripts.
- `.github/workflows/ci.yml` — backend, frontend, MySQL migration, and E2E checks.
- `README.md` — document compatibility status and commands.

---

### Task 1: Replace ad-hoc SQL initialization with Flyway migrations

**Files:**
- Modify: `backend/pom.xml`
- Modify: `backend/src/main/resources/application.yml`
- Move: `backend/src/main/resources/schema.sql` → `backend/src/main/resources/db/migration/V1__initial_schema.sql`
- Create: `backend/src/main/resources/db/migration/V2__add_compatibility_columns.sql`
- Move: `backend/src/main/resources/data.sql` → `backend/src/main/resources/db/migration/V3__seed_catalog.sql`
- Create: `backend/src/main/resources/db/migration/V4__enforce_category_code.sql`

**Interfaces:**
- Produces schema columns consumed by Task 2: `category.code`, `component.socket`, `memory_type`, `form_factor`, `tdp_watts`, `length_mm`, `supported_form_factors`, `max_gpu_length_mm`, `max_cooler_height_mm`, `rated_watts`, and `height_mm`.
- Preserves all existing category/component IDs and the current 72 seed rows.

- [ ] **Step 1: Verify the current clean-database startup depends on manual initialization**

Run against a disposable empty MySQL database with `DB_INIT_MODE=never`:

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/rigpilot_plan_test?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=utf-8'
$env:DB_USERNAME='root'
if (-not $env:DB_PASSWORD) { throw 'Set DB_PASSWORD in this shell before running the migration smoke test.' }
$env:DB_INIT_MODE='never'
mvn.cmd -f backend/pom.xml spring-boot:run
```

Expected: startup fails validation because `category` and `component` do not exist. The password is supplied locally and is never committed.

- [ ] **Step 2: Add Flyway and replace SQL-initializer configuration**

Add this dependency after `spring-boot-starter-validation`:

```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-mysql</artifactId>
</dependency>
```

Replace the current `spring.sql.init` block in `application.yml` with:

```yaml
  flyway:
    enabled: true
    baseline-on-migrate: true
    baseline-version: 1
    locations: classpath:db/migration
```

The baseline settings let an existing pre-Flyway database mark V1 as present, then execute V2–V4. A fresh database executes V1–V4.

- [ ] **Step 3: Move the current schema and seed without altering their existing statements**

Move the complete current `schema.sql` contents to `db/migration/V1__initial_schema.sql`. Move the complete current `data.sql` contents to `db/migration/V3__seed_catalog.sql`. Do not duplicate either old file, because Spring SQL initialization must no longer have an alternate source of truth.

- [ ] **Step 4: Add V2 structured columns**

Create `V2__add_compatibility_columns.sql`:

```sql
ALTER TABLE category ADD COLUMN code VARCHAR(32) NULL AFTER id;

ALTER TABLE component
    ADD COLUMN socket VARCHAR(32) NULL,
    ADD COLUMN memory_type VARCHAR(16) NULL,
    ADD COLUMN form_factor VARCHAR(16) NULL,
    ADD COLUMN tdp_watts INT NULL,
    ADD COLUMN length_mm INT NULL,
    ADD COLUMN supported_form_factors VARCHAR(128) NULL,
    ADD COLUMN max_gpu_length_mm INT NULL,
    ADD COLUMN max_cooler_height_mm INT NULL,
    ADD COLUMN rated_watts INT NULL,
    ADD COLUMN height_mm INT NULL;
```

- [ ] **Step 5: Append deterministic normalization SQL to V3**

Append the following after the existing 72 inserts in `V3__seed_catalog.sql`:

```sql
UPDATE category SET code = CASE id
    WHEN 1 THEN 'CPU' WHEN 2 THEN 'MOTHERBOARD' WHEN 3 THEN 'GPU'
    WHEN 4 THEN 'MEMORY' WHEN 5 THEN 'STORAGE' WHEN 6 THEN 'CASE'
    WHEN 7 THEN 'PSU' WHEN 8 THEN 'COOLER' END;

UPDATE component SET
    socket = JSON_UNQUOTE(JSON_EXTRACT(specs, '$.socket')),
    tdp_watts = CASE
        WHEN name = 'i5-12400F 散片' THEN 65
        WHEN name IN ('i5-12600KF 散片','i5-13600KF 散片','i5-14600KF 散片','i7-14700KF 散片','i9-14900KF 散片') THEN 125
        WHEN name IN ('R5 5600 散片','R5 7500F 散片') THEN 65
        WHEN name IN ('R7 7800X3D 散片','R9 7950X3D 散片') THEN 120
    END
WHERE category_id = 1;

UPDATE component SET
    socket = JSON_UNQUOTE(JSON_EXTRACT(specs, '$.socket')),
    form_factor = JSON_UNQUOTE(JSON_EXTRACT(specs, '$.form_factor')),
    memory_type = CASE
        WHEN name LIKE '%DDR4%' OR name LIKE '% D4' THEN 'DDR4'
        ELSE 'DDR5'
    END
WHERE category_id = 2;

UPDATE component SET memory_type = JSON_UNQUOTE(JSON_EXTRACT(specs, '$.type'))
WHERE category_id = 4;

UPDATE component SET
    length_mm = CASE
        WHEN name LIKE '%RTX 4080%' THEN 343
        WHEN name LIKE '%RTX 4070 Ti%' THEN 337
        WHEN name LIKE '%RTX 4070 SUPER%' THEN 325
        WHEN name LIKE '%RTX 4060 Ti%' THEN 300
        WHEN name LIKE '%RTX 4060%' THEN 290
        WHEN name LIKE '%RX 7900 XT%' THEN 320
        WHEN name LIKE '%RX 7800 XT%' THEN 320
        WHEN name LIKE '%RX 6750 GRE%' THEN 305
    END,
    tdp_watts = CASE
        WHEN name LIKE '%RTX 4080%' THEN 320
        WHEN name LIKE '%RTX 4070 Ti%' THEN 285
        WHEN name LIKE '%RTX 4070 SUPER%' THEN 220
        WHEN name LIKE '%RTX 4060 Ti%' THEN 160
        WHEN name LIKE '%RTX 4060%' THEN 115
        WHEN name LIKE '%RX 7900 XT%' THEN 315
        WHEN name LIKE '%RX 7800 XT%' THEN 263
        WHEN name LIKE '%RX 6750 GRE%' THEN 250
    END
WHERE category_id = 3;

UPDATE component SET
    form_factor = JSON_UNQUOTE(JSON_EXTRACT(specs, '$.form_factor')),
    supported_form_factors = CASE
        WHEN JSON_UNQUOTE(JSON_EXTRACT(specs, '$.form_factor')) = 'ATX' THEN 'ATX,M-ATX'
        ELSE 'M-ATX'
    END,
    max_gpu_length_mm = CASE name
        WHEN '联力 LANCOOL 216' THEN 392 WHEN '联力 LANCOOL III' THEN 420
        WHEN '乔思伯 D31 MESH' THEN 400 WHEN '乔思伯 D41 MESH' THEN 400
        WHEN '先马 黑洞' THEN 415 WHEN '先马 颜之神' THEN 330
        WHEN '追风者 G500A' THEN 435 WHEN '海盗船 4000D AIRFLOW' THEN 360 END,
    max_cooler_height_mm = CASE name
        WHEN '联力 LANCOOL 216' THEN 180 WHEN '联力 LANCOOL III' THEN 187
        WHEN '乔思伯 D31 MESH' THEN 168 WHEN '乔思伯 D41 MESH' THEN 168
        WHEN '先马 黑洞' THEN 175 WHEN '先马 颜之神' THEN 165
        WHEN '追风者 G500A' THEN 185 WHEN '海盗船 4000D AIRFLOW' THEN 170 END
WHERE category_id = 6;

UPDATE component SET rated_watts = CAST(JSON_UNQUOTE(JSON_EXTRACT(specs, '$.wattage')) AS UNSIGNED)
WHERE category_id = 7;

UPDATE component SET height_mm = CAST(JSON_UNQUOTE(JSON_EXTRACT(specs, '$.height')) AS UNSIGNED)
WHERE category_id = 8 AND JSON_EXTRACT(specs, '$.height') IS NOT NULL;
```

- [ ] **Step 6: Add the final category-code constraint**

Create `V4__enforce_category_code.sql`:

```sql
ALTER TABLE category MODIFY COLUMN code VARCHAR(32) NOT NULL;
ALTER TABLE category ADD CONSTRAINT uk_category_code UNIQUE (code);
```

- [ ] **Step 7: Verify fresh and existing-schema migration paths**

Run V1–V4 against the disposable empty database, then start the app against a copy of the old schema without `flyway_schema_history`. Expected for both: application starts, Flyway reports schema version 4, `/api/categories` returns eight categories, and the compatibility columns contain normalized data.

- [ ] **Step 8: Run regression tests and commit**

```powershell
mvn.cmd -f backend/pom.xml test
git add backend/pom.xml backend/src/main/resources
git commit -m "build: manage catalog schema with Flyway"
```

Expected: all existing backend tests pass.

---

### Task 2: Map category codes and structured specifications in JPA

**Files:**
- Create: `backend/src/main/java/com/rigpilot/compatibility/ComponentCategory.java`
- Modify: `backend/src/main/java/com/rigpilot/entity/Category.java`
- Modify: `backend/src/main/java/com/rigpilot/entity/Component.java`
- Test: `backend/src/test/java/com/rigpilot/compatibility/ComponentCategoryTest.java`

**Interfaces:**
- Produces `ComponentCategory.fromId(Integer)` and entity getters used by all six rules.
- Does not expose new fields through a new catalog DTO in this phase; compatibility calculations remain server-side.

- [ ] **Step 1: Write the failing category mapping test**

```java
package com.rigpilot.compatibility;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class ComponentCategoryTest {
    @Test
    void mapsStableDatabaseIds() {
        assertThat(ComponentCategory.fromId(1)).isEqualTo(ComponentCategory.CPU);
        assertThat(ComponentCategory.fromId(8)).isEqualTo(ComponentCategory.COOLER);
    }

    @Test
    void rejectsUnknownCategoryId() {
        assertThatThrownBy(() -> ComponentCategory.fromId(99))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("未知品类 ID: 99");
    }
}
```

- [ ] **Step 2: Run the focused test and verify compilation fails**

```powershell
mvn.cmd -f backend/pom.xml '-Dtest=ComponentCategoryTest' test
```

Expected: FAIL because `ComponentCategory` does not exist.

- [ ] **Step 3: Implement the stable category enum**

```java
package com.rigpilot.compatibility;

import java.util.Arrays;

public enum ComponentCategory {
    CPU(1), MOTHERBOARD(2), GPU(3), MEMORY(4), STORAGE(5), CASE(6), PSU(7), COOLER(8);

    private final int id;

    ComponentCategory(int id) { this.id = id; }
    public int id() { return id; }

    public static ComponentCategory fromId(Integer id) {
        return Arrays.stream(values())
                .filter(category -> category.id == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知品类 ID: " + id));
    }
}
```

- [ ] **Step 4: Add exact JPA fields**

Add `code` to `Category`:

```java
@Column(nullable = false, unique = true, length = 32)
private String code;

public String getCode() { return code; }
public void setCode(String code) { this.code = code; }
```

Add these nullable fields and ordinary getters/setters to `Component`:

```java
@Column(length = 32) private String socket;
@Column(name = "memory_type", length = 16) private String memoryType;
@Column(name = "form_factor", length = 16) private String formFactor;
@Column(name = "tdp_watts") private Integer tdpWatts;
@Column(name = "length_mm") private Integer lengthMm;
@Column(name = "supported_form_factors", length = 128) private String supportedFormFactors;
@Column(name = "max_gpu_length_mm") private Integer maxGpuLengthMm;
@Column(name = "max_cooler_height_mm") private Integer maxCoolerHeightMm;
@Column(name = "rated_watts") private Integer ratedWatts;
@Column(name = "height_mm") private Integer heightMm;
```

Use getter/setter names matching the field names exactly, including `getTdpWatts`, `getLengthMm`, `getSupportedFormFactors`, `getMaxGpuLengthMm`, `getMaxCoolerHeightMm`, `getRatedWatts`, and `getHeightMm`.

- [ ] **Step 5: Run tests and commit**

```powershell
mvn.cmd -f backend/pom.xml '-Dtest=ComponentCategoryTest' test
mvn.cmd -f backend/pom.xml test
git add backend/src/main/java/com/rigpilot/compatibility/ComponentCategory.java backend/src/main/java/com/rigpilot/entity backend/src/test/java/com/rigpilot/compatibility/ComponentCategoryTest.java
git commit -m "feat: map structured compatibility specifications"
```

Expected: focused and complete backend suites pass.

---

### Task 3: Define immutable compatibility contracts and test fixtures

**Files:**
- Create: `backend/src/main/java/com/rigpilot/compatibility/CompatibilityLevel.java`
- Create: `backend/src/main/java/com/rigpilot/compatibility/CompatibilityRule.java`
- Create: `backend/src/main/java/com/rigpilot/compatibility/CompatibilityRuleResult.java`
- Create: `backend/src/main/java/com/rigpilot/compatibility/CompatibilityReport.java`
- Create: `backend/src/test/java/com/rigpilot/compatibility/CompatibilityContractsTest.java`
- Create: `backend/src/test/java/com/rigpilot/compatibility/CompatibilityFixtures.java`

**Interfaces:**
- `CompatibilityRule.check(Map<ComponentCategory, Component>)` returns an empty optional when a selected counterpart is absent.
- `CompatibilityRuleResult` is the non-entity value serialized by the new API.
- `CompatibilityLevel.max` determines the report severity.

- [ ] **Step 1: Write failing contract tests**

```java
package com.rigpilot.compatibility;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class CompatibilityContractsTest {
    @Test
    void choosesTheMoreSevereLevel() {
        assertThat(CompatibilityLevel.max(CompatibilityLevel.COMPATIBLE, CompatibilityLevel.WARNING))
                .isEqualTo(CompatibilityLevel.WARNING);
        assertThat(CompatibilityLevel.max(CompatibilityLevel.WARNING, CompatibilityLevel.CONFLICT))
                .isEqualTo(CompatibilityLevel.CONFLICT);
    }

    @Test
    void recordsDefensivelyCopyLists() {
        var result = new CompatibilityRuleResult("CPU_SOCKET", CompatibilityLevel.CONFLICT,
                List.of(ComponentCategory.CPU, ComponentCategory.MOTHERBOARD), "插槽不兼容");
        var report = new CompatibilityReport(CompatibilityLevel.CONFLICT, List.of(result));
        assertThat(report.results()).containsExactly(result);
    }
}
```

- [ ] **Step 2: Run and verify failure**

```powershell
mvn.cmd -f backend/pom.xml '-Dtest=CompatibilityContractsTest' test
```

Expected: FAIL because the compatibility contracts do not exist.

- [ ] **Step 3: Implement the contracts**

```java
package com.rigpilot.compatibility;

public enum CompatibilityLevel {
    COMPATIBLE(0), WARNING(1), CONFLICT(2);
    private final int severity;
    CompatibilityLevel(int severity) { this.severity = severity; }
    public static CompatibilityLevel max(CompatibilityLevel left, CompatibilityLevel right) {
        return left.severity >= right.severity ? left : right;
    }
}
```

```java
package com.rigpilot.compatibility;

import com.rigpilot.entity.Component;
import java.util.Map;
import java.util.Optional;

public interface CompatibilityRule {
    Optional<CompatibilityRuleResult> check(Map<ComponentCategory, Component> selected);
}
```

```java
package com.rigpilot.compatibility;

import java.util.List;

public record CompatibilityRuleResult(
        String ruleId,
        CompatibilityLevel level,
        List<ComponentCategory> categories,
        String message) {
    public CompatibilityRuleResult {
        categories = List.copyOf(categories);
    }
}
```

```java
package com.rigpilot.compatibility;

import java.util.List;

public record CompatibilityReport(CompatibilityLevel overallLevel, List<CompatibilityRuleResult> results) {
    public CompatibilityReport {
        results = List.copyOf(results);
    }
}
```

- [ ] **Step 4: Add a focused fixture factory**

```java
package com.rigpilot.compatibility;

import com.rigpilot.entity.Component;

public final class CompatibilityFixtures {
    private CompatibilityFixtures() {}

    public static Component component(ComponentCategory category, String name) {
        Component component = new Component();
        component.setId((long) category.id());
        component.setCategoryId(category.id());
        component.setName(name);
        component.setStatus(1);
        return component;
    }
}
```

- [ ] **Step 5: Run tests and commit**

```powershell
mvn.cmd -f backend/pom.xml '-Dtest=CompatibilityContractsTest' test
git add backend/src/main/java/com/rigpilot/compatibility backend/src/test/java/com/rigpilot/compatibility
git commit -m "feat: define compatibility rule contracts"
```

Expected: contract tests pass.

---

### Task 4: Implement socket, memory, and motherboard-size rules

**Files:**
- Create: `backend/src/main/java/com/rigpilot/compatibility/rule/CpuMotherboardSocketRule.java`
- Create: `backend/src/main/java/com/rigpilot/compatibility/rule/MotherboardMemoryRule.java`
- Create: `backend/src/main/java/com/rigpilot/compatibility/rule/MotherboardCaseRule.java`
- Test: `backend/src/test/java/com/rigpilot/compatibility/PlatformCompatibilityRulesTest.java`

**Interfaces:**
- Each class implements `CompatibilityRule`, is a Spring `@Component`, and has deterministic `@Order(10)`, `@Order(20)`, or `@Order(30)`.
- Exact rule IDs: `CPU_MOTHERBOARD_SOCKET`, `MOTHERBOARD_MEMORY_TYPE`, `MOTHERBOARD_CASE_FORM_FACTOR`.

- [ ] **Step 1: Write tests covering compatible, conflict, missing spec, and absent counterpart**

Use `CompatibilityFixtures.component` to create CPU, motherboard, memory, and case values. Assert these exact outcomes:

```java
assertThat(new CpuMotherboardSocketRule().check(selected).orElseThrow().level())
        .isEqualTo(CompatibilityLevel.CONFLICT);
assertThat(new MotherboardMemoryRule().check(selected).orElseThrow().message())
        .isEqualTo("主板内存类型 DDR5 与所选内存类型 DDR4 不兼容");
assertThat(new MotherboardCaseRule().check(selected).orElseThrow().level())
        .isEqualTo(CompatibilityLevel.WARNING);
assertThat(new CpuMotherboardSocketRule().check(Map.of(ComponentCategory.CPU, cpu)))
        .isEmpty();
```

The test data for the conflict case is CPU `LGA1700` plus motherboard `AM5`; the form-factor warning has a selected motherboard with `formFactor == null`.

- [ ] **Step 2: Run and verify failure**

```powershell
mvn.cmd -f backend/pom.xml '-Dtest=PlatformCompatibilityRulesTest' test
```

Expected: FAIL because the three rule classes do not exist.

- [ ] **Step 3: Implement CPU/socket rule**

```java
package com.rigpilot.compatibility.rule;

import com.rigpilot.compatibility.*;
import com.rigpilot.entity.Component;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
@Order(10)
public class CpuMotherboardSocketRule implements CompatibilityRule {
    private static final List<ComponentCategory> CATEGORIES =
            List.of(ComponentCategory.CPU, ComponentCategory.MOTHERBOARD);

    @Override
    public Optional<CompatibilityRuleResult> check(Map<ComponentCategory, Component> selected) {
        Component cpu = selected.get(ComponentCategory.CPU);
        Component motherboard = selected.get(ComponentCategory.MOTHERBOARD);
        if (cpu == null || motherboard == null) return Optional.empty();
        if (blank(cpu.getSocket()) || blank(motherboard.getSocket())) {
            return result(CompatibilityLevel.WARNING, "无法确认 CPU 与主板插槽：规格数据不完整");
        }
        if (!cpu.getSocket().equalsIgnoreCase(motherboard.getSocket())) {
            return result(CompatibilityLevel.CONFLICT,
                    "CPU 插槽 " + cpu.getSocket() + " 与主板插槽 " + motherboard.getSocket() + " 不兼容");
        }
        return result(CompatibilityLevel.COMPATIBLE, "CPU 与主板插槽兼容：" + cpu.getSocket());
    }

    private Optional<CompatibilityRuleResult> result(CompatibilityLevel level, String message) {
        return Optional.of(new CompatibilityRuleResult("CPU_MOTHERBOARD_SOCKET", level, CATEGORIES, message));
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
}
```

- [ ] **Step 4: Implement motherboard/memory rule**

```java
package com.rigpilot.compatibility.rule;

import com.rigpilot.compatibility.*;
import com.rigpilot.entity.Component;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
@Order(20)
public class MotherboardMemoryRule implements CompatibilityRule {
    private static final List<ComponentCategory> CATEGORIES =
            List.of(ComponentCategory.MOTHERBOARD, ComponentCategory.MEMORY);

    @Override
    public Optional<CompatibilityRuleResult> check(Map<ComponentCategory, Component> selected) {
        Component motherboard = selected.get(ComponentCategory.MOTHERBOARD);
        Component memory = selected.get(ComponentCategory.MEMORY);
        if (motherboard == null || memory == null) return Optional.empty();
        if (blank(motherboard.getMemoryType()) || blank(memory.getMemoryType())) {
            return result(CompatibilityLevel.WARNING, "无法确认主板与内存类型：规格数据不完整");
        }
        if (!motherboard.getMemoryType().equalsIgnoreCase(memory.getMemoryType())) {
            return result(CompatibilityLevel.CONFLICT, "主板内存类型 " + motherboard.getMemoryType()
                    + " 与所选内存类型 " + memory.getMemoryType() + " 不兼容");
        }
        return result(CompatibilityLevel.COMPATIBLE, "主板与内存类型兼容：" + memory.getMemoryType());
    }

    private Optional<CompatibilityRuleResult> result(CompatibilityLevel level, String message) {
        return Optional.of(new CompatibilityRuleResult("MOTHERBOARD_MEMORY_TYPE", level, CATEGORIES, message));
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
}
```

- [ ] **Step 5: Implement motherboard/case rule**

```java
package com.rigpilot.compatibility.rule;

import com.rigpilot.compatibility.*;
import com.rigpilot.entity.Component;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
@Order(30)
public class MotherboardCaseRule implements CompatibilityRule {
    private static final List<ComponentCategory> CATEGORIES =
            List.of(ComponentCategory.MOTHERBOARD, ComponentCategory.CASE);

    @Override
    public Optional<CompatibilityRuleResult> check(Map<ComponentCategory, Component> selected) {
        Component motherboard = selected.get(ComponentCategory.MOTHERBOARD);
        Component computerCase = selected.get(ComponentCategory.CASE);
        if (motherboard == null || computerCase == null) return Optional.empty();
        if (blank(motherboard.getFormFactor()) || blank(computerCase.getSupportedFormFactors())) {
            return result(CompatibilityLevel.WARNING, "无法确认主板与机箱规格：规格数据不完整");
        }
        boolean supported = Arrays.stream(computerCase.getSupportedFormFactors().split(","))
                .map(String::trim)
                .anyMatch(value -> value.equalsIgnoreCase(motherboard.getFormFactor()));
        if (!supported) {
            return result(CompatibilityLevel.CONFLICT, "机箱不支持主板规格 " + motherboard.getFormFactor());
        }
        return result(CompatibilityLevel.COMPATIBLE, "机箱支持主板规格：" + motherboard.getFormFactor());
    }

    private Optional<CompatibilityRuleResult> result(CompatibilityLevel level, String message) {
        return Optional.of(new CompatibilityRuleResult("MOTHERBOARD_CASE_FORM_FACTOR", level, CATEGORIES, message));
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }
}
```

- [ ] **Step 6: Run tests and commit**

```powershell
mvn.cmd -f backend/pom.xml '-Dtest=PlatformCompatibilityRulesTest' test
mvn.cmd -f backend/pom.xml test
git add backend/src/main/java/com/rigpilot/compatibility/rule backend/src/test/java/com/rigpilot/compatibility/PlatformCompatibilityRulesTest.java
git commit -m "feat: check platform compatibility rules"
```

Expected: focused and complete suites pass.

---

### Task 5: Implement GPU clearance, cooler clearance, and PSU headroom rules

**Files:**
- Create: `backend/src/main/java/com/rigpilot/compatibility/rule/GpuCaseClearanceRule.java`
- Create: `backend/src/main/java/com/rigpilot/compatibility/rule/CoolerCaseClearanceRule.java`
- Create: `backend/src/main/java/com/rigpilot/compatibility/rule/PowerSupplyHeadroomRule.java`
- Test: `backend/src/test/java/com/rigpilot/compatibility/PhysicalCompatibilityRulesTest.java`

**Interfaces:**
- Exact rule IDs: `GPU_CASE_CLEARANCE`, `COOLER_CASE_CLEARANCE`, `PSU_HEADROOM`.
- Orders are 40, 50, and 60.
- PSU formula is fixed: `estimated = CPU TDP + GPU TDP + 100`; minimum is `ceil(estimated * 1.25)`; recommended is `ceil(estimated * 1.40)`.

- [ ] **Step 1: Write focused failing tests**

Cover these exact cases:

```text
GPU 343 mm + case limit 330 mm -> CONFLICT
GPU 300 mm + case limit 360 mm -> COMPATIBLE
cooler 170 mm + case limit 165 mm -> CONFLICT
water cooler with null height + selected case -> WARNING
CPU 125 W + GPU 320 W + PSU 650 W -> WARNING (minimum 682 W is actually required, therefore use PSU 700 W for WARNING)
CPU 125 W + GPU 320 W + PSU 650 W -> CONFLICT
CPU 65 W + GPU 115 W + PSU 650 W -> COMPATIBLE
selected PSU with missing GPU TDP -> WARNING
```

Assert the 650 W conflict message is exactly `电源 650 W 低于估算最低需求 682 W`.

- [ ] **Step 2: Run and verify failure**

```powershell
mvn.cmd -f backend/pom.xml '-Dtest=PhysicalCompatibilityRulesTest' test
```

Expected: FAIL because the physical rule classes do not exist.

- [ ] **Step 3: Implement GPU and cooler rules**

```java
package com.rigpilot.compatibility.rule;

import com.rigpilot.compatibility.*;
import com.rigpilot.entity.Component;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
@Order(40)
public class GpuCaseClearanceRule implements CompatibilityRule {
    private static final List<ComponentCategory> CATEGORIES = List.of(ComponentCategory.GPU, ComponentCategory.CASE);

    @Override
    public Optional<CompatibilityRuleResult> check(Map<ComponentCategory, Component> selected) {
        Component gpu = selected.get(ComponentCategory.GPU);
        Component computerCase = selected.get(ComponentCategory.CASE);
        if (gpu == null || computerCase == null) return Optional.empty();
        if (gpu.getLengthMm() == null || computerCase.getMaxGpuLengthMm() == null) {
            return result(CompatibilityLevel.WARNING, "无法确认显卡长度与机箱限长：规格数据不完整");
        }
        if (gpu.getLengthMm() > computerCase.getMaxGpuLengthMm()) {
            return result(CompatibilityLevel.CONFLICT, "显卡长度 " + gpu.getLengthMm()
                    + " mm 超过机箱限长 " + computerCase.getMaxGpuLengthMm() + " mm");
        }
        return result(CompatibilityLevel.COMPATIBLE, "显卡长度 " + gpu.getLengthMm()
                + " mm 未超过机箱限长 " + computerCase.getMaxGpuLengthMm() + " mm");
    }

    private Optional<CompatibilityRuleResult> result(CompatibilityLevel level, String message) {
        return Optional.of(new CompatibilityRuleResult("GPU_CASE_CLEARANCE", level, CATEGORIES, message));
    }
}
```

```java
package com.rigpilot.compatibility.rule;

import com.rigpilot.compatibility.*;
import com.rigpilot.entity.Component;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
@Order(50)
public class CoolerCaseClearanceRule implements CompatibilityRule {
    private static final List<ComponentCategory> CATEGORIES = List.of(ComponentCategory.COOLER, ComponentCategory.CASE);

    @Override
    public Optional<CompatibilityRuleResult> check(Map<ComponentCategory, Component> selected) {
        Component cooler = selected.get(ComponentCategory.COOLER);
        Component computerCase = selected.get(ComponentCategory.CASE);
        if (cooler == null || computerCase == null) return Optional.empty();
        if (cooler.getHeightMm() == null || computerCase.getMaxCoolerHeightMm() == null) {
            return result(CompatibilityLevel.WARNING, "无法确认散热器高度与机箱限高：规格数据不完整");
        }
        if (cooler.getHeightMm() > computerCase.getMaxCoolerHeightMm()) {
            return result(CompatibilityLevel.CONFLICT, "散热器高度 " + cooler.getHeightMm()
                    + " mm 超过机箱限高 " + computerCase.getMaxCoolerHeightMm() + " mm");
        }
        return result(CompatibilityLevel.COMPATIBLE, "散热器高度 " + cooler.getHeightMm()
                + " mm 未超过机箱限高 " + computerCase.getMaxCoolerHeightMm() + " mm");
    }

    private Optional<CompatibilityRuleResult> result(CompatibilityLevel level, String message) {
        return Optional.of(new CompatibilityRuleResult("COOLER_CASE_CLEARANCE", level, CATEGORIES, message));
    }
}
```

- [ ] **Step 4: Implement deterministic PSU headroom**

```java
package com.rigpilot.compatibility.rule;

import com.rigpilot.compatibility.*;
import com.rigpilot.entity.Component;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
@Order(60)
public class PowerSupplyHeadroomRule implements CompatibilityRule {
    private static final List<ComponentCategory> CATEGORIES =
            List.of(ComponentCategory.CPU, ComponentCategory.GPU, ComponentCategory.PSU);

    @Override
    public Optional<CompatibilityRuleResult> check(Map<ComponentCategory, Component> selected) {
        Component cpu = selected.get(ComponentCategory.CPU);
        Component gpu = selected.get(ComponentCategory.GPU);
        Component psu = selected.get(ComponentCategory.PSU);
        if (psu == null || (cpu == null && gpu == null)) return Optional.empty();
        if (psu.getRatedWatts() == null || (cpu != null && cpu.getTdpWatts() == null)
                || (gpu != null && gpu.getTdpWatts() == null)) {
            return result(CompatibilityLevel.WARNING, "无法估算电源功率余量：规格数据不完整");
        }
        int estimated = (cpu == null ? 0 : cpu.getTdpWatts())
                + (gpu == null ? 0 : gpu.getTdpWatts()) + 100;
        int minimum = (int) Math.ceil(estimated * 1.25);
        int recommended = (int) Math.ceil(estimated * 1.40);
        if (psu.getRatedWatts() < minimum) {
            return result(CompatibilityLevel.CONFLICT, "电源 " + psu.getRatedWatts()
                    + " W 低于估算最低需求 " + minimum + " W");
        }
        if (psu.getRatedWatts() < recommended) {
            return result(CompatibilityLevel.WARNING, "电源满足最低需求，但建议达到 " + recommended + " W");
        }
        return result(CompatibilityLevel.COMPATIBLE, "电源功率余量充足：建议 " + recommended
                + " W，当前 " + psu.getRatedWatts() + " W");
    }

    private Optional<CompatibilityRuleResult> result(CompatibilityLevel level, String message) {
        return Optional.of(new CompatibilityRuleResult("PSU_HEADROOM", level, CATEGORIES, message));
    }
}
```

- [ ] **Step 5: Run tests and commit**

```powershell
mvn.cmd -f backend/pom.xml '-Dtest=PhysicalCompatibilityRulesTest' test
mvn.cmd -f backend/pom.xml test
git add backend/src/main/java/com/rigpilot/compatibility/rule backend/src/test/java/com/rigpilot/compatibility/PhysicalCompatibilityRulesTest.java
git commit -m "feat: check physical and power compatibility"
```

Expected: all rule and backend tests pass.

---

### Task 6: Aggregate rules behind a validated compatibility API

**Files:**
- Create: `backend/src/main/java/com/rigpilot/compatibility/CompatibilityService.java`
- Create: `backend/src/main/java/com/rigpilot/compatibility/InvalidBuildSelectionException.java`
- Create: `backend/src/main/java/com/rigpilot/controller/CompatibilityController.java`
- Create: `backend/src/main/java/com/rigpilot/dto/CompatibilityCheckRequest.java`
- Modify: `backend/src/main/java/com/rigpilot/repository/ComponentRepository.java`
- Modify: `backend/src/main/java/com/rigpilot/config/GlobalExceptionHandler.java`
- Test: `backend/src/test/java/com/rigpilot/compatibility/CompatibilityServiceTest.java`
- Test: `backend/src/test/java/com/rigpilot/controller/CompatibilityControllerTest.java`

**Interfaces:**
- Request: `CompatibilityCheckRequest(List<Long> componentIds)` with 1–8 positive IDs.
- Service: `CompatibilityReport check(List<Long> componentIds)`.
- Repository: `List<Component> findByIdInAndStatus(List<Long> ids, Integer status)`.
- Endpoint: `POST /api/compatibility/check` returns `ApiResponse<CompatibilityReport>`.

- [ ] **Step 1: Write service tests first**

Test all of the following: rules run in injected order; overall level is the maximum result level; an inactive/missing ID throws `InvalidBuildSelectionException("方案包含不存在或已下架的配件")`; two components from one category throw `InvalidBuildSelectionException("每个品类只能选择一个配件")`.

- [ ] **Step 2: Run focused service tests and verify failure**

```powershell
mvn.cmd -f backend/pom.xml '-Dtest=CompatibilityServiceTest' test
```

Expected: FAIL because the service and exception do not exist.

- [ ] **Step 3: Implement bulk validation and aggregation**

Add this repository method:

```java
List<Component> findByIdInAndStatus(List<Long> ids, Integer status);
```

Create the exception:

```java
package com.rigpilot.compatibility;

public class InvalidBuildSelectionException extends RuntimeException {
    public InvalidBuildSelectionException(String message) { super(message); }
}
```

Create the service:

```java
package com.rigpilot.compatibility;

import com.rigpilot.entity.Component;
import com.rigpilot.repository.ComponentRepository;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CompatibilityService {
    private final ComponentRepository componentRepository;
    private final List<CompatibilityRule> rules;

    public CompatibilityService(ComponentRepository componentRepository, List<CompatibilityRule> rules) {
        this.componentRepository = componentRepository;
        this.rules = List.copyOf(rules);
    }

    public CompatibilityReport check(List<Long> componentIds) {
        if (new HashSet<>(componentIds).size() != componentIds.size()) {
            throw new InvalidBuildSelectionException("方案包含不存在或已下架的配件");
        }
        List<Component> components = componentRepository.findByIdInAndStatus(componentIds, 1);
        if (components.size() != componentIds.size()) {
            throw new InvalidBuildSelectionException("方案包含不存在或已下架的配件");
        }
        Map<ComponentCategory, Component> selected = new EnumMap<>(ComponentCategory.class);
        for (Component component : components) {
            ComponentCategory category = ComponentCategory.fromId(component.getCategoryId());
            if (selected.put(category, component) != null) {
                throw new InvalidBuildSelectionException("每个品类只能选择一个配件");
            }
        }
        List<CompatibilityRuleResult> results = rules.stream()
                .map(rule -> rule.check(selected))
                .flatMap(Optional::stream)
                .toList();
        CompatibilityLevel overall = results.stream()
                .map(CompatibilityRuleResult::level)
                .reduce(CompatibilityLevel.COMPATIBLE, CompatibilityLevel::max);
        return new CompatibilityReport(overall, results);
    }
}
```

- [ ] **Step 4: Add request DTO, endpoint, and 400 mapping**

```java
package com.rigpilot.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CompatibilityCheckRequest(
        @NotEmpty(message = "至少选择一个配件")
        @Size(max = 8, message = "一次最多检查 8 个配件")
        List<@Positive(message = "配件 ID 必须为正数") Long> componentIds) {}
```

Controller method:

```java
@RestController
@RequestMapping("/api/compatibility")
public class CompatibilityController {
    private final CompatibilityService compatibilityService;

    public CompatibilityController(CompatibilityService compatibilityService) {
        this.compatibilityService = compatibilityService;
    }

@PostMapping("/check")
public ApiResponse<CompatibilityReport> check(@Valid @RequestBody CompatibilityCheckRequest request) {
    return ApiResponse.success(compatibilityService.check(request.componentIds()));
}
}
```

Add an exception handler that returns `badRequest(e.getMessage())` for `InvalidBuildSelectionException`.

- [ ] **Step 5: Write and run Controller tests**

Cover a 200 `CONFLICT` report, empty IDs returning the existing unified 400 body, more than eight IDs returning 400, and invalid selection exception returning 400. Assert JSON paths `$.code`, `$.message`, `$.data.overallLevel`, and `$.data.results[0].ruleId`.

```powershell
mvn.cmd -f backend/pom.xml '-Dtest=CompatibilityControllerTest' test
```

Expected: PASS after implementation.

- [ ] **Step 6: Run backend suite and commit**

```powershell
mvn.cmd -f backend/pom.xml test
git add backend/src/main/java/com/rigpilot backend/src/test/java/com/rigpilot
git commit -m "feat: expose compatibility check API"
```

Expected: complete backend suite passes.

---

### Task 7: Show live compatibility results in the Vue builder

**Files:**
- Create: `frontend/src/stores/compatibility.js`
- Create: `frontend/src/components/CompatibilityPanel.vue`
- Create: `frontend/src/__tests__/compatibilityStore.spec.js`
- Create: `frontend/src/__tests__/CompatibilityPanel.spec.js`
- Modify: `frontend/src/api/index.js`
- Modify: `frontend/src/components/BuildList.vue`
- Modify: `frontend/src/pages/BuilderPage.vue`

**Interfaces:**
- API: `checkCompatibility(componentIds)` posts `{ componentIds }`.
- Store state: `report`, `loading`, `error`; action `check(componentIds)`; method `reset()`.
- Panel props: `report`, `loading`, and `error`.

- [ ] **Step 1: Write failing store tests with a mocked API**

Test empty IDs reset without an API call, a successful report is stored, an API failure sets `兼容性检查失败，请稍后重试。`, and a late older response cannot overwrite the newest report. Use `vi.mock('../api/index.js')` and deferred promises for the stale-response case.

- [ ] **Step 2: Run the focused store test and verify failure**

```powershell
Set-Location frontend
npm.cmd test -- --run src/__tests__/compatibilityStore.spec.js
```

Expected: FAIL because the store and API function do not exist.

- [ ] **Step 3: Add API and Pinia store**

Add to `api/index.js`:

```js
export function checkCompatibility(componentIds) {
  return api.post('/compatibility/check', { componentIds })
}
```

Create `stores/compatibility.js`:

```js
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { checkCompatibility } from '../api/index.js'

export const useCompatibilityStore = defineStore('compatibility', () => {
  const report = ref(null)
  const loading = ref(false)
  const error = ref('')
  let requestSequence = 0

  function reset() {
    requestSequence += 1
    report.value = null
    loading.value = false
    error.value = ''
  }

  async function check(componentIds) {
    if (componentIds.length === 0) {
      reset()
      return
    }
    const sequence = ++requestSequence
    loading.value = true
    error.value = ''
    try {
      const result = await checkCompatibility(componentIds)
      if (sequence === requestSequence) report.value = result
    } catch {
      if (sequence === requestSequence) error.value = '兼容性检查失败，请稍后重试。'
    } finally {
      if (sequence === requestSequence) loading.value = false
    }
  }

  return { report, loading, error, check, reset }
})
```

- [ ] **Step 4: Write the panel component tests**

Assert loading text, the empty-selection prompt, a `CONFLICT` heading, the exact CPU/socket conflict message, and `role="alert"` for request errors. Use a report fixture with one `CompatibilityRuleResult`-shaped object.

- [ ] **Step 5: Implement `CompatibilityPanel.vue`**

```vue
<template>
  <section class="compatibility-panel" aria-live="polite">
    <h4>兼容性检查</h4>
    <p v-if="loading && !report">正在检查兼容性…</p>
    <p v-else-if="!report || report.results.length === 0">选择更多配件后将自动检查兼容性</p>
    <template v-else>
      <p :class="['summary', report.overallLevel.toLowerCase()]">{{ summaryLabel }}</p>
      <ul>
        <li
          v-for="result in report.results"
          :key="result.ruleId"
          :class="result.level.toLowerCase()"
          :role="result.level === 'CONFLICT' ? 'alert' : undefined"
        >{{ result.message }}</li>
      </ul>
    </template>
    <p v-if="error" class="request-error" role="alert">{{ error }}</p>
  </section>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  report: { type: Object, default: null },
  loading: { type: Boolean, default: false },
  error: { type: String, default: '' }
})

const labels = {
  COMPATIBLE: '兼容性良好',
  WARNING: '存在注意事项',
  CONFLICT: '发现兼容冲突'
}
const summaryLabel = computed(() => labels[props.report?.overallLevel] || '兼容性检查')
</script>

<style scoped>
.compatibility-panel { margin: 16px 0; padding: 12px; border: 1px solid var(--border-default); border-radius: var(--radius-sm); }
h4 { margin: 0 0 8px; color: var(--text-primary); }
p, ul { margin: 0; }
ul { padding-left: 18px; }
li { margin-top: 6px; color: var(--text-secondary); }
.summary.compatible, li.compatible { color: var(--accent); }
.summary.warning, li.warning { color: var(--price-amber); }
.summary.conflict, li.conflict, .request-error { color: var(--danger); }
</style>
```

- [ ] **Step 6: Wire the panel into the builder**

In `BuildList.vue`, import `CompatibilityPanel`, add `compatibilityReport`, `compatibilityLoading`, and `compatibilityError` props, and insert:

```vue
<CompatibilityPanel
  :report="compatibilityReport"
  :loading="compatibilityLoading"
  :error="compatibilityError"
/>
```

Place it after `.slots` and before `PriceSummary`. In `BuilderPage.vue`, import `watch` and `useCompatibilityStore`, create `const compatibilityStore = useCompatibilityStore()`, pass the three store values to `BuildList`, and add:

```js
watch(
  () => store.selectedIds,
  ids => compatibilityStore.check([...ids]),
  { immediate: true }
)
```

- [ ] **Step 7: Run frontend tests and production build**

```powershell
Set-Location frontend
npm.cmd test -- --run
npm.cmd run build
```

Expected: all frontend tests pass and Vite completes a production build.

- [ ] **Step 8: Commit**

```powershell
git add frontend/src
git commit -m "feat: show live compatibility feedback"
```

---

### Task 8: Add one real conflict E2E flow and continuous integration

**Files:**
- Modify: `frontend/package.json`
- Modify: `frontend/package-lock.json`
- Create: `frontend/playwright.config.js`
- Create: `frontend/e2e/compatibility.spec.js`
- Create: `.github/workflows/ci.yml`
- Modify: `README.md`

**Interfaces:**
- Script `npm run test:e2e` executes Playwright against `http://127.0.0.1:5173`.
- CI starts MySQL, applies Flyway through backend startup, starts Vite, and runs the browser conflict flow.

- [ ] **Step 1: Install the test runner and add scripts**

```powershell
Set-Location frontend
npm.cmd uninstall playwright
npm.cmd install --save-dev @playwright/test@1.61.1
```

Add scripts:

```json
"test:e2e": "playwright test",
"test:e2e:headed": "playwright test --headed"
```

- [ ] **Step 2: Create Playwright configuration**

```js
import { defineConfig } from '@playwright/test'

export default defineConfig({
  testDir: './e2e',
  retries: process.env.CI ? 2 : 0,
  projects: [{ name: 'chromium', use: { browserName: 'chromium' } }],
  use: {
    baseURL: 'http://127.0.0.1:5173',
    trace: 'on-first-retry'
  }
})
```

- [ ] **Step 3: Write the failing conflict E2E test**

```js
import { test, expect } from '@playwright/test'

test('explains a CPU and motherboard socket conflict', async ({ page }) => {
  await page.goto('/')
  await page.getByRole('button', { name: /i5-12400F 散片/ }).click()
  await page.getByRole('button', { name: /02 主板/ }).click()
  await page.getByRole('button', { name: /华硕 TUF GAMING B650M-PLUS WIFI/ }).click()

  await expect(page.getByText('发现兼容冲突')).toBeVisible()
  await expect(page.getByText('CPU 插槽 LGA1700 与主板插槽 AM5 不兼容')).toBeVisible()
})
```

Run with backend and frontend already started. Expected before Tasks 1–7 are complete: FAIL because no compatibility panel exists. Expected now: PASS.

- [ ] **Step 4: Create `.github/workflows/ci.yml`**

```yaml
name: CI

on:
  push:
  pull_request:

jobs:
  test:
    runs-on: ubuntu-latest
    services:
      mysql:
        image: mysql:8.0
        env:
          MYSQL_ROOT_PASSWORD: root
          MYSQL_DATABASE: pc_diy
        ports:
          - 3306:3306
        options: >-
          --health-cmd="mysqladmin ping -h localhost -proot"
          --health-interval=10s --health-timeout=5s --health-retries=10
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
          cache: maven
      - uses: actions/setup-node@v4
        with:
          node-version: '20'
          cache: npm
          cache-dependency-path: frontend/package-lock.json
      - name: Backend tests
        working-directory: backend
        run: mvn -B test
      - name: Frontend install and tests
        working-directory: frontend
        run: |
          npm ci
          npm test -- --run
          npm run build
          npx playwright install --with-deps chromium
      - name: Start backend and verify Flyway
        working-directory: backend
        env:
          DB_URL: jdbc:mysql://127.0.0.1:3306/pc_diy?useUnicode=true&characterEncoding=utf-8
          DB_USERNAME: root
          DB_PASSWORD: root
        run: |
          nohup mvn -B spring-boot:run > ../backend.log 2>&1 &
          for i in {1..60}; do curl -fsS http://127.0.0.1:8080/api/categories && break; sleep 2; done
          curl -fsS http://127.0.0.1:8080/api/categories
      - name: Start frontend
        working-directory: frontend
        run: |
          nohup npm run dev -- --host 127.0.0.1 > ../frontend.log 2>&1 &
          for i in {1..30}; do curl -fsS http://127.0.0.1:5173 && break; sleep 2; done
          curl -fsS http://127.0.0.1:5173
      - name: Compatibility E2E
        working-directory: frontend
        run: npm run test:e2e -- --project=chromium
      - uses: actions/upload-artifact@v4
        if: failure()
        with:
          name: failure-logs
          path: |
            backend.log
            frontend.log
            frontend/test-results
```

- [ ] **Step 5: Update README for the delivered phase**

Document the six rules, the `POST /api/compatibility/check` request/response, Flyway startup behavior, `npm run test:e2e`, and the CI badge. Remove the old statement that compatibility checks are not supported.

- [ ] **Step 6: Run the complete local verification matrix**

```powershell
mvn.cmd -f backend/pom.xml test
Set-Location frontend
npm.cmd test -- --run
npm.cmd run build
npm.cmd run test:e2e
```

Expected: backend suite, frontend suite, Vite build, and socket-conflict E2E all pass.

- [ ] **Step 7: Commit the phase-one delivery**

```powershell
git add .github frontend README.md
git commit -m "ci: verify compatibility flow end to end"
git status --short --branch
```

Expected: the working tree is clean and the branch contains eight independently reviewable commits for this phase.

---

## Final Phase-One Verification

Before declaring the plan complete:

1. Start from an empty MySQL database and confirm Flyway reaches version 4.
2. Start from a copy of the pre-Flyway schema and confirm baseline + V2–V4 succeeds without data loss.
3. Confirm all 72 components remain queryable.
4. Confirm each of the six rules has compatible, conflict, and missing-spec coverage where applicable.
5. Confirm selecting `i5-12400F` plus `华硕 TUF GAMING B650M-PLUS WIFI` produces HTTP 200 with overall `CONFLICT` and the exact explanatory message.
6. Confirm clearing the build resets the panel without calling the compatibility API.
7. Confirm backend tests, frontend tests, production build, and Playwright all pass locally and in GitHub Actions.
8. Confirm no shared-build, recommendation, authentication, Docker, OpenAPI, or deployment work entered this phase.
