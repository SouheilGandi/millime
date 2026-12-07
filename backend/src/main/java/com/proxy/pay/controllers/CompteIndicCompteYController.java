package com.proxy.pay.controllers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.proxy.pay.repositories.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proxy.pay.entities.CompteIndicCompteYEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.models.CompteIndicCompteYModel;
import com.proxy.pay.services.CompteIndicCompteYService;
import com.proxy.pay.services.WalletService;

@RestController
@CrossOrigin
@RequestMapping(value = "/indicCompteY", produces = MediaType.APPLICATION_JSON_VALUE)
public class CompteIndicCompteYController extends BaseController<CompteIndicCompteYEntity,
        CompteIndicCompteYModel, Long>{

    @Autowired
    private CompteIndicCompteYService indicCompteYService;

    @Autowired
    private WalletRepository walletService;

    /**
     * Get compte indic compte Y by phone number
     */
    @GetMapping("/by-phone")
    public ResponseEntity<List<CompteIndicCompteYEntity>> getByPhoneNumber(@RequestParam String phoneNumber) {
        try {
            List<CompteIndicCompteYEntity> indicCompteYs = indicCompteYService.findByPhoneNumber(phoneNumber);

            if (indicCompteYs.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body(indicCompteYs);
            }

            return ResponseEntity.ok(indicCompteYs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * Get compte indic compte Y by phone number with statistics
     */


    /**
     * Get compte indic compte Y by wallet ID
     */
    @GetMapping("/by-wallet/{walletId}")
    public ResponseEntity<List<CompteIndicCompteYEntity>> getByWalletId(@PathVariable Long walletId) {
        try {
            // In a real scenario, you would fetch the wallet first
            // For now, let's assume we can get it from a service
            // WalletEntity wallet = walletService.findById(walletId);
            // List<CompteIndicCompteYEntity> indicCompteYs = indicCompteYService.findByWallet(wallet);

            // Temporary implementation
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(null);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * Get compte indic compte Y with pagination
     */
    @GetMapping("/all-paginated")
    public ResponseEntity<Page<CompteIndicCompteYEntity>> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "compteIndicCompteDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        try {
            Pageable pageable;
            if ("desc".equalsIgnoreCase(direction)) {
                pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
            } else {
                pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
            }

            Page<CompteIndicCompteYEntity> result = indicCompteYService.getAllPaginated(pageable);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * Search compte indic compte Y by criteria
     */
    @GetMapping("/search")
    public ResponseEntity<List<CompteIndicCompteYEntity>> searchByCriteria(
            @RequestParam(required = false) String infoLibre,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long indicCompteId) {

        try {
            List<CompteIndicCompteYEntity> result = indicCompteYService.searchByCriteria(infoLibre, startDate, endDate, indicCompteId);

            if (result.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body(result);
            }

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * Get total value for a phone number
     */
    @GetMapping("/total-value-by-phone")
    public ResponseEntity<BigDecimal> getTotalValueByPhone(@RequestParam String phoneNumber) {
        try {
            // First, find the wallet
            WalletEntity wallet = walletService.findFirstByWalletNoTelGestion(phoneNumber);
            if (wallet == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(BigDecimal.ZERO);
            }

            BigDecimal totalValue = indicCompteYService.getTotalValueByWallet(wallet);
            return ResponseEntity.ok(totalValue);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BigDecimal.ZERO);
        }
    }

    /**
     * Get count by phone number
     */
    @GetMapping("/count-by-phone")
    public ResponseEntity<Long> getCountByPhone(@RequestParam String phoneNumber) {
        try {
            List<CompteIndicCompteYEntity> entities = indicCompteYService.findByPhoneNumber(phoneNumber);
            return ResponseEntity.ok((long) entities.size());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(0L);
        }
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<List<CompteIndicCompteYEntity>> getOne(@PathVariable String name) {
        List<CompteIndicCompteYEntity> indicCompteYs = indicCompteYService.getAll();
        return ResponseEntity.status(HttpStatus.OK).body(indicCompteYs);
    }

    /**
     * Summary for the profile -> Indicateurs de compte table.
     *
     * Returns exactly two rows (Solde, Sortie). For each row the client receives
     * plafond (ceiling) and solde (current usage). "Possible" = plafond - solde
     * is computed by the client.
     *
     * Plafond/Solde sources (from x_indic_compte codes):
     *   Solde  row  -> plafond = SOLDE_MAX value,  solde = SOLDE_CLI value
     *   Sortie row  -> plafond = SORTIE_MAX value, solde = SORTIE_CLI value
     */
    @GetMapping({"/summary/{telgestion}", "/summary/{telgestion}/"})
    public ResponseEntity<List<Map<String, Object>>> getSummaryByPhone(
            @PathVariable String telgestion) {

        WalletEntity wallet = walletService.findFirstByWalletNoTelGestion(telgestion);
        if (wallet == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>());
        }

        List<CompteIndicCompteYEntity> all = indicCompteYService.findByWallet(wallet);

        // Index value by indicator code for O(1) lookup
        Map<String, BigDecimal> valueByCode = new LinkedHashMap<>();
        for (CompteIndicCompteYEntity e : all) {
            if (e.getIndicCompte() == null || e.getIndicCompte().getIndicCompteCode() == null) {
                continue;
            }
            valueByCode.put(
                e.getIndicCompte().getIndicCompteCode(),
                e.getCompteIndicCompteValeur() != null
                    ? e.getCompteIndicCompteValeur()
                    : BigDecimal.ZERO
            );
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(buildRow("SOLDE",
                valueByCode.getOrDefault("SOLDE_MAX", BigDecimal.ZERO),
                valueByCode.getOrDefault("SOLDE_CLI", BigDecimal.ZERO)));
        rows.add(buildRow("SORTIE",
                valueByCode.getOrDefault("SORTIE_MAX", BigDecimal.ZERO),
                valueByCode.getOrDefault("SORTIE_CLI", BigDecimal.ZERO)));

        return ResponseEntity.ok(rows);
    }

    private static Map<String, Object> buildRow(String code,
                                                BigDecimal plafond, BigDecimal solde) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("code",    code);
        row.put("plafond", plafond);
        row.put("solde",   solde);
        return row;
    }
}