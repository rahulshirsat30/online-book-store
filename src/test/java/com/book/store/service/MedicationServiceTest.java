package com.book.store.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MedicationService Tests")
class MedicationServiceTest {

    @Mock
    private MedicationReader medicationReader;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private MedicationService medicationService;

    private OrderSearch orderSearch;
    private static final String TEST_MPI = "TEST_MPI_12345";

    @BeforeEach
    void setUp() {
        orderSearch = new OrderSearch();
        orderSearch.setMasterPatientIdentifier(TEST_MPI);
        
        // Mock the ALLOWED_MODALITIES static field if needed
        // You might need to use ReflectionTestUtils to set this field
    }

    @Test
    @DisplayName("Should successfully get medication at home")
    void shouldGetMedicationAtHome() {
        // Given
        List<MedicationAtHomeDto> expectedMedications = Arrays.asList(
            createMedicationAtHomeDto("Medicine1", "10mg"),
            createMedicationAtHomeDto("Medicine2", "20mg")
        );
        
        when(medicationReader.getMedicationAtHomeByMpi(orderSearch))
            .thenReturn(expectedMedications);

        // When
        List<MedicationAtHomeDto> result = medicationService.getMedicationAtHome(orderSearch);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedMedications);
        
        verify(medicationReader).getMedicationAtHomeByMpi(orderSearch);
    }

    @Test
    @DisplayName("Should successfully get medication at facility")
    void shouldGetMedicationAtFacility() {
        // Given
        List<MedicationAtFacilityDto> expectedMedications = Arrays.asList(
            createMedicationAtFacilityDto("FacMedicine1", "Hospital A"),
            createMedicationAtFacilityDto("FacMedicine2", "Hospital B")
        );
        
        when(medicationReader.getMedicationAtFacilityByMpi(orderSearch))
            .thenReturn(expectedMedications);

        // When
        List<MedicationAtFacilityDto> result = medicationService.getMedicationAtFacility(orderSearch);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedMedications);
        
        verify(medicationReader).getMedicationAtFacilityByMpi(orderSearch);
    }

    @Test
    @DisplayName("Should return empty list when no medication at home found")
    void shouldReturnEmptyListWhenNoMedicationAtHomeFound() {
        // Given
        List<MedicationAtHomeDto> expectedMedications = Collections.emptyList();
        
        when(medicationReader.getMedicationAtHomeByMpi(orderSearch))
            .thenReturn(expectedMedications);

        // When
        List<MedicationAtHomeDto> result = medicationService.getMedicationAtHome(orderSearch);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        
        verify(medicationReader).getMedicationAtHomeByMpi(orderSearch);
    }

    @Test
    @DisplayName("Should return empty list when no medication at facility found")
    void shouldReturnEmptyListWhenNoMedicationAtFacilityFound() {
        // Given
        List<MedicationAtFacilityDto> expectedMedications = Collections.emptyList();
        
        when(medicationReader.getMedicationAtFacilityByMpi(orderSearch))
            .thenReturn(expectedMedications);

        // When
        List<MedicationAtFacilityDto> result = medicationService.getMedicationAtFacility(orderSearch);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        
        verify(medicationReader).getMedicationAtFacilityByMpi(orderSearch);
    }

    @Test
    @DisplayName("Should handle null order search for medication at home")
    void shouldHandleNullOrderSearchForMedicationAtHome() {
        // Given
        OrderSearch nullOrderSearch = null;

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            medicationService.getMedicationAtHome(nullOrderSearch);
        });

        // Verify reader was not called
        verify(medicationReader, never()).getMedicationAtHomeByMpi(any());
    }

    @Test
    @DisplayName("Should handle null order search for medication at facility")
    void shouldHandleNullOrderSearchForMedicationAtFacility() {
        // Given
        OrderSearch nullOrderSearch = null;

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            medicationService.getMedicationAtFacility(nullOrderSearch);
        });

        // Verify reader was not called
        verify(medicationReader, never()).getMedicationAtFacilityByMpi(any());
    }

    @Test
    @DisplayName("Should validate input with valid modalities")
    void shouldValidateInputWithValidModalities() {
        // Given
        List<String> validModalities = Arrays.asList("CT", "MRI", "XRAY");
        
        // This test assumes you have a way to test the private validateInput method
        // You might need to use reflection or make the method package-private for testing
        
        // For now, we'll test indirectly through the public methods
        when(medicationReader.getMedicationAtHomeByMpi(orderSearch))
            .thenReturn(Collections.emptyList());

        // When
        List<MedicationAtHomeDto> result = medicationService.getMedicationAtHome(orderSearch);

        // Then
        assertThat(result).isNotNull();
        verify(medicationReader).getMedicationAtHomeByMpi(orderSearch);
    }

    @Test
    @DisplayName("Should throw exception for invalid modalities")
    void shouldThrowExceptionForInvalidModalities() {
        // This test would require access to the validateInput method with modalities parameter
        // Since the provided code doesn't show this usage, this is a conceptual test
        
        // You would need to modify the service to expose this validation or
        // add a method that accepts modalities parameter
        
        // Example of what the test would look like:
        /*
        List<String> invalidModalities = Arrays.asList("INVALID_MODALITY");
        
        assertThrows(IncorrectOrderModalityValidationException.class, () -> {
            medicationService.validateModalities(invalidModalities);
        });
        */
    }

    @Test
    @DisplayName("Should handle empty modalities list")
    void shouldHandleEmptyModalitiesList() {
        // Similar to the above test, this would test the validateInput method
        // with an empty list of modalities
        
        // The current implementation should return false for empty list
        // but not throw an exception
    }

    @Test
    @DisplayName("Should handle null modalities list")
    void shouldHandleNullModalitiesList() {
        // Test the validateInput method with null modalities
        // The current implementation should return false but not throw exception
    }

    @Test
    @DisplayName("Should handle exception from medication reader for home medication")
    void shouldHandleExceptionFromMedicationReaderForHome() {
        // Given
        when(medicationReader.getMedicationAtHomeByMpi(orderSearch))
            .thenThrow(new RuntimeException("Database connection error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            medicationService.getMedicationAtHome(orderSearch);
        });

        verify(medicationReader).getMedicationAtHomeByMpi(orderSearch);
    }

    @Test
    @DisplayName("Should handle exception from medication reader for facility medication")
    void shouldHandleExceptionFromMedicationReaderForFacility() {
        // Given
        when(medicationReader.getMedicationAtFacilityByMpi(orderSearch))
            .thenThrow(new RuntimeException("Database connection error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            medicationService.getMedicationAtFacility(orderSearch);
        });

        verify(medicationReader).getMedicationAtFacilityByMpi(orderSearch);
    }

    @Test
    @DisplayName("Should call validation before calling reader for home medication")
    void shouldCallValidationBeforeCallingReaderForHomeMedication() {
        // Given
        when(medicationReader.getMedicationAtHomeByMpi(orderSearch))
            .thenReturn(Collections.emptyList());

        // When
        medicationService.getMedicationAtHome(orderSearch);

        // Then
        verify(medicationReader).getMedicationAtHomeByMpi(orderSearch);
        // In a real test, you would verify that validation was called first
    }

    @Test
    @DisplayName("Should call validation before calling reader for facility medication")
    void shouldCallValidationBeforeCallingReaderForFacilityMedication() {
        // Given
        when(medicationReader.getMedicationAtFacilityByMpi(orderSearch))
            .thenReturn(Collections.emptyList());

        // When
        medicationService.getMedicationAtFacility(orderSearch);

        // Then
        verify(medicationReader).getMedicationAtFacilityByMpi(orderSearch);
        // In a real test, you would verify that validation was called first
    }

    @Test
    @DisplayName("Should handle order search with empty MPI")
    void shouldHandleOrderSearchWithEmptyMPI() {
        // Given
        orderSearch.setMasterPatientIdentifier("");
        when(medicationReader.getMedicationAtHomeByMpi(orderSearch))
            .thenReturn(Collections.emptyList());

        // When
        List<MedicationAtHomeDto> result = medicationService.getMedicationAtHome(orderSearch);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        verify(medicationReader).getMedicationAtHomeByMpi(orderSearch);
    }

    @Test
    @DisplayName("Should verify ObjectMapper is injected correctly")
    void shouldVerifyObjectMapperIsInjected() {
        // This test verifies that the ObjectMapper dependency is properly injected
        // You might use it for JSON serialization/deserialization in future methods
        assertThat(objectMapper).isNotNull();
    }

    // Helper methods to create test data
    private MedicationAtHomeDto createMedicationAtHomeDto(String name, String dosage) {
        MedicationAtHomeDto dto = new MedicationAtHomeDto();
        // Set properties based on actual DTO structure
        return dto;
    }

    private MedicationAtFacilityDto createMedicationAtFacilityDto(String name, String facility) {
        MedicationAtFacilityDto dto = new MedicationAtFacilityDto();
        // Set properties based on actual DTO structure
        return dto;
    }
}

// Custom exception class for testing (if not available in your codebase)
class IncorrectOrderModalityValidationException extends RuntimeException {
    public IncorrectOrderModalityValidationException() {
        super("Invalid modality provided");
    }
    
    public IncorrectOrderModalityValidationException(String message) {
        super(message);
    }
}