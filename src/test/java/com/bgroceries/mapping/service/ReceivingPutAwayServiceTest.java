package com.bgroceries.mapping.service;

import com.bgroceries.mapping.dto.*;
import com.bgroceries.mapping.entity.*;
import com.bgroceries.mapping.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReceivingPutAwayServiceTest {

    @Mock
    private StockMovementService stockMovementService;

    @Mock
    private StockOnHandRepository stockOnHandRepository;

    @Mock
    private LocationCodeRepository locationCodeRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PlanogramAssignmentRepository planogramAssignmentRepository;

    @InjectMocks
    private ReceivingPutAwayService receivingPutAwayService;

    private LocationCode stagingLoc;
    private Product chilledYogurt;

    @BeforeEach
    void setUp() {
        stagingLoc = LocationCode.create();
        stagingLoc.setId("loc-staging-rcv");
        stagingLoc.setCode("RECEIVING-STAGE");
        stagingLoc.setArea("WAREHOUSE");

        chilledYogurt = new Product();
        chilledYogurt.setId("prod-yogurt");
        chilledYogurt.setSku("YOG-01");
        chilledYogurt.setNameEn("Greek Yogurt 500g");
        chilledYogurt.setTemperatureClass("CHILLED");
        chilledYogurt.setStockRoomLocationCode("WH-CHILL-01");
    }

    @Test
    void testReceiveIntoStagingCallsStockMovementService() {
        when(locationCodeRepository.findById("loc-staging-rcv")).thenReturn(Optional.of(stagingLoc));

        StockMovement mockMovement = new StockMovement();
        mockMovement.setId("mv-rcv-1");
        mockMovement.setProduct(chilledYogurt);
        mockMovement.setToLocation(stagingLoc);
        mockMovement.setQty(50);
        mockMovement.setType("RECEIVE");

        when(stockMovementService.receive(any(ReceiveStockRequest.class))).thenReturn(mockMovement);

        ReceiveStagingRequest req = new ReceiveStagingRequest();
        req.setProductId("prod-yogurt");
        req.setQty(50);
        req.setBatchNo("BATCH-YOG-2026");
        req.setExpiryDate("2026-11-01");

        StockMovementDto result = receivingPutAwayService.receiveIntoStaging(req);

        assertNotNull(result);
        assertEquals(50, result.getQty());
        assertEquals("RECEIVE", result.getType());
        verify(stockMovementService).receive(argThat(r ->
                "loc-staging-rcv".equals(r.getLocationId()) &&
                "prod-yogurt".equals(r.getProductId()) &&
                r.getQty() == 50
        ));
    }

    @Test
    void testPutAwaySuggestionsRanksChilledLocations() {
        when(productRepository.findById("prod-yogurt")).thenReturn(Optional.of(chilledYogurt));
        when(locationCodeRepository.findById("loc-staging-rcv")).thenReturn(Optional.of(stagingLoc));

        LocationCode chilledLoc1 = LocationCode.create();
        chilledLoc1.setId("loc-chill-1");
        chilledLoc1.setCode("WH-CHILL-01");
        chilledLoc1.setArea("WAREHOUSE");
        chilledLoc1.setTemperatureClass("CHILLED");

        LocationCode ambientLoc = LocationCode.create();
        ambientLoc.setId("loc-amb-1");
        ambientLoc.setCode("WH-AMB-01");
        ambientLoc.setArea("WAREHOUSE");
        ambientLoc.setTemperatureClass("AMBIENT");

        when(locationCodeRepository.findByAreaOrderByCodeAsc("WAREHOUSE")).thenReturn(Arrays.asList(chilledLoc1, ambientLoc));
        when(stockOnHandRepository.findByLocationIds(anyList())).thenReturn(Collections.emptyList());

        PutAwaySuggestionDto dto = receivingPutAwayService.getPutAwaySuggestions("prod-yogurt", "BATCH-YOG-2026");

        assertNotNull(dto);
        assertEquals("CHILLED", dto.getTemperatureClass());
        // Only chilled location should be suggested, not ambient
        assertEquals(1, dto.getSuggestions().size());
        assertEquals("WH-CHILL-01", dto.getSuggestions().get(0).getCode());
        assertFalse(dto.getSuggestions().get(0).isLinked());
    }
}
