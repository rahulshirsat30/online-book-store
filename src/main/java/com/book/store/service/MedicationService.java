package com.book.store.service;

import com.book.store.dto.*;
import com.book.store.exception.*;
import com.book.store.reader.MedicationReader;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.book.store.constants.ModalityConstants.*;

/**
 * Service class for managing medication-related operations including
 * treatment orders, diet orders, and medication retrieval for both
 * home and facility settings.
 *
 * @author Online Book Store Team
 * @version 1.0
 */
@Slf4j
@Service
public class MedicationService {

    private static final List<String> ALLOWED_MODALITIES = List.of(
            HOME_HEMODIALYSIS,
            IN_CENTER_HEMODIALYSIS,
            IN_CENTER_HEMODIAFILTRATION,
            PERITONEAL_DIALYSIS
    );

    private static final int MAX_DATE_RANGE_DAYS = 180;
    private static final int MIN_DATE_RANGE_DAYS = 0;

    private final MedicationReader medicationReader;
    private final ObjectMapper objectMapper;

    public MedicationService(MedicationReader medicationReader, ObjectMapper objectMapper) {
        this.medicationReader = medicationReader;
        this.objectMapper = objectMapper;
    }

    /**
     * Retrieves medication at home for a given patient.
     *
     * @param orderSearch the order search criteria containing patient identifier
     * @return list of medications at home
     * @throws IllegalArgumentException if validation fails
     */
    public List<MedicationAtHomeDto> getMedicationAtHome(OrderSearch orderSearch) {
        validateBasicInput(orderSearch);
        log.debug("Fetching medication at home for MPI: {}", orderSearch.getMasterPatientIdentifier());
        return medicationReader.getMedicationAtHomeByMpi(orderSearch);
    }

    /**
     * Retrieves medication at facility for a given patient.
     *
     * @param orderSearch the order search criteria containing patient identifier
     * @return list of medications at facility
     * @throws IllegalArgumentException if validation fails
     */
    public List<MedicationAtFacilityDto> getMedicationAtFacility(OrderSearch orderSearch) {
        validateBasicInput(orderSearch);
        log.debug("Fetching medication at facility for MPI: {}", orderSearch.getMasterPatientIdentifier());
        return medicationReader.getMedicationAtFacilityByMpi(orderSearch);
    }

    /**
     * Retrieves comprehensive treatment order information for a patient
     * across multiple dialysis modalities.
     *
     * @param orderSearch the order search criteria
     * @return comprehensive treatment order DTO
     * @throws MPIValidationException if MPI validation fails
     * @throws NoDataFoundMPIValidationException if no data found for the MPI
     */
    public TreatmentOrderDto getTreatmentOrder(OrderSearch orderSearch) {
        validateTreatmentOrderInput(orderSearch);

        List<String> modalities = determineModalitiesToProcess(orderSearch);
        validateModalitiesIfPresent(orderSearch.getOrderModality());

        TreatmentOrderDto treatmentOrderDto = new TreatmentOrderDto();

        modalities.forEach(modality -> processModalityOrder(modality, orderSearch, treatmentOrderDto));

        validateTreatmentOrderResults(treatmentOrderDto, orderSearch.getMasterPatientIdentifier());

        return treatmentOrderDto;
    }

    /**
     * Retrieves diet orders for a given patient.
     *
     * @param dietOrderInfoSearch the diet order search criteria
     * @return list of diet orders
     * @throws MPIValidationException if MPI validation fails
     * @throws JsonProcessingException if JSON deserialization fails
     */
    public List<DietOrderDto> getDietOrders(DietOrderInfoSearch dietOrderInfoSearch) throws JsonProcessingException {
        validateMPI(dietOrderInfoSearch.getMasterPatientIdentifier());

        log.debug("Fetching Diet Orders for MPI: {}", dietOrderInfoSearch.getMasterPatientIdentifier());
        List<DietOrderDto> dietOrderDtoList = medicationReader.getDietOrderByMpi(dietOrderInfoSearch);

        if (CollectionUtils.isEmpty(dietOrderDtoList)) {
            log.warn("No Diet Orders found for MPI: {}", dietOrderInfoSearch.getMasterPatientIdentifier());
            return Collections.emptyList();
        }

        enrichDietOrders(dietOrderDtoList);
        return dietOrderDtoList;
    }

    /**
     * Validates that provided modalities are in the allowed list.
     *
     * @param modalities list of modalities to validate
     * @return true if valid
     * @throws IncorrectOrderModalityValidationException if validation fails
     */
    public boolean validateInput(List<String> modalities) {
        if (CollectionUtils.isEmpty(modalities)) {
            return false;
        }

        boolean isValid = modalities.stream()
                .allMatch(modality -> ObjectUtils.isEmpty(modality) || ALLOWED_MODALITIES.contains(modality));

        if (!isValid) {
            log.error("Modalities contains invalid entries: {}", modalities);
            throw new IncorrectOrderModalityValidationException();
        }

        log.debug("Modalities validated successfully: {}", modalities);
        return true;
    }

    // ==================== Private Helper Methods ====================

    /**
     * Validates basic order search input including MPI.
     */
    private void validateBasicInput(OrderSearch orderSearch) {
        if (Objects.isNull(orderSearch) || StringUtils.isBlank(orderSearch.getMasterPatientIdentifier())) {
            log.error("Validation failed: masterPatientIdentifier is missing or blank");
            throw new IllegalArgumentException("masterPatientIdentifier is missing");
        }

        validateDateRange(orderSearch);
    }

    /**
     * Validates treatment order input with additional modality checks.
     */
    private void validateTreatmentOrderInput(OrderSearch orderSearch) {
        boolean allModalitiesEmpty = isAllModalitiesEmpty(orderSearch.getOrderModality());
        boolean isMPIEmpty = StringUtils.isBlank(orderSearch.getMasterPatientIdentifier());

        if (!allModalitiesEmpty && isMPIEmpty) {
            log.error("Validation failed: orderModality is provided but MPI is missing");
            throw new MissingFieldValidationException("masterPatientIdentifier");
        }

        if (isMPIEmpty) {
            log.error("Validation failed: MPI is empty");
            throw new MPIValidationException();
        }
    }

    /**
     * Validates MPI (Master Patient Identifier).
     */
    private void validateMPI(String mpi) {
        if (StringUtils.isBlank(mpi)) {
            log.error("MPI validation failed: MPI is blank");
            throw new MPIValidationException();
        }
    }

    /**
     * Validates date range in order search.
     */
    private void validateDateRange(OrderSearch orderSearch) {
        if (orderSearch.getStartDate() == null || orderSearch.getEndDate() == null) {
            validatePartialDateRange(orderSearch);
            return;
        }

        long durationDays = ChronoUnit.DAYS.between(
                orderSearch.getStartDate().toLocalDateTime(),
                orderSearch.getEndDate().toLocalDateTime()
        );

        if (durationDays == MIN_DATE_RANGE_DAYS) {
            log.error("Date validation failed: start date and end date cannot be the same");
            throw new IllegalArgumentException("The start date and end date difference must be more than 0 days");
        }

        if (durationDays < MIN_DATE_RANGE_DAYS || durationDays > MAX_DATE_RANGE_DAYS) {
            log.error("Date validation failed: duration is {} days", durationDays);
            throw new IllegalArgumentException("The start date and end date should have a maximum duration of 180 days");
        }
    }

    /**
     * Validates partial date range scenarios.
     */
    private void validatePartialDateRange(OrderSearch orderSearch) {
        if (orderSearch.getStartDate() == null && orderSearch.getEndDate() != null) {
            log.error("Date validation failed: StartDate is missing but EndDate is provided");
            throw new IllegalArgumentException("StartDate is missing");
        }

        if (orderSearch.getStartDate() != null && orderSearch.getEndDate() == null) {
            log.error("Date validation failed: EndDate is missing but StartDate is provided");
            throw new IllegalArgumentException("EndDate is missing");
        }
    }

    /**
     * Validates modalities if they are present.
     */
    private void validateModalitiesIfPresent(List<String> modalities) {
        if (!CollectionUtils.isEmpty(modalities)) {
            validateInput(modalities);
        }
    }

    /**
     * Checks if all modalities in the list are empty or blank.
     */
    private boolean isAllModalitiesEmpty(List<String> modalities) {
        return CollectionUtils.isEmpty(modalities) || modalities.stream().allMatch(StringUtils::isBlank);
    }

    /**
     * Determines which modalities to process based on input.
     */
    private List<String> determineModalitiesToProcess(OrderSearch orderSearch) {
        boolean hasValidModalities = !CollectionUtils.isEmpty(orderSearch.getOrderModality())
                && orderSearch.getOrderModality().stream().anyMatch(StringUtils::isNotBlank);

        return hasValidModalities ? orderSearch.getOrderModality() : ALLOWED_MODALITIES;
    }

    /**
     * Processes a specific modality order and populates the treatment order DTO.
     */
    private void processModalityOrder(String modality, OrderSearch orderSearch, TreatmentOrderDto treatmentOrderDto) {
        log.debug("Processing orderModality: {}", modality);

        switch (modality) {
            case PERITONEAL_DIALYSIS:
                processPeritonealDialysis(orderSearch, treatmentOrderDto);
                break;
            case IN_CENTER_HEMODIALYSIS:
                processInCenterHemodialysis(orderSearch, treatmentOrderDto);
                break;
            case HOME_HEMODIALYSIS:
                processHomeHemodialysis(orderSearch, treatmentOrderDto);
                break;
            case IN_CENTER_HEMODIAFILTRATION:
                processInCenterHemodiafiltration(orderSearch, treatmentOrderDto);
                break;
            default:
                log.warn("Unknown modality: {}", modality);
        }
    }

    /**
     * Processes Peritoneal Dialysis orders.
     */
    private void processPeritonealDialysis(OrderSearch orderSearch, TreatmentOrderDto treatmentOrderDto) {
        List<PDTreatmentOrderDto> pdTreatmentOrderDtos = medicationReader.getTreatmentOrderByMpi2(
                orderSearch, PERITONEAL_DIALYSIS
        );

        if (CollectionUtils.isEmpty(pdTreatmentOrderDtos)) {
            log.debug("Peritoneal Dialysis returned 0 values");
            treatmentOrderDto.setPeritonealDialysis(null);
            return;
        }

        pdTreatmentOrderDtos.forEach(pdOrder -> enrichPdTreatmentOrder(pdOrder));
        treatmentOrderDto.setPeritonealDialysis(pdTreatmentOrderDtos);
    }

    /**
     * Enriches PD treatment order with exchange info.
     */
    private void enrichPdTreatmentOrder(PDTreatmentOrderDto pdOrder) {
        List<PdExchangeInfoDto> pdExchangeInfoList = medicationReader.getpdExcahngeInfo(
                pdOrder.getMasterPatientIdentifier(),
                pdOrder.getDvaOrderId(),
                pdOrder.getPdOrderId()
        );
        pdOrder.setPdExchangeInfo(pdExchangeInfoList);
    }

    /**
     * Processes In-Center Hemodialysis orders.
     */
    private void processInCenterHemodialysis(OrderSearch orderSearch, TreatmentOrderDto treatmentOrderDto) {
        List<IchdTreatmentOrderDto> ichdTreatmentOrderDtos = medicationReader.getIchdTreatmentOrderByMpi2(
                orderSearch, IN_CENTER_HEMODIALYSIS
        );

        if (CollectionUtils.isEmpty(ichdTreatmentOrderDtos)) {
            log.debug("In-Center Hemodialysis returned 0 values");
            treatmentOrderDto.setInCenterHemoDialysis(null);
            return;
        }

        ichdTreatmentOrderDtos.forEach(ichdOrder -> enrichIchdTreatmentOrder(ichdOrder));
        treatmentOrderDto.setInCenterHemoDialysis(ichdTreatmentOrderDtos);
    }

    /**
     * Enriches ICHD treatment order with ultrafiltration profile.
     */
    private void enrichIchdTreatmentOrder(IchdTreatmentOrderDto ichdOrder) {
        List<UltraFiltrationProfileDto> ultraFiltrationProfileList = medicationReader.getUltraFiltrationProfile(
                ichdOrder.getMasterPatientIdentifier(),
                ichdOrder.getDvaOrderId(),
                ichdOrder.getTreatmentOrderHemoId()
        );
        ichdOrder.setUltraFiltrationProfileDto(ultraFiltrationProfileList);
    }

    /**
     * Processes Home Hemodialysis orders.
     */
    private void processHomeHemodialysis(OrderSearch orderSearch, TreatmentOrderDto treatmentOrderDto) {
        List<HomeHemoTreatmentOrderDto> homeHemoTreatmentOrderDtos = medicationReader.getHomeHemoTreatmentOrderByMpi(
                orderSearch, HOME_HEMODIALYSIS
        );

        if (CollectionUtils.isEmpty(homeHemoTreatmentOrderDtos)) {
            log.debug("Home Hemodialysis returned 0 values");
            treatmentOrderDto.setHomeHemoDialysis(null);
            return;
        }

        treatmentOrderDto.setHomeHemoDialysis(homeHemoTreatmentOrderDtos);
    }

    /**
     * Processes In-Center Hemodiafiltration orders.
     */
    private void processInCenterHemodiafiltration(OrderSearch orderSearch, TreatmentOrderDto treatmentOrderDto) {
        List<HemodiafiltrationTreatmentOrderDto> hemodiafiltrationTreatmentOrderDtos =
                medicationReader.getHemodiafiltrationTreatmentOrder(orderSearch);

        if (CollectionUtils.isEmpty(hemodiafiltrationTreatmentOrderDtos)) {
            log.debug("In-Center Hemodiafiltration returned 0 values");
            treatmentOrderDto.setInCenterHemodiafiltration(null);
            return;
        }

        hemodiafiltrationTreatmentOrderDtos.forEach(hdfOrder -> enrichHemodiafiltrationOrder(hdfOrder));
        treatmentOrderDto.setInCenterHemodiafiltration(hemodiafiltrationTreatmentOrderDtos);
    }

    /**
     * Enriches Hemodiafiltration treatment order with ultrafiltration profile.
     */
    private void enrichHemodiafiltrationOrder(HemodiafiltrationTreatmentOrderDto hdfOrder) {
        List<UltraFiltrationProfileDto> ultraFiltrationProfileList = medicationReader.getUltraFiltrationProfile(
                hdfOrder.getMasterPatientIdentifier(),
                hdfOrder.getDvaOrderId(),
                hdfOrder.getTreatmentOrderHemoId()
        );
        hdfOrder.setUltraFiltrationProfileDto(ultraFiltrationProfileList);
    }

    /**
     * Validates that at least one treatment order type has data.
     */
    private void validateTreatmentOrderResults(TreatmentOrderDto treatmentOrderDto, String mpi) {
        boolean noDataFound = CollectionUtils.isEmpty(treatmentOrderDto.getHomeHemoDialysis())
                && CollectionUtils.isEmpty(treatmentOrderDto.getPeritonealDialysis())
                && CollectionUtils.isEmpty(treatmentOrderDto.getInCenterHemoDialysis())
                && CollectionUtils.isEmpty(treatmentOrderDto.getInCenterHemodiafiltration());

        if (noDataFound) {
            log.error("No records found for the provided MPI: {}", mpi);
            throw new NoDataFoundMPIValidationException(mpi);
        }
    }

    /**
     * Enriches diet orders with user audit information and diet modifications.
     */
    private void enrichDietOrders(List<DietOrderDto> dietOrderDtoList) throws JsonProcessingException {
        for (DietOrderDto dietOrderDto : dietOrderDtoList) {
            deserializeUserAudits(dietOrderDto);
            enrichWithDietModifications(dietOrderDto);
        }
    }

    /**
     * Deserializes user audit JSON strings into UserAudit objects.
     */
    private void deserializeUserAudits(DietOrderDto dietOrderDto) throws JsonProcessingException {
        Optional.ofNullable(dietOrderDto.getCreateUserAuditString())
                .ifPresent(auditString -> {
                    try {
                        UserAudit createUserAudit = objectMapper.readValue(auditString, UserAudit.class);
                        dietOrderDto.setCreateUserAudit(createUserAudit);
                    } catch (JsonProcessingException e) {
                        log.error("Error deserializing createUserAudit for diet order", e);
                    }
                });

        Optional.ofNullable(dietOrderDto.getUpdateUserAuditString())
                .ifPresent(auditString -> {
                    try {
                        UserAudit updateUserAudit = objectMapper.readValue(auditString, UserAudit.class);
                        dietOrderDto.setUpdateUerAudit(updateUserAudit);
                    } catch (JsonProcessingException e) {
                        log.error("Error deserializing updateUserAudit for diet order", e);
                    }
                });
    }

    /**
     * Enriches diet order with diet modification details.
     */
    private void enrichWithDietModifications(DietOrderDto dietOrderDto) {
        List<DietModificationDto> dietModificationDtoList = medicationReader.getDietModification(
                dietOrderDto.getMasterPatientIdentifier(),
                dietOrderDto.getDvaOrderId()
        );
        dietOrderDto.setDietModificationDetails(dietModificationDtoList);
    }
}
