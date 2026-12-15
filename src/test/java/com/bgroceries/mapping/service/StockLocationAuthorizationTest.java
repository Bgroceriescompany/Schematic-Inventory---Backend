package com.bgroceries.mapping.service;

import com.bgroceries.mapping.config.GlobalExceptionHandler;
import com.bgroceries.mapping.controller.StockController;
import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.context.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StockLocationAuthorizationTest {
    @Configuration @EnableMethodSecurity
    static class Config {
        @Bean LocationCodeRepository locations() { return mock(LocationCodeRepository.class); }
        @Bean ProductRepository products() { return mock(ProductRepository.class); }
        @Bean StockOnHandRepository balances() { return mock(StockOnHandRepository.class); }
        @Bean StockMovementRepository movements() { return mock(StockMovementRepository.class); }
        @Bean IssueRequestRepository issues() { return mock(IssueRequestRepository.class); }
        @Bean TransferOrderRepository transfers() { return mock(TransferOrderRepository.class); }
        @Bean ReceivingDocumentRepository receipts() { return mock(ReceivingDocumentRepository.class); }
        @Bean CountLineRepository counts() { return mock(CountLineRepository.class); }
        @Bean PurchaseOrderRepository purchases() { return mock(PurchaseOrderRepository.class); }
        @Bean StockDocumentAccess stockDocumentAccess(StockLocationAccess a, IssueRequestRepository i, TransferOrderRepository t, ReceivingDocumentRepository r, CountLineRepository c) {
            return new StockDocumentAccess(a, i, t, r, c);
        }
        @Bean IssueService issueService() { return new IssueService(); }
        @Bean TransferService transferService() { return new TransferService(); }
        @Bean ReceivingService receivingService() { return new ReceivingService(); }
        @Bean StockLocationAccess stockLocationAccess(LocationCodeRepository l) { return new StockLocationAccess(l); }
        @Bean StockMovementService stock(StockOnHandRepository b, StockMovementRepository m, ProductRepository p, LocationCodeRepository l) {
            return new StockMovementService(b, m, p, l);
        }
    }
    AnnotationConfigApplicationContext context;
    StockMovementService service;
    ProductRepository products;
    StockOnHandRepository balances;
    StockMovementRepository movements;
    final Map<String, StockOnHand> stock = new HashMap<>();

    @BeforeEach void setup() {
        context = new AnnotationConfigApplicationContext(Config.class);
        service = context.getBean(StockMovementService.class);
        var locations = context.getBean(LocationCodeRepository.class);
        products = context.getBean(ProductRepository.class);
        balances = context.getBean(StockOnHandRepository.class);
        movements = context.getBean(StockMovementRepository.class);
        var product = new Product("p", "SKU", "Product", "Product");
        when(products.findForUpdateById("p")).thenReturn(Optional.of(product));
        when(products.findById("p")).thenReturn(Optional.of(product));
        when(movements.save(any())).thenAnswer(i -> i.getArgument(0));
        for (String area : List.of("STORE", "STOCK_ROOM", "WAREHOUSE", "RECEIVING")) {
            var location = LocationCode.create("RECEIVING".equals(area) ? "STOCK_ROOM" : area); location.setId(area); location.setCode("RECEIVING".equals(area) ? "BG01-SR-RCV-A-B01-A" : area); location.setStatus("ACTIVE");
            when(locations.findById(area)).thenReturn(Optional.of(location));
            var balance = new StockOnHand("b-" + area, product, location, null, null, 10);
            stock.put(area, balance);
            when(balances.findForUpdateByProductAndLocationAndBatch("p", area, null)).thenReturn(Optional.of(balance));
        }
    }
    @AfterEach void cleanup() { SecurityContextHolder.clearContext(); context.close(); }
    void login(String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("worker", null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }
    DamageStockRequest request(String area) {
        var req = new DamageStockRequest(); req.setProductId("p"); req.setLocationId(area); req.setQty(3);
        req.setUserId("admin"); // A forged body user cannot change authorization.
        return req;
    }
    @ParameterizedTest @CsvSource({
        "STOCK_CONTROLLER,RECEIVING,true", "WAREHOUSE_STAFF,RECEIVING,true", "UNKNOWN,RECEIVING,false",
        "STOCK_CONTROLLER,STORE,true", "STOCK_CONTROLLER,STOCK_ROOM,true", "STOCK_CONTROLLER,WAREHOUSE,false",
        "WAREHOUSE_STAFF,STORE,false", "WAREHOUSE_STAFF,STOCK_ROOM,false", "WAREHOUSE_STAFF,WAREHOUSE,true",
        "ADMIN,WAREHOUSE,true", "PURCHASE_SUPERVISOR,STORE,false", "UNKNOWN,STORE,false"
    })
    void deductionMatrix(String role, String area, boolean allowed) {
        login(role);
        if (allowed) {
            assertEquals("ISSUE", service.deduct(request(area)).getType());
            assertEquals(7, stock.get(area).getQty());
            stock.forEach((key, value) -> { if (!key.equals(area)) assertEquals(10, value.getQty()); });
        } else {
            assertThrows(AccessDeniedException.class, () -> service.deduct(request(area)));
            verifyNoInteractions(balances, movements, products);
            stock.values().forEach(b -> assertEquals(10, b.getQty()));
        }
    }
    @Test void alternativeMutationsCannotBypassWarehouseBoundary() {
        login("WAREHOUSE_STAFF");
        assertThrows(AccessDeniedException.class, () -> service.damage(request("STORE")));
        var adjust = new AdjustStockRequest(); adjust.setLocationId("STORE");
        assertThrows(AccessDeniedException.class, () -> service.adjust(adjust));
        var receive = new ReceiveStockRequest(); receive.setLocationId("STORE");
        assertThrows(AccessDeniedException.class, () -> service.receive(receive));
        var transfer = new TransferStockRequest(); transfer.setFromLocationId("WAREHOUSE"); transfer.setToLocationId("STORE");
        assertThrows(AccessDeniedException.class, () -> service.transfer(transfer));
        var own = new TransferStockRequest(); own.setFromLocationId("WAREHOUSE"); own.setToLocationId("WAREHOUSE");
        assertThrows(AccessDeniedException.class, () -> service.transferBatch(List.of(own, transfer)));
        var putaway = new PutAwayStockRequest(); putaway.setFromLocationId("STORE"); putaway.setToLocationId("WAREHOUSE");
        assertThrows(AccessDeniedException.class, () -> service.putAway(putaway));
        verifyNoInteractions(balances, movements, products);
    }
    @Test void anonymousAndUnknownLocationsFailClosed() {
        assertThrows(AccessDeniedException.class, () -> service.deduct(request("STORE")));
        login("WAREHOUSE_STAFF");
        assertThrows(AccessDeniedException.class, () -> service.deduct(request("missing")));
        verifyNoInteractions(balances, movements, products);
    }
    @ParameterizedTest @CsvSource({"WAREHOUSE_STAFF,RECEIVING,WAREHOUSE", "WAREHOUSE_STAFF,WAREHOUSE,STOCK_ROOM",
        "STOCK_CONTROLLER,WAREHOUSE,STOCK_ROOM", "STOCK_CONTROLLER,STOCK_ROOM,STORE"})
    void allowedTransfersMoveStock(String role, String from, String to) {
        login(role);
        var product = stock.get("WAREHOUSE").getProduct();
        var receiving = LocationCode.create("STOCK_ROOM");
        receiving.setId("RECEIVING"); receiving.setCode("RECEIVING-STAGE"); receiving.setStatus("ACTIVE");
        when(context.getBean(LocationCodeRepository.class).findById("RECEIVING")).thenReturn(Optional.of(receiving));
        stock.put("RECEIVING", new StockOnHand("b-rcv", product, receiving, null, null, 10));
        when(balances.findForUpdateByProductAndLocation("p", from)).thenReturn(List.of(stock.get(from)));
        var req = new TransferStockRequest(); req.setProductId("p"); req.setFromLocationId(from); req.setToLocationId(to); req.setQty(3);
        assertNotNull(service.transfer(req));
        assertEquals(7, stock.get(from).getQty());
        assertEquals(13, stock.get(to).getQty());
        stock.forEach((area, balance) -> { if (!area.equals(from) && !area.equals(to)) assertEquals(10, balance.getQty()); });
    }
    @ParameterizedTest @CsvSource({
        "ADMIN,RECEIVING,WAREHOUSE,true", "ADMIN,WAREHOUSE,STOCK_ROOM,true", "ADMIN,STOCK_ROOM,STORE,true",
        "ADMIN,WAREHOUSE,STORE,true", "ADMIN,STORE,WAREHOUSE,true", "ADMIN,WAREHOUSE,WAREHOUSE,true",
        "ADMIN,STORE,STOCK_ROOM,true", "ADMIN,STOCK_ROOM,RECEIVING,true",
        "WAREHOUSE_STAFF,RECEIVING,WAREHOUSE,true", "WAREHOUSE_STAFF,WAREHOUSE,STOCK_ROOM,true", "WAREHOUSE_STAFF,STOCK_ROOM,STORE,false",
        "WAREHOUSE_STAFF,WAREHOUSE,STORE,false", "WAREHOUSE_STAFF,STOCK_ROOM,WAREHOUSE,false", "WAREHOUSE_STAFF,WAREHOUSE,RECEIVING,false",
        "WAREHOUSE_STAFF,RECEIVING,STOCK_ROOM,false", "WAREHOUSE_STAFF,WAREHOUSE,WAREHOUSE,false", "WAREHOUSE_STAFF,STORE,WAREHOUSE,false",
        "STOCK_CONTROLLER,WAREHOUSE,STOCK_ROOM,true", "STOCK_CONTROLLER,STOCK_ROOM,STORE,true",
        "STOCK_CONTROLLER,RECEIVING,WAREHOUSE,false", "STOCK_CONTROLLER,WAREHOUSE,STORE,false",
        "STOCK_CONTROLLER,STORE,STOCK_ROOM,false", "STOCK_CONTROLLER,STOCK_ROOM,WAREHOUSE,false",
        "STOCK_CONTROLLER,WAREHOUSE,WAREHOUSE,false", "STOCK_CONTROLLER,STORE,WAREHOUSE,false"
    })
    void roleTransferRoutes(String role, String from, String to, boolean allowed) {
        login(role);
        var receiving = LocationCode.create("STOCK_ROOM");
        receiving.setId("loc-staging-rcv"); receiving.setCode("RECEIVING-STAGE");
        when(context.getBean(LocationCodeRepository.class).findById("RECEIVING")).thenReturn(Optional.of(receiving));
        var access = context.getBean(StockLocationAccess.class);
        assertEquals(allowed, access.canTransfer(from, to));
        var req = new TransferStockRequest(); req.setFromLocationId(from); req.setToLocationId(to);
        assertEquals(allowed, access.canTransferBatch(List.of(req)));
        var doc = new TransferOrder(); doc.setFromLocation(from.equals("RECEIVING") ? receiving : stock.get(from).getLocation());
        doc.setToLocation(to.equals("RECEIVING") ? receiving : stock.get(to).getLocation());
        when(context.getBean(LocationCodeRepository.class).findById("loc-staging-rcv")).thenReturn(Optional.of(receiving));
        when(context.getBean(TransferOrderRepository.class).findById("route")).thenReturn(Optional.of(doc));
        assertEquals(allowed, context.getBean(StockDocumentAccess.class).canTransfer("route"));
        if (!allowed) assertThrows(AccessDeniedException.class, () -> service.transfer(req));
        if (!allowed) {
            var valid = new TransferStockRequest(); valid.setFromLocationId("WAREHOUSE"); valid.setToLocationId("STOCK_ROOM");
            assertThrows(AccessDeniedException.class, () -> service.transferBatch(List.of(valid, req)));
        }
        verifyNoInteractions(balances, movements, products);
    }
    @Test void legacyDocumentPostingCannotBypassLocationScope() {
        login("WAREHOUSE_STAFF");
        var store = stock.get("STORE").getLocation();
        var warehouse = stock.get("WAREHOUSE").getLocation();
        var issue = new IssueRequest(); issue.setFromLocation(store);
        when(context.getBean(IssueRequestRepository.class).findById("issue")).thenReturn(Optional.of(issue));
        assertThrows(AccessDeniedException.class, () -> context.getBean(IssueService.class).issueProducts("issue", "admin"));
        var transfer = new TransferOrder(); transfer.setFromLocation(warehouse); transfer.setToLocation(store);
        when(context.getBean(TransferOrderRepository.class).findById("transfer")).thenReturn(Optional.of(transfer));
        var transfers = context.getBean(TransferService.class);
        assertThrows(AccessDeniedException.class, () -> transfers.shipTransfer("transfer", "admin"));
        assertThrows(AccessDeniedException.class, () -> transfers.receiveTransfer("transfer", "admin"));
        var receipt = new ReceivingDocument();
        var line = new ReceivingLine(); line.setLocation(store); receipt.setLines(List.of(line));
        when(context.getBean(ReceivingDocumentRepository.class).findById("receipt")).thenReturn(Optional.of(receipt));
        assertThrows(AccessDeniedException.class, () -> context.getBean(ReceivingService.class).postReceivingDocument("receipt", "admin"));
        var count = new CountLine(); count.setLocation(store);
        when(context.getBean(CountLineRepository.class).findBySessionId("count")).thenReturn(List.of(count));
        assertFalse(context.getBean(StockDocumentAccess.class).canApproveCount("count"));
        assertFalse(context.getBean(StockLocationAccess.class).canManageArea("STORE"));
        assertThrows(AccessDeniedException.class, () -> service.evacuateDeletedLocation(store));
        verifyNoInteractions(balances, movements, products);
    }
    @Test void bothHttpAliasesReturnForbiddenWithoutChangingStock() throws Exception {
        login("WAREHOUSE_STAFF");
        var mvc = MockMvcBuilders.standaloneSetup(new StockController(service)).setControllerAdvice(new GlobalExceptionHandler()).build();
        for (String path : List.of("/api/stock/deduct", "/api/admin/stock/deduct", "/api/stock/damage")) {
            mvc.perform(post(path).contentType("application/json").content("{\"productId\":\"p\",\"locationId\":\"STORE\",\"qty\":3,\"userId\":\"admin\",\"area\":\"WAREHOUSE\"}"))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(balances, movements, products);
    }

    @Test void batchDeductionEnforcesSourcePermissionBeforeWrites() {
        login("WAREHOUSE_STAFF");
        var forbidden = request("STORE"); forbidden.setRefDoc("DED-PERMISSION");
        assertThrows(org.springframework.security.access.AccessDeniedException.class, () -> service.deductBatch(List.of(forbidden), false));
        verify(movements, never()).save(any());
    }
}
