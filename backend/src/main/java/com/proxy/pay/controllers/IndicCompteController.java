package com.proxy.pay.controllers;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proxy.pay.entities.IndicCompteEntity;

import com.proxy.pay.models.IndicCompteModel;

import com.proxy.pay.services.IndicCompteService;

 
@RestController
@CrossOrigin

@RequestMapping(value = "/indicCompte", produces = MediaType.APPLICATION_JSON_VALUE)
public class IndicCompteController extends BaseController<IndicCompteEntity, IndicCompteModel, Long>{
    @Autowired
    private IndicCompteService indicCompteService;


    @GetMapping("/name/{name}")
    public ResponseEntity<?> getByName(@PathVariable String name) {
        try {
            // First, try to get by exact code
            List<IndicCompteEntity> allIndicators = indicCompteService.getAll();
            List<IndicCompteEntity> filtered = allIndicators.stream()
                    .filter(i -> i.getIndicCompteCode().equalsIgnoreCase(name) ||
                            i.getIndicCompteDsg().toLowerCase().contains(name.toLowerCase()))
                    .collect(Collectors.toList());

            if (filtered.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("No indicator found with name/code: " + name);
            }

            return ResponseEntity.ok(filtered);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error searching for indicator: " + e.getMessage());
        }
    }


        @GetMapping("/masters")
        public ResponseEntity<List<IndicCompteEntity>> getMasterIndicators() {
            try {
                List<IndicCompteEntity> masters = indicCompteService.getMasterIndicators();
                return ResponseEntity.ok(masters);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(null);
            }
        }

        /**
         * Get DETAIL indicators for a specific master
         * GET /indicCompte/{masterId}/details
         */
        @GetMapping("/{masterId}/details")
        public ResponseEntity<List<IndicCompteEntity>> getDetailIndicators(
                @PathVariable Long masterId) {
            try {
                List<IndicCompteEntity> details = indicCompteService.getDetailIndicators(masterId);
                return ResponseEntity.ok(details);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(null);
            }
        }

        /**
         * Create a DETAIL indicator linked to a MASTER
         * POST /indicCompte/{masterId}/details
         */
        @PostMapping("/{masterId}/details")
        public ResponseEntity<?> createDetailIndicator(
                @PathVariable Long masterId,
                @RequestBody IndicCompteEntity detailIndicator) {
            try {
                IndicCompteEntity created = indicCompteService.createDetailIndicator(detailIndicator, masterId);
                return ResponseEntity.status(HttpStatus.CREATED).body(created);
            } catch (Exception e) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("timestamp", LocalDateTime.now());
                errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
                errorResponse.put("error", "Bad Request");
                errorResponse.put("message", e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
        }

        /**
         * Get indicator hierarchy
         * GET /indicCompte/{id}/hierarchy
         */
        @GetMapping("/{id}/hierarchy")
        public ResponseEntity<?> getIndicatorHierarchy(@PathVariable Long id) {
            try {
                // Get the indicator
                IndicCompteEntity indicator = indicCompteService.getOne(id);

                if (indicator.isMaster()) {
                    // If it's a master, get all its details
                    List<IndicCompteEntity> details = indicCompteService.getDetailIndicators(id);

                    // Create response
                    Map<String, Object> response = new HashMap<>();
                    response.put("type", "MASTER_WITH_DETAILS");
                    response.put("master", indicator);
                    response.put("details", details);

                    // Add hierarchy info
                    Map<String, Object> hierarchyInfo = new HashMap<>();
                    hierarchyInfo.put("totalDetails", details.size());
                    hierarchyInfo.put("activeDetails", details.stream()
                            .filter(d -> !d.getDeleted()).count());
                    hierarchyInfo.put("deletedDetails", details.stream()
                            .filter(d -> d.getDeleted()).count());

                    response.put("hierarchyInfo", hierarchyInfo);

                    return ResponseEntity.ok(response);

                } else {
                    // If it's a detail, get its master
                    IndicCompteEntity master = indicator.getMasterIndicator();
                    List<IndicCompteEntity> siblings = indicCompteService.getDetailIndicators(
                                    master.getIndicCompteId()).stream()
                            .filter(d -> !d.getIndicCompteId().equals(id))
                            .collect(Collectors.toList());

                    // Create response
                    Map<String, Object> response = new HashMap<>();
                    response.put("type", "DETAIL_WITH_MASTER");
                    response.put("detail", indicator);
                    response.put("master", master);
                    response.put("siblingDetails", siblings);

                    return ResponseEntity.ok(response);
                }

            } catch (Exception e) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("timestamp", LocalDateTime.now());
                errorResponse.put("status", HttpStatus.NOT_FOUND.value());
                errorResponse.put("error", "Not Found");
                errorResponse.put("message", "Indicator not found with id: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
        }

        /**
         * Search masters by code or designation
         * GET /indicCompte/masters/search?q=searchTerm
         */
        @GetMapping("/masters/search")
        public ResponseEntity<List<IndicCompteEntity>> searchMasters(
                @RequestParam String q) {
            try {
                List<IndicCompteEntity> allMasters = indicCompteService.getMasterIndicators();
                List<IndicCompteEntity> filtered = allMasters.stream()
                        .filter(m -> m.getIndicCompteCode().toLowerCase().contains(q.toLowerCase()) ||
                                m.getIndicCompteDsg().toLowerCase().contains(q.toLowerCase()))
                        .collect(Collectors.toList());
                return ResponseEntity.ok(filtered);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(null);
            }
        }

        /**
         * Check if indicator can be deleted
         * GET /indicCompte/{id}/can-delete
         */
        @GetMapping("/{id}/can-delete")
        public ResponseEntity<?> canDeleteIndicator(@PathVariable Long id) {
            try {
                Map<String, Object> result = indicCompteService.checkDeletionPossibility(id);
                return ResponseEntity.ok(result);
            } catch (Exception e) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("timestamp", LocalDateTime.now());
                errorResponse.put("status", HttpStatus.NOT_FOUND.value());
                errorResponse.put("error", "Not Found");
                errorResponse.put("message", e.getMessage());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
        }

        /**
         * Get indicators by type (M/D)
         * GET /indicCompte/type/{type}
         */
        @GetMapping("/type/{type}")
        public ResponseEntity<List<IndicCompteEntity>> getIndicatorsByType(
                @PathVariable Character type) {
            try {
                if (type != 'M' && type != 'D') {
                    return ResponseEntity.badRequest().body(null);
                }

                List<IndicCompteEntity> indicators = indicCompteService.findByIndicCompteBoolMaitreDetail(type);
                return ResponseEntity.ok(indicators);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(null);
            }
        }

        /**
         * Restore a logically deleted indicator
         * PUT /indicCompte/{id}/restore
         */
        @PutMapping("/{id}/restore")
        public ResponseEntity<?> restoreIndicator(@PathVariable Long id) {
            try {
                boolean restored = indicCompteService.restoreIndicator(id);
                Map<String, Object> response = new HashMap<>();
                response.put("success", restored);
                response.put("message", "Indicator restored successfully");
                response.put("id", id);
                return ResponseEntity.ok(response);
            } catch (Exception e) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("timestamp", LocalDateTime.now());
                errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
                errorResponse.put("error", "Bad Request");
                errorResponse.put("message", e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
        }

        /**
         * Get deleted indicators
         * GET /indicCompte/deleted
         */
        @GetMapping("/deleted")
        public ResponseEntity<List<IndicCompteEntity>> getDeletedIndicators() {
            try {
                List<IndicCompteEntity> deleted = indicCompteService.getDeletedIndicators();
                return ResponseEntity.ok(deleted);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(null);
            }
        }

        /**
         * Get indicator by name (existing endpoint but needs fixing)
         * GET /indicCompte/name/{name}
         */


        /**
         * Get paginated indicators
         * GET /indicCompte/pagination?page=0&size=10
         */
        @GetMapping("/paginated")

        public ResponseEntity<Page<IndicCompteEntity>> getPagination(
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size) {
            try {
                // Create Pageable object
                org.springframework.data.domain.Pageable pageable =
                        org.springframework.data.domain.PageRequest.of(page, size);

                // Get paginated results
                org.springframework.data.domain.Page<IndicCompteEntity> result =
                        indicCompteService.getAll(pageable);

                return ResponseEntity.ok(result);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(null);
            }
        }

        /**
         * Bulk delete indicators
         * DELETE /indicCompte/
         */
        @DeleteMapping("/")
        public ResponseEntity<?> deleteIndicatorsByIds(@RequestBody Long[] ids) {
            try {
                boolean deleted = indicCompteService.deleteIDS(ids);
                Map<String, Object> response = new HashMap<>();
                response.put("success", deleted);
                response.put("message", "Indicators deleted successfully");
                response.put("count", ids.length);
                return ResponseEntity.ok(response);
            } catch (Exception e) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("timestamp", LocalDateTime.now());
                errorResponse.put("status", HttpStatus.BAD_REQUEST.value());
                errorResponse.put("error", "Bad Request");
                errorResponse.put("message", e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
        }
    }
    
