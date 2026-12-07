package com.proxy.pay.controllers;


import com.proxy.pay.models.RechargeRequestDTO;
import com.proxy.pay.models.RechargeResponseDto;
import com.proxy.pay.services.impl.ClientRechargeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/recharge")
@RequiredArgsConstructor
public class ClientRechargeController {

    private final ClientRechargeService clientService;

    @PostMapping
    public ResponseEntity<RechargeResponseDto> recharge(@Valid @RequestBody RechargeRequestDTO request) {
        try {
            RechargeResponseDto response = clientService.processRecharge(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            RechargeResponseDto error = new RechargeResponseDto();
            error.setSuccess(false);
            error.setMessage(e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            RechargeResponseDto error = new RechargeResponseDto();
            error.setSuccess(false);
            error.setMessage("Internal error: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
}