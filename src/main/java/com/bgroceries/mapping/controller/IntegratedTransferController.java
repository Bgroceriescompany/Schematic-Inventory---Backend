package com.bgroceries.mapping.controller;

import com.bgroceries.mapping.entity.TransferOrder;
import com.bgroceries.mapping.service.TransferService;
import com.bgroceries.mapping.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transfers")
@CrossOrigin(origins = "*")
public class IntegratedTransferController {

    @Autowired
    private TransferService transferService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TransferOrder>>> getAllTransferOrders() {
        List<TransferOrder> transfers = transferService.getAllTransferOrders();
        return ResponseEntity.ok(ApiResponse.success(transfers));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransferOrder>> getTransferOrderById(@PathVariable String id) {
        return transferService.getTransferOrderById(id)
            .map(transfer -> ResponseEntity.ok(ApiResponse.success(transfer)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<TransferOrder>>> getByStatus(@PathVariable String status) {
        List<TransferOrder> transfers = transferService.getTransferOrdersByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(transfers));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TransferOrder>> createTransferOrder(@RequestBody TransferOrder transferOrder) {
        TransferOrder created = transferService.createTransferOrder(transferOrder);
        return ResponseEntity.ok(ApiResponse.success(created, "Transfer order created successfully"));
    }

    @PostMapping("/{id}/ship")
    public ResponseEntity<ApiResponse<TransferOrder>> shipTransfer(
        @PathVariable String id, @RequestParam String shippedBy) {
        TransferOrder shipped = transferService.shipTransfer(id, shippedBy);
        return ResponseEntity.ok(ApiResponse.success(shipped, "Transfer shipped and stock deducted"));
    }

    @PostMapping("/{id}/receive")
    public ResponseEntity<ApiResponse<TransferOrder>> receiveTransfer(
        @PathVariable String id, @RequestParam String receivedBy) {
        TransferOrder received = transferService.receiveTransfer(id, receivedBy);
        return ResponseEntity.ok(ApiResponse.success(received, "Transfer received and stock updated"));
    }
}
