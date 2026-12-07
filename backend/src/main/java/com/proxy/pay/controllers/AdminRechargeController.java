package com.proxy.pay.controllers;



import com.proxy.pay.models.TicketPurchaseRequestDto;
import com.proxy.pay.services.impl.AdminRechargeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/admin/recharge")
@RequiredArgsConstructor
public class AdminRechargeController {

    private final AdminRechargeService adminService;

    @PostMapping("/purchase")
    public ResponseEntity<?> purchaseTickets(@Valid @RequestBody TicketPurchaseRequestDto request) {
        try {
            adminService.purchaseTickets(request);
            return ResponseEntity.ok("Purchase successful");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}