# RigPilot Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a modular Spring Boot application that recommends compatible PC builds and supports catalog, cart, inventory-safe orders, notifications, and administration.

**Architecture:** Use a Maven multi-module modular monolith with `rigpilot-common`, `rigpilot-pojo`, and `rigpilot-server`. MySQL remains the source of truth; Redis is limited to cache, business status, and idempotency tokens. Recommendation and compatibility logic live behind focused Java interfaces so they can be unit tested without Spring or a database.

**Tech Stack:** Java 17, Maven 3.9+, Spring Boot 3.5.x, Spring MVC, MyBatis, MySQL 8, Redis 7, JWT, WebSocket, Spring Task, Bean Validation, Knife4j, JUnit 5, Mockito

## Global Constraints

- Deliver a single deployable Spring Boot application; do not split services.
- Keep `rigpilot-common`, `rigpilot-pojo`, and `rigpilot-server` as separate Maven modules.
- Use `/admin/**` for employee APIs and `/user/**` for customer APIs.
- Keep payment simulated; do not integrate a real payment provider.
- Keep recommendation deterministic and rule-driven; do not call an LLM.
- MySQL is authoritative for price, inventory, product status, and order state.
- Revalidate compatibility, price, inventory, and product status during checkout.
- Do not implement multi-vendor, scraping, community, seconds-sale, or message-queue features.
- Use test-first steps and create one focused commit per task.

---

## Planned File Structure

```text
rigpilot
├─ pom.xml
├─ README.md
├─ docker-compose.yml
├─ rigpilot-common
│  ├─ pom.xml
│  └─ src/main/java/com/rigpilot/common
│     ├─ context/BaseContext.java
│     ├─ exception/BusinessException.java
│     ├─ result/ApiResponse.java
│     └─ constant/RedisKeys.java
├─ rigpilot-pojo
│  ├─ pom.xml
│  └─ src/main/java/com/rigpilot
│     ├─ entity
│     ├─ dto
│     └─ vo
└─ rigpilot-server
   ├─ pom.xml
   ├─ src/main/java/com/rigpilot
   │  ├─ RigPilotApplication.java
   │  ├─ config
   │  ├─ controller/admin
   │  ├─ controller/user
   │  ├─ mapper
   │  ├─ service
   │  ├─ compatibility
   │  ├─ recommendation
   │  ├─ websocket
   │  └─ task
   ├─ src/main/resources
   │  ├─ application.yml
   │  ├─ application-dev.yml
   │  ├─ schema.sql
   │  └─ data.sql
   └─ src/test/java/com/rigpilot
      ├─ compatibility
      ├─ recommendation
      ├─ service
      └─ controller
```

### Task 1: Maven Scaffold and Shared API Contract

**Files:**
- Create: `pom.xml`
- Create: `rigpilot-common/pom.xml`
- Create: `rigpilot-pojo/pom.xml`
- Create: `rigpilot-server/pom.xml`
- Create: `rigpilot-common/src/main/java/com/rigpilot/common/result/ApiResponse.java`
- Create: `rigpilot-common/src/main/java/com/rigpilot/common/exception/BusinessException.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/RigPilotApplication.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/config/GlobalExceptionHandler.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/config/GlobalExceptionHandlerTest.java`

**Interfaces:**
- Produces: `ApiResponse<T>` with `code`, `message`, and `data`
- Produces: `BusinessException(int code, String message)`
- Produces: a bootable `RigPilotApplication`

- [ ] **Step 1: Write the failing exception-handler test**

```java
@WebMvcTest
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {
    @Autowired MockMvc mvc;

    @Test
    void returnsStableBusinessErrorShape() throws Exception {
        mvc.perform(get("/test/business"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(40012))
            .andExpect(jsonPath("$.message").value("显卡长度超过机箱限制"));
    }

    @RestController
    static class TestController {
        @GetMapping("/test/business")
        void fail() {
            throw new BusinessException(40012, "显卡长度超过机箱限制");
        }
    }
}
```

- [ ] **Step 2: Run the test and verify the scaffold is missing**

Run: `mvn -pl rigpilot-server -am test -Dtest=GlobalExceptionHandlerTest`

Expected: FAIL because the Maven modules and response classes do not exist.

- [ ] **Step 3: Implement the shared response and exception handler**

```java
public record ApiResponse<T>(int code, String message, T data) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(0, "success", data);
    }

    public static ApiResponse<Void> failure(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
```

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex) {
        return ResponseEntity.badRequest()
            .body(ApiResponse.failure(ex.getCode(), ex.getMessage()));
    }
}
```

- [ ] **Step 4: Run the module tests**

Run: `mvn -pl rigpilot-server -am test`

Expected: PASS with the application context and exception-handler test green.

- [ ] **Step 5: Commit**

```bash
git add pom.xml rigpilot-common rigpilot-pojo rigpilot-server
git commit -m "build: scaffold RigPilot modules"
```

### Task 2: Database Schema, Entities, and MyBatis Baseline

**Files:**
- Create: `docker-compose.yml`
- Create: `rigpilot-server/src/main/resources/schema.sql`
- Create: `rigpilot-server/src/main/resources/data.sql`
- Create: `rigpilot-pojo/src/main/java/com/rigpilot/entity/Component.java`
- Create: `rigpilot-pojo/src/main/java/com/rigpilot/entity/ComponentSpec.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/mapper/ComponentMapper.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/mapper/ComponentMapperTest.java`

**Interfaces:**
- Produces: `ComponentMapper.findAvailableByCategory(Long categoryId)`
- Produces: `ComponentMapper.decreaseStock(Long id, int quantity)`
- Produces: all 16 schema tables defined in the design specification

- [ ] **Step 1: Write mapper integration tests**

```java
@MybatisTest
@Sql({"/schema.sql", "/data.sql"})
class ComponentMapperTest {
    @Autowired ComponentMapper mapper;

    @Test
    void excludesOfflineAndOutOfStockComponents() {
        List<Component> items = mapper.findAvailableByCategory(1L);
        assertThat(items).allMatch(item -> item.getStatus() == 1 && item.getStock() > 0);
    }

    @Test
    void conditionallyDecreasesStock() {
        assertThat(mapper.decreaseStock(1L, 1)).isEqualTo(1);
        assertThat(mapper.decreaseStock(1L, 10_000)).isZero();
    }
}
```

- [ ] **Step 2: Run the mapper test**

Run: `mvn -pl rigpilot-server -am test -Dtest=ComponentMapperTest`

Expected: FAIL because the schema, entities, and mapper are absent.

- [ ] **Step 3: Add the schema and conditional inventory query**

```sql
CREATE TABLE component (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_id BIGINT NOT NULL,
  brand_id BIGINT NOT NULL,
  name VARCHAR(128) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 0,
  image_url VARCHAR(512),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);
```

```java
@Mapper
public interface ComponentMapper {
    @Select("""
        SELECT * FROM component
        WHERE category_id = #{categoryId}
          AND status = 1
          AND stock > 0
        ORDER BY id
        """)
    List<Component> findAvailableByCategory(Long categoryId);

    @Update("""
        UPDATE component
        SET stock = stock - #{quantity}
        WHERE id = #{id} AND stock >= #{quantity}
        """)
    int decreaseStock(Long id, int quantity);
}
```

Add the remaining tables from the specification with foreign keys, unique order numbers, status indexes, and money fields stored as `DECIMAL`.

- [ ] **Step 4: Run mapper tests**

Run: `mvn -pl rigpilot-server -am test -Dtest=ComponentMapperTest`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add docker-compose.yml rigpilot-pojo rigpilot-server/src/main/resources rigpilot-server/src/main/java/com/rigpilot/mapper
git commit -m "feat: add RigPilot database baseline"
```

### Task 3: Dual JWT Authentication and Request Context

**Files:**
- Create: `rigpilot-common/src/main/java/com/rigpilot/common/context/BaseContext.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/config/JwtProperties.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/config/WebMvcConfiguration.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/config/UserJwtInterceptor.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/config/EmployeeJwtInterceptor.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/AuthService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/EmployeeService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/AddressBookService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/user/UserAuthController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/user/AddressBookController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/admin/EmployeeAuthController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/admin/EmployeeController.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/controller/AuthControllerTest.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/service/AddressBookServiceTest.java`

**Interfaces:**
- Produces: `POST /user/auth/login`
- Produces: `POST /admin/auth/login`
- Produces: employee administration and user-owned address CRUD
- Produces: `BaseContext.getCurrentId()` and mandatory `BaseContext.removeCurrentId()`

- [ ] **Step 1: Write authentication-boundary tests**

```java
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {
    @Autowired MockMvc mvc;

    @Test
    void userTokenCannotAccessAdminEndpoint() throws Exception {
        String userToken = loginUser();
        mvc.perform(get("/admin/components").header("Authorization", "Bearer " + userToken))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void missingTokenCannotAccessUserEndpoint() throws Exception {
        mvc.perform(get("/user/build-plans"))
            .andExpect(status().isUnauthorized());
    }
}
```

- [ ] **Step 1a: Write the address ownership test**

```java
@Test
void userCannotModifyAnotherUsersAddress() {
    when(addressBookMapper.findById(9L)).thenReturn(addressOwnedBy(200L));
    BaseContext.setCurrentId(100L);

    assertThatThrownBy(() -> addressBookService.delete(9L))
        .isInstanceOf(BusinessException.class)
        .hasMessage("无权操作该收货地址");
}
```

- [ ] **Step 2: Run the authentication tests**

Run: `mvn -pl rigpilot-server -am test -Dtest='AuthControllerTest,AddressBookServiceTest'`

Expected: FAIL because authentication endpoints and interceptors are absent.

- [ ] **Step 3: Implement request context cleanup**

```java
public final class BaseContext {
    private static final ThreadLocal<Long> CURRENT_ID = new ThreadLocal<>();

    public static void setCurrentId(Long id) { CURRENT_ID.set(id); }
    public static Long getCurrentId() { return CURRENT_ID.get(); }
    public static void removeCurrentId() { CURRENT_ID.remove(); }

    private BaseContext() {}
}
```

Each interceptor must set the ID after validating token type and remove it in `afterCompletion`.

- [ ] **Step 4: Run authentication and context tests**

Run: `mvn -pl rigpilot-server -am test -Dtest='AuthControllerTest,AddressBookServiceTest'`

Expected: PASS; user and employee tokens are not interchangeable.

- [ ] **Step 5: Commit**

```bash
git add rigpilot-common/src/main/java/com/rigpilot/common/context rigpilot-server/src/main/java/com/rigpilot/config rigpilot-server/src/main/java/com/rigpilot/service rigpilot-server/src/main/java/com/rigpilot/controller
git commit -m "feat: add dual JWT authentication"
```

### Task 4: Catalog, Specification, and Inventory Administration

**Files:**
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/admin/CategoryController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/admin/BrandController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/admin/ComponentController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/user/ComponentQueryController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/ComponentService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/FileStorageService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/LocalFileStorageService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/admin/FileController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/config/OpenApiConfiguration.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/annotation/AutoFill.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/aspect/AuditFieldAspect.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/mapper/CategoryMapper.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/mapper/BrandMapper.java`
- Modify: `rigpilot-server/src/main/java/com/rigpilot/mapper/ComponentMapper.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/service/ComponentServiceTest.java`

**Interfaces:**
- Produces: admin CRUD and status endpoints for categories, brands, components, and specs
- Produces: `GET /user/components` and `GET /user/components/{id}`
- Produces: `POST /admin/files` with a validated image URL response
- Produces: Knife4j/OpenAPI documentation and AOP-based create/update audit fields
- Consumes: `ComponentMapper` inventory methods from Task 2

- [ ] **Step 1: Write service validation tests**

```java
@ExtendWith(MockitoExtension.class)
class ComponentServiceTest {
    @Mock ComponentMapper mapper;
    @InjectMocks ComponentService service;

    @Test
    void cannotPublishComponentWithoutCompatibilitySpec() {
        when(mapper.findById(10L)).thenReturn(component(10L, CPU));
        when(mapper.findSpecByComponentId(10L)).thenReturn(null);

        assertThatThrownBy(() -> service.changeStatus(10L, 1))
            .isInstanceOf(BusinessException.class)
            .hasMessage("配件缺少兼容性规格");
    }

    @Test
    void rejectsNonImageUpload() {
        MockMultipartFile file = new MockMultipartFile(
            "file", "payload.exe", "application/octet-stream", new byte[]{1, 2});

        assertThatThrownBy(() -> fileStorageService.store(file))
            .isInstanceOf(BusinessException.class)
            .hasMessage("只允许上传图片文件");
    }
}
```

- [ ] **Step 2: Run the component service tests**

Run: `mvn -pl rigpilot-server -am test -Dtest=ComponentServiceTest`

Expected: FAIL because the catalog service does not exist.

- [ ] **Step 3: Implement catalog validation and filtering**

```java
@Transactional
public void changeStatus(Long componentId, int status) {
    Component component = requireComponent(componentId);
    if (status == 1 && componentMapper.findSpecByComponentId(componentId) == null) {
        throw new BusinessException(40021, "配件缺少兼容性规格");
    }
    componentMapper.updateStatus(componentId, status);
    catalogCache.evictComponent(componentId);
}
```

User-facing queries must always add `status = 1`; admin queries may include every status.

Define `FileStorageService.store(MultipartFile file)` as the storage boundary. The first implementation writes to a configured local upload directory with a generated filename; an OSS implementation can replace it without changing controllers. `AuditFieldAspect` reads the current employee or user ID from `BaseContext` and fills `createdAt`, `createdBy`, `updatedAt`, and `updatedBy` for methods annotated with `@AutoFill`.

- [ ] **Step 4: Run catalog tests**

Run: `mvn -pl rigpilot-server -am test -Dtest=ComponentServiceTest`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add rigpilot-server/src/main/java/com/rigpilot/controller rigpilot-server/src/main/java/com/rigpilot/service rigpilot-server/src/main/java/com/rigpilot/config/OpenApiConfiguration.java rigpilot-server/src/main/java/com/rigpilot/annotation rigpilot-server/src/main/java/com/rigpilot/aspect rigpilot-server/src/main/java/com/rigpilot/mapper rigpilot-server/src/test/java/com/rigpilot/service/ComponentServiceTest.java
git commit -m "feat: add component catalog management"
```

### Task 5: Saved Build Plans and Official Presets

**Files:**
- Create: `rigpilot-pojo/src/main/java/com/rigpilot/dto/BuildPlanSaveRequest.java`
- Create: `rigpilot-pojo/src/main/java/com/rigpilot/vo/BuildPlanView.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/BuildPlanService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/PresetBuildService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/user/BuildPlanController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/user/PresetBuildController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/admin/PresetBuildAdminController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/mapper/BuildPlanMapper.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/service/BuildPlanServiceTest.java`

**Interfaces:**
- Produces: create, read, update, copy, and delete operations for a user's plans
- Produces: conversion from an enabled official preset to a personal plan
- Consumes: current user ID from `BaseContext`

- [ ] **Step 1: Write ownership and total-calculation tests**

```java
@Test
void userCannotReadAnotherUsersPlan() {
    when(buildPlanMapper.findById(88L)).thenReturn(planOwnedBy(200L));
    BaseContext.setCurrentId(100L);

    assertThatThrownBy(() -> service.getById(88L))
        .isInstanceOf(BusinessException.class)
        .hasMessage("无权访问该装机方案");
}
```

- [ ] **Step 2: Run the build-plan tests**

Run: `mvn -pl rigpilot-server -am test -Dtest=BuildPlanServiceTest`

Expected: FAIL because the plan service is absent.

- [ ] **Step 3: Implement plan ownership and server-side totals**

```java
private BuildPlan requireOwnedPlan(Long id) {
    BuildPlan plan = buildPlanMapper.findById(id);
    if (plan == null || !Objects.equals(plan.getUserId(), BaseContext.getCurrentId())) {
        throw new BusinessException(40301, "无权访问该装机方案");
    }
    return plan;
}
```

Always calculate total price and estimated power from current component data; ignore totals submitted by the client.

- [ ] **Step 4: Run build-plan tests**

Run: `mvn -pl rigpilot-server -am test -Dtest=BuildPlanServiceTest`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add rigpilot-pojo rigpilot-server/src/main/java/com/rigpilot/service rigpilot-server/src/main/java/com/rigpilot/controller rigpilot-server/src/main/java/com/rigpilot/mapper/BuildPlanMapper.java rigpilot-server/src/test/java/com/rigpilot/service/BuildPlanServiceTest.java
git commit -m "feat: add saved builds and presets"
```

### Task 6: Compatibility Rule Engine

**Files:**
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/CompatibilityRule.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/CompatibilityResult.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/BuildContext.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/CompatibilityService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/rule/CpuSocketRule.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/rule/MemoryTypeRule.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/rule/MainboardCaseRule.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/rule/GpuLengthRule.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/rule/CoolerRule.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/rule/PowerSupplyRule.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/rule/StorageInterfaceRule.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/compatibility/rule/BudgetRule.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/compatibility/CompatibilityServiceTest.java`

**Interfaces:**
- Produces: `List<CompatibilityResult> CompatibilityService.check(BuildContext context)`
- Produces: stable rule codes and `PASS`, `WARNING`, `ERROR` severity
- Consumes: component and specification snapshots in `BuildContext`

- [ ] **Step 1: Write rule boundary tests**

```java
@Test
void rejectsMismatchedCpuSocket() {
    BuildContext context = contextWithCpuSocket("AM5").andMainboardSocket("LGA1700");
    CompatibilityResult result = new CpuSocketRule().check(context);

    assertThat(result.ruleCode()).isEqualTo("CPU_MAINBOARD_SOCKET");
    assertThat(result.level()).isEqualTo(ERROR);
    assertThat(result.passed()).isFalse();
}

@Test
void warnsWhenPowerHeadroomIsBelowTwentyFivePercent() {
    BuildContext context = contextWithPower(500, 600);
    CompatibilityResult result = new PowerSupplyRule(new BigDecimal("1.25")).check(context);

    assertThat(result.level()).isEqualTo(WARNING);
}
```

- [ ] **Step 2: Run compatibility tests**

Run: `mvn -pl rigpilot-server -am test -Dtest='*Compatibility*Test'`

Expected: FAIL because rule types are absent.

- [ ] **Step 3: Implement the rule contract and aggregator**

```java
public interface CompatibilityRule {
    CompatibilityResult check(BuildContext context);
}
```

```java
@Service
public class CompatibilityService {
    private final List<CompatibilityRule> rules;

    public CompatibilityService(List<CompatibilityRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public List<CompatibilityResult> check(BuildContext context) {
        return rules.stream().map(rule -> rule.check(context)).toList();
    }
}
```

- [ ] **Step 4: Run all compatibility tests**

Run: `mvn -pl rigpilot-server -am test -Dtest='*Compatibility*Test'`

Expected: PASS for matching, mismatching, missing-value, and exact-boundary cases.

- [ ] **Step 5: Commit**

```bash
git add rigpilot-server/src/main/java/com/rigpilot/compatibility rigpilot-server/src/test/java/com/rigpilot/compatibility
git commit -m "feat: add PC compatibility rule engine"
```

### Task 7: Deterministic Recommendation Engine

**Files:**
- Create: `rigpilot-pojo/src/main/java/com/rigpilot/dto/RecommendationRequest.java`
- Create: `rigpilot-pojo/src/main/java/com/rigpilot/vo/RecommendationView.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/recommendation/CandidateScorer.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/recommendation/BudgetAllocator.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/recommendation/RecommendationService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/user/RecommendationController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/mapper/UsageProfileMapper.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/recommendation/RecommendationServiceTest.java`

**Interfaces:**
- Produces: `POST /user/recommendations`
- Produces: deterministic `RecommendationView` with items, total, power, reasons, and compatibility results
- Consumes: `CompatibilityService.check(BuildContext)`

- [ ] **Step 1: Write deterministic recommendation tests**

```java
@Test
void returnsCompleteCompatibleBuildWithinBudget() {
    RecommendationRequest request = new RecommendationRequest(
        new BigDecimal("8000"), Usage.GAMING, Preference.GPU, Set.of("AMD"), false);

    RecommendationView first = service.recommend(request);
    RecommendationView second = service.recommend(request);

    assertThat(first).isEqualTo(second);
    assertThat(first.total()).isLessThanOrEqualTo(new BigDecimal("8400"));
    assertThat(first.items()).extracting(BuildItemView::slot)
        .containsExactlyInAnyOrder(CPU, MAINBOARD, GPU, MEMORY, STORAGE, COOLER, PSU, CASE);
    assertThat(first.compatibility()).noneMatch(r -> r.level() == ERROR);
}
```

- [ ] **Step 2: Run recommendation tests**

Run: `mvn -pl rigpilot-server -am test -Dtest=RecommendationServiceTest`

Expected: FAIL because allocation and scoring services are absent.

- [ ] **Step 3: Implement stable scoring**

```java
public BigDecimal score(ComponentCandidate item, UsageWeights weights, Set<String> brands) {
    BigDecimal brandBonus = brands.contains(item.brandName())
        ? new BigDecimal("5") : BigDecimal.ZERO;
    return item.performanceScore().multiply(weights.performance())
        .add(item.valueScore().multiply(weights.value()))
        .add(brandBonus)
        .add(item.stockScore());
}
```

Sort equal scores by lower price and then component ID to guarantee deterministic output. Apply category-specific selection order by usage, then run the complete compatibility service before returning.

- [ ] **Step 4: Run recommendation tests**

Run: `mvn -pl rigpilot-server -am test -Dtest=RecommendationServiceTest`

Expected: PASS for all four usage profiles, no-stock filtering, budget boundaries, and repeated calls.

- [ ] **Step 5: Commit**

```bash
git add rigpilot-pojo rigpilot-server/src/main/java/com/rigpilot/recommendation rigpilot-server/src/main/java/com/rigpilot/controller/user/RecommendationController.java rigpilot-server/src/main/java/com/rigpilot/mapper/UsageProfileMapper.java rigpilot-server/src/test/java/com/rigpilot/recommendation
git commit -m "feat: add deterministic build recommendations"
```

### Task 8: Shopping Cart and Checkout Token

**Files:**
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/ShoppingCartService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/CheckoutTokenService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/user/ShoppingCartController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/mapper/ShoppingCartMapper.java`
- Create: `rigpilot-common/src/main/java/com/rigpilot/common/constant/RedisKeys.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/service/ShoppingCartServiceTest.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/service/CheckoutTokenServiceTest.java`

**Interfaces:**
- Produces: add plan to cart, update quantity, remove, list, and clear operations
- Produces: one-time checkout tokens stored under `rigpilot:checkout:{userId}:{token}`

- [ ] **Step 1: Write cart ownership and one-time-token tests**

```java
@Test
void checkoutTokenCanOnlyBeConsumedOnce() {
    String token = tokenService.issue(100L);
    assertThat(tokenService.consume(100L, token)).isTrue();
    assertThat(tokenService.consume(100L, token)).isFalse();
}
```

- [ ] **Step 2: Run cart and token tests**

Run: `mvn -pl rigpilot-server -am test -Dtest='ShoppingCartServiceTest,CheckoutTokenServiceTest'`

Expected: FAIL because the services are absent.

- [ ] **Step 3: Implement atomic token consumption**

```java
public boolean consume(Long userId, String token) {
    String key = RedisKeys.checkoutToken(userId, token);
    return Boolean.TRUE.equals(stringRedisTemplate.delete(key));
}
```

Issue tokens with a ten-minute TTL. The cart must copy component IDs and quantities from the selected build plan but must not copy client-provided prices.

- [ ] **Step 4: Run cart and token tests**

Run: `mvn -pl rigpilot-server -am test -Dtest='ShoppingCartServiceTest,CheckoutTokenServiceTest'`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add rigpilot-common/src/main/java/com/rigpilot/common/constant rigpilot-server/src/main/java/com/rigpilot/service rigpilot-server/src/main/java/com/rigpilot/controller/user/ShoppingCartController.java rigpilot-server/src/main/java/com/rigpilot/mapper/ShoppingCartMapper.java rigpilot-server/src/test/java/com/rigpilot/service
git commit -m "feat: add cart and checkout idempotency"
```

### Task 9: Inventory-Safe Order Creation and Snapshots

**Files:**
- Create: `rigpilot-pojo/src/main/java/com/rigpilot/dto/OrderSubmitRequest.java`
- Create: `rigpilot-pojo/src/main/java/com/rigpilot/vo/OrderView.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/OrderService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/mapper/OrderMapper.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/mapper/OrderDetailMapper.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/mapper/OrderLogMapper.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/user/OrderController.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/service/OrderServiceTransactionTest.java`

**Interfaces:**
- Produces: transactional order submission with immutable item snapshots
- Produces: unique order number and `PENDING_PAYMENT` initial state
- Consumes: one-time token, current cart, component state, compatibility service, and conditional stock update

- [ ] **Step 1: Write transaction rollback tests**

```java
@SpringBootTest
@Transactional
class OrderServiceTransactionTest {
    @Autowired OrderService service;
    @Autowired ComponentMapper componentMapper;
    @Autowired OrderMapper orderMapper;

    @Test
    void rollsBackEveryStockChangeWhenOneItemIsInsufficient() {
        int cpuBefore = componentMapper.findById(1L).getStock();
        makeComponentOutOfStock(2L);

        assertThatThrownBy(() -> service.submit(validRequest()))
            .hasMessage("配件库存不足");

        assertThat(componentMapper.findById(1L).getStock()).isEqualTo(cpuBefore);
        assertThat(orderMapper.countAll()).isZero();
    }
}
```

- [ ] **Step 2: Run transaction tests**

Run: `mvn -pl rigpilot-server -am test -Dtest=OrderServiceTransactionTest`

Expected: FAIL because order submission is absent.

- [ ] **Step 3: Implement the transaction boundary**

```java
@Transactional
public OrderView submit(OrderSubmitRequest request) {
    requireCheckoutToken(request.checkoutToken());
    List<CartLine> lines = cartService.currentLines();
    BuildContext context = buildContextFactory.from(lines);
    rejectCompatibilityErrors(compatibilityService.check(context));
    List<Component> current = componentService.reloadForCheckout(lines);
    Order order = orderFactory.create(current, request.addressId());
    orderMapper.insert(order);
    insertSnapshotsAndDecreaseStock(order, current, lines);
    orderLogMapper.insert(OrderLog.created(order.getId()));
    cartService.clear();
    return orderAssembler.toView(order);
}
```

For every item, check `decreaseStock(...) == 1`; otherwise throw `BusinessException` so the whole transaction rolls back.

- [ ] **Step 4: Run order transaction tests**

Run: `mvn -pl rigpilot-server -am test -Dtest=OrderServiceTransactionTest`

Expected: PASS, including price-change snapshot and insufficient-stock cases.

- [ ] **Step 5: Commit**

```bash
git add rigpilot-pojo rigpilot-server/src/main/java/com/rigpilot/service/OrderService.java rigpilot-server/src/main/java/com/rigpilot/mapper/OrderMapper.java rigpilot-server/src/main/java/com/rigpilot/mapper/OrderDetailMapper.java rigpilot-server/src/main/java/com/rigpilot/mapper/OrderLogMapper.java rigpilot-server/src/main/java/com/rigpilot/controller/user/OrderController.java rigpilot-server/src/test/java/com/rigpilot/service/OrderServiceTransactionTest.java
git commit -m "feat: add inventory-safe checkout"
```

### Task 10: Order State Machine, Simulated Payment, and Timeout Closure

**Files:**
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/OrderStateMachine.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/task/OrderTimeoutTask.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/admin/OrderAdminController.java`
- Modify: `rigpilot-server/src/main/java/com/rigpilot/controller/user/OrderController.java`
- Modify: `rigpilot-server/src/main/java/com/rigpilot/service/OrderService.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/service/OrderStateMachineTest.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/task/OrderTimeoutTaskTest.java`

**Interfaces:**
- Produces: explicit allowed transitions from pending payment to completion or cancellation
- Produces: idempotent stock return on cancellation, rejection, or timeout
- Produces: scheduled close operation for expired unpaid orders

- [ ] **Step 1: Write illegal-transition and idempotency tests**

```java
@Test
void cannotShipAnUnpaidOrder() {
    assertThatThrownBy(() -> stateMachine.requireTransition(PENDING_PAYMENT, SHIPPING))
        .hasMessage("订单状态不允许该操作");
}

@Test
void timeoutJobDoesNotReturnStockTwice() {
    task.closeExpiredOrders();
    int stockAfterFirstRun = stockOf(1L);
    task.closeExpiredOrders();
    assertThat(stockOf(1L)).isEqualTo(stockAfterFirstRun);
}
```

- [ ] **Step 2: Run state and timeout tests**

Run: `mvn -pl rigpilot-server -am test -Dtest='OrderStateMachineTest,OrderTimeoutTaskTest'`

Expected: FAIL because state transitions and scheduled closure are absent.

- [ ] **Step 3: Implement explicit transitions**

```java
private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
    PENDING_PAYMENT, Set.of(PENDING_CONFIRMATION, CANCELLED),
    PENDING_CONFIRMATION, Set.of(PREPARING, CANCELLED),
    PREPARING, Set.of(ASSEMBLING),
    ASSEMBLING, Set.of(PENDING_SHIPMENT),
    PENDING_SHIPMENT, Set.of(SHIPPING),
    SHIPPING, Set.of(COMPLETED)
);
```

Use a conditional status update in MyBatis. Only the transaction that successfully changes an order to `CANCELLED` may return inventory.

- [ ] **Step 4: Run lifecycle tests**

Run: `mvn -pl rigpilot-server -am test -Dtest='OrderStateMachineTest,OrderTimeoutTaskTest'`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add rigpilot-server/src/main/java/com/rigpilot/service rigpilot-server/src/main/java/com/rigpilot/task rigpilot-server/src/main/java/com/rigpilot/controller rigpilot-server/src/test/java/com/rigpilot
git commit -m "feat: add order lifecycle management"
```

### Task 11: WebSocket Notifications and Redis Cache Boundaries

**Files:**
- Create: `rigpilot-server/src/main/java/com/rigpilot/config/WebSocketConfiguration.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/websocket/OrderNotificationService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/CatalogCache.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/BusinessStatusService.java`
- Modify: `rigpilot-server/src/main/java/com/rigpilot/service/ComponentService.java`
- Modify: `rigpilot-server/src/main/java/com/rigpilot/service/OrderService.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/service/CatalogCacheTest.java`
- Test: `rigpilot-server/src/test/java/com/rigpilot/websocket/OrderNotificationServiceTest.java`

**Interfaces:**
- Produces: `/ws/orders?token=...` authenticated order notification channel
- Produces: Cache Aside reads with explicit eviction after writes
- Produces: business acceptance status stored under `rigpilot:business:accepting`

- [ ] **Step 1: Write cache eviction and notification tests**

```java
@Test
void componentUpdateEvictsDetailCache() {
    componentService.update(updateRequest(10L));
    verify(redisTemplate).delete("rigpilot:component:10");
}

@Test
void notificationFailureDoesNotRollbackOrderState() {
    doThrow(new IllegalStateException("socket closed"))
        .when(notificationService).send(anyLong(), any());

    assertThatCode(() -> orderService.advance(99L, ASSEMBLING))
        .doesNotThrowAnyException();
}
```

- [ ] **Step 2: Run notification and cache tests**

Run: `mvn -pl rigpilot-server -am test -Dtest='CatalogCacheTest,OrderNotificationServiceTest'`

Expected: FAIL because cache and WebSocket services are absent.

- [ ] **Step 3: Implement Cache Aside and best-effort notification**

```java
public ComponentView get(Long id) {
    String key = RedisKeys.component(id);
    ComponentView cached = read(key);
    if (cached != null) return cached;
    ComponentView loaded = loadFromDatabase(id);
    write(key, loaded, Duration.ofMinutes(10));
    return loaded;
}
```

Commit database changes before sending WebSocket messages. Catch notification failures and log them; never reverse a successful order transition because a client is offline.

- [ ] **Step 4: Run cache and notification tests**

Run: `mvn -pl rigpilot-server -am test -Dtest='CatalogCacheTest,OrderNotificationServiceTest'`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add rigpilot-server/src/main/java/com/rigpilot/config/WebSocketConfiguration.java rigpilot-server/src/main/java/com/rigpilot/websocket rigpilot-server/src/main/java/com/rigpilot/service rigpilot-server/src/test/java/com/rigpilot
git commit -m "feat: add caching and order notifications"
```

### Task 12: Statistics, Documentation, and End-to-End Acceptance

**Files:**
- Create: `rigpilot-server/src/main/java/com/rigpilot/service/StatisticsService.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/controller/admin/StatisticsController.java`
- Create: `rigpilot-server/src/main/java/com/rigpilot/mapper/StatisticsMapper.java`
- Create: `rigpilot-server/src/test/java/com/rigpilot/acceptance/CoreFlowAcceptanceTest.java`
- Modify: `README.md`
- Modify: `rigpilot-server/src/main/resources/data.sql`

**Interfaces:**
- Produces: daily order count, revenue, completion rate, popular components, and budget bands
- Produces: one automated acceptance path from catalog data to completed order
- Produces: verified setup and start commands in README

- [ ] **Step 1: Write the end-to-end acceptance test**

```java
@SpringBootTest
@AutoConfigureMockMvc
class CoreFlowAcceptanceTest {
    @Autowired MockMvc mvc;

    @Test
    void completesTheCoreRigPilotFlow() throws Exception {
        String token = loginUser();
        String buildId = requestGamingRecommendation(token, new BigDecimal("8000"));
        assertCompatible(token, buildId);
        addBuildToCart(token, buildId);
        String orderId = submitAndPay(token);
        advanceAsAdmin(orderId, PREPARING, ASSEMBLING, PENDING_SHIPMENT, SHIPPING, COMPLETED);
        assertOrderStatus(token, orderId, COMPLETED);
    }
}
```

- [ ] **Step 2: Run the acceptance test**

Run: `mvn -pl rigpilot-server -am test -Dtest=CoreFlowAcceptanceTest`

Expected: FAIL until all public endpoints and representative seed data are connected.

- [ ] **Step 3: Complete statistics and seed data**

```sql
SELECT component_name, SUM(quantity) AS sold_quantity
FROM order_detail od
JOIN orders o ON o.id = od.order_id
WHERE o.status = 'COMPLETED'
  AND o.created_at >= #{start}
  AND o.created_at < #{end}
GROUP BY component_name
ORDER BY sold_quantity DESC
LIMIT 10;
```

Add representative seed data for all eight required component categories and all four usage profiles. Update README with the exact environment variables, schema initialization command, application start command, Knife4j URL, and test command verified in this task.

- [ ] **Step 4: Run the full verification suite**

Run: `mvn clean verify`

Expected: BUILD SUCCESS with unit, mapper, transaction, controller, and acceptance tests passing.

- [ ] **Step 5: Commit**

```bash
git add rigpilot-server README.md
git commit -m "feat: complete RigPilot MVP"
```

### Task 13: Simplified Vue Demonstration Clients

**Files:**
- Create: `frontend/package.json`
- Create: `frontend/vite.config.js`
- Create: `frontend/src/main.js`
- Create: `frontend/src/router/index.js`
- Create: `frontend/src/api/client.js`
- Create: `frontend/src/stores/auth.js`
- Create: `frontend/src/stores/build.js`
- Create: `frontend/src/pages/user/BuilderPage.vue`
- Create: `frontend/src/pages/user/CartPage.vue`
- Create: `frontend/src/pages/user/OrdersPage.vue`
- Create: `frontend/src/pages/admin/ComponentAdminPage.vue`
- Create: `frontend/src/pages/admin/OrderAdminPage.vue`
- Test: `frontend/src/stores/__tests__/build.spec.js`
- Test: `frontend/src/pages/user/__tests__/BuilderPage.spec.js`

**Interfaces:**
- Consumes: documented `/user/**` and `/admin/**` REST APIs
- Consumes: `/ws/orders?token=...` for user order notifications
- Produces: a demonstration UI for the complete acceptance flow

- [ ] **Step 1: Write the build-store test**

```javascript
import { setActivePinia, createPinia } from 'pinia'
import { useBuildStore } from '../build'

beforeEach(() => setActivePinia(createPinia()))

it('replaces a component and applies the server compatibility result', () => {
  const store = useBuildStore()
  store.setRecommendation({
    items: [{ slot: 'CPU', componentId: 1 }],
    compatibility: []
  })
  store.applyReplacement({
    item: { slot: 'CPU', componentId: 2 },
    compatibility: [{ ruleCode: 'CPU_MAINBOARD_SOCKET', level: 'PASS', passed: true }]
  })

  expect(store.items.find(item => item.slot === 'CPU').componentId).toBe(2)
  expect(store.compatibility[0].level).toBe('PASS')
})
```

- [ ] **Step 2: Run the frontend test**

Run: `cd frontend && npm test -- --run`

Expected: FAIL because the frontend package and store are absent.

- [ ] **Step 3: Implement the focused build store**

```javascript
export const useBuildStore = defineStore('build', {
  state: () => ({
    items: [],
    compatibility: [],
    total: 0,
    estimatedPower: 0
  }),
  actions: {
    setRecommendation(result) {
      this.$patch(result)
    },
    applyReplacement(result) {
      this.items = this.items
        .filter(item => item.slot !== result.item.slot)
        .concat(result.item)
      this.compatibility = result.compatibility
    }
  }
})
```

Implement only the screens needed to demonstrate recommendation, replacement, cart, orders, component administration, and order administration. Keep authentication tokens in Pinia memory plus session storage; do not add unrelated visual features.

- [ ] **Step 4: Run frontend and backend verification**

Run: `cd frontend && npm test -- --run`

Expected: all Vitest tests PASS.

Run: `mvn clean verify`

Expected: BUILD SUCCESS.

- [ ] **Step 5: Commit**

```bash
git add frontend README.md
git commit -m "feat: add RigPilot demonstration clients"
```

## Final Verification

- [ ] Run `mvn clean verify` and confirm `BUILD SUCCESS`.
- [ ] Start MySQL and Redis with `docker compose up -d`.
- [ ] Start the application and confirm its health endpoint returns HTTP 200.
- [ ] Open Knife4j and complete the documented user and admin flows.
- [ ] Verify the recommendation contains all eight required component slots.
- [ ] Verify no recommendation contains an `ERROR` compatibility result.
- [ ] Verify insufficient inventory rolls the entire order back.
- [ ] Run the timeout task twice and verify stock is returned once.
- [ ] Verify a disconnected WebSocket client does not affect order state.
- [ ] Run `cd frontend && npm test -- --run` and confirm all frontend tests pass.
- [ ] Complete the recommendation-to-order flow in the user UI.
- [ ] Complete the catalog-to-completion flow in the admin UI.
- [ ] Update the README project-status checklist to match implemented features.
