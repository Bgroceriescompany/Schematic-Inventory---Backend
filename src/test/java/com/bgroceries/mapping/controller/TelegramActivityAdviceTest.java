package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.config.TelegramActivityAdvice;
import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.service.*;
import com.bgroceries.mapping.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TelegramActivityAdviceTest {
    private final TelegramNotificationService telegram = mock(TelegramNotificationService.class);
    private final MappingService mapping = mock(MappingService.class);
    private final AuthService auth = mock(AuthService.class);
    private final AccountSessionService sessions = mock(AccountSessionService.class);
    private final StockMovementService stock = mock(StockMovementService.class);
    private final RefillLogRepository refills = mock(RefillLogRepository.class);
    private final LocationImportService imports = mock(LocationImportService.class);
    private final AuditPostRepository auditPosts = mock(AuditPostRepository.class);
    private final LocationCodeRepository locations = mock(LocationCodeRepository.class);
    private final ProductGroupRepository groups = mock(ProductGroupRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final UserService userService = mock(UserService.class);
    private final CategoryRepository categories = mock(CategoryRepository.class);
    private final BrandRepository brands = mock(BrandRepository.class);
    private MockMvc mvc;
    private final User operator = new User("operator", "secret-password", "Store Operator", "ADMIN", true);

    @BeforeEach void setup() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(operator, null, List.of()));
        mvc = MockMvcBuilders.standaloneSetup(new ProductController(mapping), new AuthController(auth, sessions),
                new StockController(stock), new LocationCodeController(mapping),
                new AuditPostController(auditPosts),
                new ProductGroupController(groups), new WarehouseLocationController(mapping),
                new UserController(userService), new CategoryController(categories), new BrandController(brands),
                new RoleActivityController(telegram),
                new StockRoomLocationController(mapping), new MainStoreLocationController(mapping),
                new LocationImportController(imports, mock(CanonicalCodeService.class)),
                new RefillController(refills, mock(ProductRepository.class), mock(LocationCodeRepository.class),
                        mock(StockOnHandRepository.class), stock))
                .setCustomArgumentResolvers(new org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver())
                .setControllerAdvice(new TelegramActivityAdvice(telegram, locations, users, stock)).build();
    }
    @AfterEach void clear() { SecurityContextHolder.clearContext(); }

    @Test void browsingAndFailedMutationsStayQuiet() throws Exception {
        when(mapping.getAllProducts()).thenReturn(List.of());
        mvc.perform(get("/api/products")).andExpect(status().isOk());
        when(mapping.saveProduct(any())).thenThrow(new IllegalArgumentException("invalid"));
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        when(auth.login(any())).thenThrow(new IllegalArgumentException("invalid login"));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(telegram);
    }

    @Test void loginUsesReturnedUserAndNeverPasswordOrToken() throws Exception {
        SecurityContextHolder.clearContext();
        when(auth.login(any())).thenReturn(new LoginResponse("secret-jwt", new UserDto(operator)));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"operator\",\"password\":\"secret-password\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity("Store Operator (operator)", "Login", "", "", "");
    }

    @Test void logoutUsesAuthenticatedActor() throws Exception {
        mvc.perform(post("/api/auth/logout").requestAttr("accountSessionId", "session").principal(
                SecurityContextHolder.getContext().getAuthentication())).andExpect(status().isOk());
        verify(telegram).activity("Store Operator (operator)", "Logout", "", "", "");
    }

    @Test void createUpdateAndDeleteProductHaveBusinessActions() throws Exception {
        Product product = new Product(); product.setId("P1"); product.setNameEn("Milk");
        when(mapping.saveProduct(any())).thenReturn(product);
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        verify(telegram).activity(eq("Store Operator (operator)"), eq("Create product"), eq(""), contains("Milk"), eq(""));
        mvc.perform(put("/api/products/P1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Update product"), eq(""), contains("Milk"), eq(""));
        mvc.perform(delete("/api/products/P1")).andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Delete product"), eq(""), contains("P1"), eq(""));
    }

    @Test void batchTransferListsEveryProductAndCombinesStockBatches() throws Exception {
        Product first = new Product(); first.setId("P1"); first.setSku("SKU1"); first.setNameEn("Spray Shoes");
        Product second = new Product(); second.setId("P2"); second.setSku("SKU2"); second.setNameEn("Green Tea");
        LocationCode from = new WarehouseLocationCode(); from.setCode("WH-01");
        LocationCode to = new StockRoomLocationCode(); to.setCode("SR-02");
        var movements = new java.util.ArrayList<StockMovement>();
        for (int n = 0; n < 3; n++) {
            StockMovement movement = new StockMovement(); movement.setId("MOV" + n);
            movement.setProduct(n < 2 ? first : second); movement.setQty(n + 1);
            movement.setFromLocation(from); movement.setToLocation(to); movement.setRefDoc("TRF-many");
            movements.add(movement);
        }
        when(stock.transferBatch(any())).thenReturn(movements);
        mvc.perform(post("/api/stock/transfer/batch").contentType(MediaType.APPLICATION_JSON)
                .content("[{\"productId\":\"P1\",\"fromLocationId\":\"L1\",\"toLocationId\":\"L2\",\"qty\":3},{\"productId\":\"P2\",\"fromLocationId\":\"L1\",\"toLocationId\":\"L2\",\"qty\":3}]"))
                .andExpect(status().isOk());
        verify(telegram).activity(eq("Store Operator (operator)"), eq("Transfer products"),
                eq("Warehouse (WH-01) → Stock room (SR-02)"),
                eq("Items = 2\n1. Item = Spray Shoes (SKU1) — Quantity = 3\n2. Item = Green Tea (SKU2) — Quantity = 3\nReference = TRF-many"), eq(""));
    }

    @Test void transferIncludesRouteQuantityAndUploadedProofWithoutTrustingUserId() throws Exception {
        StockMovement movement = new StockMovement(); movement.setId("MOV1"); movement.setQty(5);
        LocationCode from = new WarehouseLocationCode(); from.setCode("WH-01"); movement.setFromLocation(from);
        LocationCode to = new StockRoomLocationCode(); to.setCode("SR-02"); movement.setToLocation(to);
        when(stock.transfer(any())).thenReturn(movement);
        mvc.perform(post("/api/stock/transfer").contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":\"P1\",\"fromLocationId\":\"L1\",\"toLocationId\":\"L2\",\"qty\":5,\"userId\":\"forged-user\",\"photoProofUrl\":\"data:image/png;base64,aW1hZ2U=\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(eq("Store Operator (operator)"), eq("Transfer products"),
                eq("Warehouse (WH-01) → Stock room (SR-02)"), contains("Quantity = 5"), eq("data:image/png;base64,aW1hZ2U="));
    }

    @Test void notificationExceptionDoesNotChangeSuccessfulResponse() throws Exception {
        doThrow(new IllegalStateException("queue unavailable")).when(telegram).activity(anyString(), anyString(), anyString(), anyString(), anyString());
        mvc.perform(delete("/api/products/P1")).andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
    }

    @Test void heartbeatAndImportPreviewStayQuiet() throws Exception {
        when(sessions.touch(any(), any())).thenReturn(true);
        mvc.perform(post("/api/auth/activity").requestAttr("accountSessionId", "session")).andExpect(status().isOk());
        when(imports.dryRun(anyList())).thenReturn(new DryRunImportResult());
        mvc.perform(post("/api/locations/import/dry-run").contentType(MediaType.APPLICATION_JSON).content("[]"))
                .andExpect(status().isOk());
        verifyNoInteractions(telegram);
    }

    @Test void confirmedUploadAndLocationCreationAreReported() throws Exception {
        when(imports.confirmImport(any())).thenReturn(java.util.Map.of("created", 2));
        mvc.perform(post("/api/locations/import/confirm").contentType(MediaType.APPLICATION_JSON).content("{\"rows\":[]}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Upload / import locations"), anyString(), anyString(), eq(""));
        WarehouseLocationCode location = new WarehouseLocationCode(); location.setId("L1"); location.setCode("WH-01");
        when(mapping.saveLocationCode(any())).thenReturn(location);
        mvc.perform(post("/api/locations").contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"WH-01\",\"area\":\"WAREHOUSE\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Create location"), eq("Warehouse (WH-01)"), contains("WH-01"), eq(""));
    }

    @Test void refillIncludesProofAndBothLocations() throws Exception {
        when(refills.save(any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(post("/api/refill/complete").contentType(MediaType.APPLICATION_JSON)
                .content("{\"productName\":\"Milk\",\"quantity\":4,\"area\":\"STORE\",\"stockRoomLocationCode\":\"SR-01\",\"mainStoreLocationCode\":\"GRC-02\",\"photoProofUrl\":\"data:image/png;base64,aW1hZ2U=\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(eq("Store Operator (operator)"), eq("Refill product"),
                eq("Stock room (SR-01) → GRC-02"), contains("Quantity = 4"), eq("data:image/png;base64,aW1hZ2U="));
    }

    @Test void batchTransferSendsOneSummaryWithItemCount() throws Exception {
        Product first = new Product(); first.setId("P1"); first.setNameEn("First product");
        Product second = new Product(); second.setId("P2"); second.setNameEn("Second product");
        StockMovement one = new StockMovement(); one.setProduct(first); one.setQty(2);
        StockMovement two = new StockMovement(); two.setProduct(second); two.setQty(3);
        when(stock.transferBatch(anyList())).thenReturn(List.of(one, two));
        mvc.perform(post("/api/stock/transfer/batch").contentType(MediaType.APPLICATION_JSON)
                .content("[{\"productId\":\"P1\",\"fromLocationId\":\"WH-01\",\"toLocationId\":\"SR-01\",\"qty\":2},{\"productId\":\"P2\",\"qty\":3}]"))
                .andExpect(status().isOk());
        verify(telegram, times(1)).activity(anyString(), eq("Transfer products"),
                eq("Warehouse (WH-01) → Stock room (SR-01)"), contains("Items = 2"), eq(""));
    }

    @Test void publishedAuditPostUsesAuthenticatedNameAndOptionalPhoto() throws Exception {
        when(auditPosts.save(any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(post("/api/audit-posts").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"AUD-1\",\"type\":\"REFILL\",\"authorFullName\":\"forged-author\",\"productName\":\"Milk\",\"locationCode\":\"GRC-01\",\"stockRoomLocationCode\":\"SR-01\",\"photoProofUrl\":\"data:image/png;base64,aW1hZ2U=\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(eq("Store Operator (operator)"), eq("Create audit post (REFILL)"),
                eq("Stock room (SR-01) → GRC-01"), contains("Milk"), eq("data:image/png;base64,aW1hZ2U="));
        mvc.perform(delete("/api/audit-posts/AUD-1")).andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Delete audit post"), eq(""), contains("AUD-1"), eq(""));
    }

    @Test void productGroupShowsCodeAndDescriptionWithoutAnyLocation() throws Exception {
        when(groups.save(any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(post("/api/product-groups").contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"PG-001\",\"description\":\"Fresh dairy products\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(eq("Store Operator (operator)"), eq("Create product group"), eq(""),
                eq("Group = PG-001\nDescription = Fresh dairy products"), eq(""));
    }

    @Test void warehouseLinkChangeShowsActualConnectedLocations() throws Exception {
        WarehouseLocationCode before = new WarehouseLocationCode(); before.setId("WH1"); before.setCode("WH-01");
        when(locations.findById("WH1")).thenReturn(java.util.Optional.of(before));
        when(mapping.saveWarehouseLocationCode(any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(put("/api/warehouse-locations/WH1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"area\":\"WAREHOUSE\",\"code\":\"WH-01\",\"linkedStockRoom\":\"SR-02\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Connect locations"), eq("Warehouse (WH-01) ↔ Stock room (SR-02)"),
                eq("Connected = Warehouse (WH-01) ↔ Stock room (SR-02)"), eq(""));
    }

    @Test void productGroupDescriptionKeepsItsFullSupportedLength() throws Exception {
        String description = "D".repeat(255);
        when(groups.save(any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(post("/api/product-groups").contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"PG-LONG\",\"description\":\"" + description + "\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Create product group"), eq(""),
                eq("Group = PG-LONG\nDescription = " + description), eq(""));
    }

    @Test void stockRoomLinksShowBothWarehouseAndEveryMainStoreTarget() throws Exception {
        StockRoomLocationCode before = new StockRoomLocationCode(); before.setId("SR1"); before.setCode("SR-01");
        when(locations.findById("SR1")).thenReturn(java.util.Optional.of(before));
        when(mapping.saveStockRoomLocationCode(any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(put("/api/stock-room-locations/SR1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"SR-01\",\"linkedWarehouseLocations\":[\"WH-01\"],\"linkedStoreLocation\":\"GRC-01, GRC-02\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Connect locations"),
                eq("Stock room (SR-01) ↔ Warehouse (WH-01); Stock room (SR-01) ↔ Main store (GRC-01); Stock room (SR-01) ↔ Main store (GRC-02)"),
                contains("Connected = Stock room (SR-01) ↔ Warehouse (WH-01)"), eq(""));
    }

    @Test void unlinkShowsTheConnectionThatWasRemoved() throws Exception {
        MainStoreLocationCode before = new MainStoreLocationCode(); before.setId("MS1"); before.setCode("GRC-01");
        before.setStockRoomLocationCode("SR-01");
        when(locations.findById("MS1")).thenReturn(java.util.Optional.of(before));
        when(mapping.saveMainStoreLocationCode(any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(put("/api/main-store-locations/MS1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"GRC-01\",\"stockRoomLocationCode\":\"\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Disconnect locations"), eq("Main store (GRC-01) ↔ Stock room (SR-01)"),
                eq("Disconnected = Main store (GRC-01) ↔ Stock room (SR-01)"), eq(""));
    }

    @Test void replacingLinkShowsBothAddedAndRemovedConnections() throws Exception {
        WarehouseLocationCode before = new WarehouseLocationCode(); before.setId("WH1"); before.setCode("WH-01");
        before.setLinkedStockRoom("SR-01");
        when(locations.findById("WH1")).thenReturn(java.util.Optional.of(before));
        when(mapping.saveWarehouseLocationCode(any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(put("/api/warehouse-locations/WH1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"area\":\"WAREHOUSE\",\"code\":\"WH-01\",\"linkedStockRoom\":\"SR-02\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Update location connections"), eq("Warehouse (WH-01) ↔ Stock room (SR-02)"),
                eq("Connected = Warehouse (WH-01) ↔ Stock room (SR-02)\nDisconnected = Warehouse (WH-01) ↔ Stock room (SR-01)"), eq(""));
    }

    @Test void editingOtherFieldsDoesNotClaimAnUnchangedLinkWasAdded() throws Exception {
        WarehouseLocationCode before = new WarehouseLocationCode(); before.setId("WH1"); before.setCode("WH-01"); before.setLinkedStockRoom("SR-01");
        when(locations.findById("WH1")).thenReturn(java.util.Optional.of(before));
        when(mapping.saveWarehouseLocationCode(any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(put("/api/warehouse-locations/WH1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"area\":\"WAREHOUSE\",\"code\":\"WH-01\",\"linkedStockRoom\":\"SR-01\",\"remark\":\"Updated label\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Update warehouse location"), eq("Warehouse (WH-01) ↔ Stock room (SR-01)"),
                eq("Item = WH-01"), eq(""));
    }

    @Test void createdProductIncludesItsUploadedPictureStatusAndStorageArea() throws Exception {
        Product product = new Product(); product.setId("P1"); product.setNameEn("Monster Energy"); product.setStatus("ACTIVE");
        product.setImage("data:image/jpeg;base64,aW1hZ2U="); product.setStockRoomLocationCode("R1-G4-S2");
        StockOnHandDto row = new StockOnHandDto(); row.setQty(3); row.setLocationArea("STOCK_ROOM");
        when(stock.getStockOnHand(eq("P1"), isNull(), any())).thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(row)));
        when(mapping.saveProduct(any())).thenReturn(product);
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Create product"), anyString(),
                argThat(details -> details.contains("Status = ACTIVE") && details.contains("Storage area = Stock room")),
                eq("data:image/jpeg;base64,aW1hZ2U="));
    }

    @Test void categoryAndBrandShowTheirDescriptions() throws Exception {
        when(categories.save(any())).thenAnswer(call -> call.getArgument(0));
        when(brands.save(any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"CT-7\",\"description\":\"Energy drinks\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Create category"), eq(""), eq("Category = CT-7\nDescription = Energy drinks"), eq(""));
        mvc.perform(post("/api/brands").contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"BR-5\",\"description\":\"Monster\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Create brand"), eq(""), eq("Brand = BR-5\nDescription = Monster"), eq(""));
    }

    @Test void customWarehouseAndMainStoreCodesUseStoredAreas() throws Exception {
        StockMovement movement = new StockMovement(); movement.setId("MOV1"); movement.setQty(3);
        WarehouseLocationCode from = new WarehouseLocationCode(); from.setCode("TEST2-TEST2"); movement.setFromLocation(from);
        MainStoreLocationCode to = new MainStoreLocationCode(); to.setCode("BG01-PRO-DISP01-C-B01-A"); movement.setToLocation(to);
        when(stock.transfer(any())).thenReturn(movement);
        mvc.perform(post("/api/stock/transfer").contentType(MediaType.APPLICATION_JSON)
                .content("{\"productId\":\"P1\",\"fromLocationId\":\"L1\",\"toLocationId\":\"L2\",\"qty\":3}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Transfer products"),
                eq("Warehouse (TEST2-TEST2) → Main store (BG01-PRO-DISP01-C-B01-A)"), anyString(), eq(""));
    }

    @Test void userNotificationsIdentifyTheAccountAndChangedSettingsWithoutPasswords() throws Exception {
        User target = new User("jonhcena", "secret-hash", "John Cena", "WAREHOUSE_STAFF", true); target.setId(4L);
        when(userService.createUser(any())).thenReturn(new UserDto(target));
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"jonhcena\",\"password\":\"secret-initial\",\"fullName\":\"John Cena\",\"role\":\"WAREHOUSE_STAFF\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Create user"), eq(""),
                argThat(details -> details.contains("User = John Cena (jonhcena)") && details.contains("Role = WAREHOUSE STAFF") && !details.contains("secret")), eq(""));
        when(userService.resetPassword(eq(4L), any())).thenReturn(new UserDto(target));
        mvc.perform(post("/api/users/4/reset-password").contentType(MediaType.APPLICATION_JSON).content("{\"newPassword\":\"secret-new\"}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Reset Password"), eq(""),
                argThat(details -> details.contains("jonhcena") && !details.contains("Item =") && !details.contains("secret")), eq(""));
        when(users.findById(4L)).thenReturn(java.util.Optional.of(target));
        User updated = new User("jonhcena", "secret-hash", "John Updated", "WAREHOUSE_STAFF", true); updated.setId(4L); updated.setSessionTimeoutMinutes(10);
        when(userService.updateUser(eq(4L), any())).thenReturn(new UserDto(updated));
        mvc.perform(put("/api/users/4").contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"John Updated\",\"sessionTimeoutMinutes\":10}"))
                .andExpect(status().isOk());
        verify(telegram).activity(anyString(), eq("Update user"), eq(""),
                argThat(details -> details.contains("Full name: John Cena → John Updated") && details.contains("Session timeout (min): 5 → 10")), eq(""));
    }

    @Test void roleCreateUpdateDeleteEachProduceOneNamedNotification() throws Exception {
        for (String action : List.of("CREATE", "UPDATE", "DELETE")) {
            mvc.perform(post("/api/activity/roles").contentType(MediaType.APPLICATION_JSON)
                    .content("{\"action\":\"" + action + "\",\"roleId\":\"WAREHOUSE_STAFF\",\"roleName\":\"Warehouse Staff\",\"changes\":\"Warehouse: READ → MODIFY\"}"))
                    .andExpect(status().isOk());
        }
        verify(telegram).activity(eq("Store Operator (operator)"), eq("Create role"), eq(""), contains("Role = Warehouse Staff (WAREHOUSE_STAFF)"), eq(""));
        verify(telegram).activity(anyString(), eq("Update role permissions"), eq(""), contains("Warehouse: READ → MODIFY"), eq(""));
        verify(telegram).activity(anyString(), eq("Delete role"), eq(""), contains("WAREHOUSE_STAFF"), eq(""));
        verify(telegram, times(3)).activity(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test void bulkProductDeletionSendsOneAccurateSummary() throws Exception {
        when(mapping.getProductById("a")).thenReturn(new Product("a", "SKU-A", "Coffee", "Coffee"));
        when(mapping.getProductById("b")).thenReturn(new Product("b", "SKU-B", "Tea", "Tea"));
        doThrow(new IllegalArgumentException("In use")).when(mapping).deleteProduct("b");
        mvc.perform(delete("/api/admin/products/bulk").contentType(MediaType.APPLICATION_JSON)
                .content("[\"a\",\"b\",\"a\"]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deletedCount").value(1))
                .andExpect(jsonPath("$.data.failedCount").value(1))
                .andExpect(jsonPath("$.data.deleted[0].name").value("Coffee"));
        verify(mapping, times(1)).deleteProduct("a");
        verify(telegram, times(1)).productDeletionSummary(eq("Store Operator (operator)"), argThat(result ->
                result.deleted().size() == 1 && result.failed().size() == 1
                && result.deleted().get(0).name().equals("Coffee") && result.failed().get(0).name().equals("Tea")));
        verifyNoMoreInteractions(telegram);
    }

    @Test void invalidBulkProductIdsDoNotDeleteOrNotify() throws Exception {
        mvc.perform(delete("/api/admin/products/bulk").contentType(MediaType.APPLICATION_JSON).content("[\"a\",null]"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(mapping, telegram);
    }
}
