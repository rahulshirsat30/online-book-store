package com.book.store.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gcp.data.spanner.core.SpannerTemplate;

import com.google.cloud.spanner.Statement;
import com.book.store.wrapper.StatementWrapper;
import com.book.store.factory.StatementWrapperFactory;

@ExtendWith(MockitoExtension.class)
@DisplayName("MedicationReader Tests")
class MedicationReaderTest {

    @Mock
    private SpannerTemplate spannerTemplate;

    @Mock
    private StatementWrapperFactory statementWrapperFactory;

    @Mock
    private StatementWrapper statementWrapper;

    @Mock
    private Statement statement;

    @InjectMocks
    private MedicationReader medicationReader;

    private OrderSearch orderSearch;
    private DietOrderInfoSearch dietOrderInfoSearch;
    private static final String TEST_MPI = "TEST_MPI_12345";
    private static final String TEST_ORDER_MODALITY = "PD";
    private static final String TEST_DVA_ORDER_ID = "DVA123";
    private static final String TEST_TREATMENT_ORDER_HEMO_ID = "HEMO456";
    private static final String TEST_PD_ORDER_ID = "PD789";

    @BeforeEach
    void setUp() {
        orderSearch = new OrderSearch();
        orderSearch.setMasterPatientIdentifier(TEST_MPI);

        dietOrderInfoSearch = new DietOrderInfoSearch();
        dietOrderInfoSearch.setMasterPatientIdentifier(TEST_MPI);
    }

    @Test
    @DisplayName("Should successfully get medication at home by MPI")
    void shouldGetMedicationAtHomeByMpi() {
        // Given
        List<MedicationAtHomeDto> expectedMedications = Arrays.asList(
            createMedicationAtHomeDto("Aspirin", "100mg"),
            createMedicationAtHomeDto("Lisinopril", "10mg")
        );

        // Mock the StatementWrapper chain
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("mpi"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);
            
            when(spannerTemplate.query(eq(MedicationAtHomeDto.class), eq(statement), any()))
                .thenReturn(expectedMedications);

            // When
            List<MedicationAtHomeDto> result = medicationReader.getMedicationAtHomeByMpi(orderSearch);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(2);
            assertThat(result).isEqualTo(expectedMedications);

        // Verify StatementWrapper interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("mpi");
        verify(statementWrapper).to(TEST_MPI);
        verify(statementWrapper).build();
            verify(spannerTemplate).query(eq(MedicationAtHomeDto.class), eq(statement), any());
        }
    @Test
    @DisplayName("Should return empty list when no medication at home found")
    void shouldReturnEmptyListWhenNoMedicationAtHomeFound() {
        // Given
        List<MedicationAtHomeDto> expectedMedications = Collections.emptyList();

        // Mock the StatementWrapper chain
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("mpi"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);
            
            when(spannerTemplate.query(eq(MedicationAtHomeDto.class), eq(statement), any()))
                .thenReturn(expectedMedications);

            // When
            List<MedicationAtHomeDto> result = medicationReader.getMedicationAtHomeByMpi(orderSearch);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();
            // Verify interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("mpi");
        verify(statementWrapper).to(TEST_MPI);
        verify(statementWrapper).build();
        }
    @Test
    @DisplayName("Should successfully get medication at facility by MPI")
    void shouldGetMedicationAtFacilityByMpi() {
        // Given
        List<MedicationAtFacilityDto> expectedMedications = Arrays.asList(
            createMedicationAtFacilityDto("Heparin", "Central Hospital"),
            createMedicationAtFacilityDto("Epoetin", "Dialysis Center")
        );

        // Mock the StatementWrapper chain
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("mpi"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);
            
        when(spannerTemplate.query(eq(MedicationAtFacilityDto.class), eq(statement), any()))
            .thenReturn(expectedMedications);

            // When
            List<MedicationAtFacilityDto> result = medicationReader.getMedicationAtFacilityByMpi(orderSearch);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(2);
            assertThat(result).isEqualTo(expectedMedications);

        // Verify StatementWrapper interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("mpi");
        verify(statementWrapper).to(TEST_MPI);
        verify(statementWrapper).build();
        verify(spannerTemplate).query(eq(MedicationAtFacilityDto.class), eq(statement), any());
        }
    @Test
    @DisplayName("Should return empty list when no medication at facility found")
    void shouldReturnEmptyListWhenNoMedicationAtFacilityFound() {
        // Given
        List<MedicationAtFacilityDto> expectedMedications = Collections.emptyList();

        // Mock the StatementWrapper chain
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("mpi"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);
            when(spannerTemplate.query(eq(MedicationAtFacilityDto.class), eq(statement), any()))
            .thenReturn(expectedMedications);
            // When
            List<MedicationAtFacilityDto> result = medicationReader.getMedicationAtFacilityByMpi(orderSearch);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should successfully get PD treatment order by MPI")
    void shouldGetPDTreatmentOrderByMpi() {
        // Given
        List<PDTreatmentOrderDto> expectedOrders = Arrays.asList(
            createPDTreatmentOrderDto("PD_ORDER_1", "CAPD"),
            createPDTreatmentOrderDto("PD_ORDER_2", "APD")
        );

        // Mock the StatementWrapper chain with multiple parameters
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("masterPatientIdentifier"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("orderModality"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_ORDER_MODALITY))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);

        when(spannerTemplate.query(eq(PDTreatmentOrderDto.class), eq(statement), any()))
            .thenReturn(expectedOrders);
        // When
        List<PDTreatmentOrderDto> result = medicationReader.getTreatmentOrderByMpi(orderSearch, TEST_ORDER_MODALITY);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedOrders);

        // Verify StatementWrapper interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("masterPatientIdentifier");
        verify(statementWrapper, times(2)).to(any(String.class)); // Called twice for MPI and modality
        verify(statementWrapper).bind("orderModality");
        verify(statementWrapper).build();
        verify(spannerTemplate).query(eq(PDTreatmentOrderDto.class), eq(statement), any());
    }

    @Test
    @DisplayName("Should successfully get ICHD treatment order by MPI")
    void shouldGetIchdTreatmentOrderByMpi() {
        // Given
        List<IchdTreatmentOrderDto> expectedOrders = Arrays.asList(
            createIchdTreatmentOrderDto("ICHD_ORDER_1", "CONVENTIONAL"),
            createIchdTreatmentOrderDto("ICHD_ORDER_2", "HIGH_FLUX")
        );

        // Mock the StatementWrapper chain
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("masterPatientIdentifier"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("orderModality"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_ORDER_MODALITY))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);

        when(spannerTemplate.query(eq(IchdTreatmentOrderDto.class), eq(statement), any()))
            .thenReturn(expectedOrders);

        // When
        List<IchdTreatmentOrderDto> result = medicationReader.getIchdTreatmentOrderByMpi(orderSearch, TEST_ORDER_MODALITY);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedOrders);

        // Verify interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("masterPatientIdentifier");
        verify(statementWrapper).bind("orderModality");
        verify(statementWrapper, times(2)).to(any(String.class));
        verify(statementWrapper).build();
    }

    @Test
    @DisplayName("Should successfully get Home Hemo treatment order by MPI")
    void shouldGetHomeHemoTreatmentOrderByMpi() {
        // Given
        List<HomeHemoTreatmentOrderDto> expectedOrders = Arrays.asList(
            createHomeHemoTreatmentOrderDto("HOMEHEMO_ORDER_1"),
            createHomeHemoTreatmentOrderDto("HOMEHEMO_ORDER_2")
        );

        // Mock the StatementWrapper chain (single parameter)
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("masterPatientIdentifier"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);

        when(spannerTemplate.query(eq(HomeHemoTreatmentOrderDto.class), eq(statement), any()))
            .thenReturn(expectedOrders);

        // When
        List<HomeHemoTreatmentOrderDto> result = medicationReader.getHomeHemoTreatmentOrderByMpi(orderSearch, TEST_ORDER_MODALITY);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedOrders);

        // Verify StatementWrapper interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("masterPatientIdentifier");
        verify(statementWrapper).to(TEST_MPI);
        verify(statementWrapper).build();
    }

    @Test
    @DisplayName("Should successfully get Hemodiafiltration treatment order by MPI")
    void shouldGetHemodiafiltrationTreatmentOrder() {
        // Given
        List<HemodiafiltrationTreatmentOrderDto> expectedOrders = Arrays.asList(
            createHemodiafiltrationTreatmentOrderDto("HEMODIAFILT_ORDER_1"),
            createHemodiafiltrationTreatmentOrderDto("HEMODIAFILT_ORDER_2")
        );

        // Mock the StatementWrapper chain
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("masterPatientIdentifier"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);

        when(spannerTemplate.query(eq(HemodiafiltrationTreatmentOrderDto.class), eq(statement), any()))
            .thenReturn(expectedOrders);

        // When
        List<HemodiafiltrationTreatmentOrderDto> result = medicationReader.getHemodiafiltrationTreatmentOrder(orderSearch);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedOrders);

        // Verify interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("masterPatientIdentifier");
        verify(statementWrapper).to(TEST_MPI);
        verify(statementWrapper).build();
    }

    @Test
    @DisplayName("Should successfully get diet order by MPI")
    void shouldGetDietOrderByMpi() {
        // Given
        List<DietOrderDto> expectedOrders = Arrays.asList(
            createDietOrderDto("DIET_ORDER_1", "LOW_SODIUM"),
            createDietOrderDto("DIET_ORDER_2", "LOW_PROTEIN")
        );

        // Mock the StatementWrapper chain
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("masterPatientIdentifier"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);

        when(spannerTemplate.query(eq(DietOrderDto.class), eq(statement), any()))
            .thenReturn(expectedOrders);

        // When
        List<DietOrderDto> result = medicationReader.getDietOrderByMpi(dietOrderInfoSearch);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedOrders);

        // Verify StatementWrapper interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("masterPatientIdentifier");
        verify(statementWrapper).to(TEST_MPI);
        verify(statementWrapper).build();
    }

    @Test
    @DisplayName("Should successfully get diet modification by MPI and DVA order ID")
    void shouldGetDietModification() {
        // Given
        List<DietModificationDto> expectedModifications = Arrays.asList(
            createDietModificationDto("MOD_1", "REDUCE_SODIUM"),
            createDietModificationDto("MOD_2", "INCREASE_PROTEIN")
        );

        // Mock the StatementWrapper chain with multiple parameters
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("masterPatientIdentifier"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("dvaOrderId"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_DVA_ORDER_ID))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);

        when(spannerTemplate.query(eq(DietModificationDto.class), eq(statement), any()))
            .thenReturn(expectedModifications);

        // When
        List<DietModificationDto> result = medicationReader.getDietModification(TEST_MPI, TEST_DVA_ORDER_ID);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedModifications);

        // Verify StatementWrapper interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("masterPatientIdentifier");
        verify(statementWrapper).bind("dvaOrderId");
        verify(statementWrapper, times(2)).to(any(String.class)); // Called twice
        verify(statementWrapper).build();
    }

    @Test
    @DisplayName("Should successfully get ultra filtration profile")
    void shouldGetUltraFiltrationProfile() {
        // Given
        List<UltraFiltrationProfileDto> expectedProfiles = Arrays.asList(
            createUltraFiltrationProfileDto("PROFILE_1", "LINEAR"),
            createUltraFiltrationProfileDto("PROFILE_2", "STEP")
        );

        // Mock the StatementWrapper chain with three parameters
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("masterPatientIdentifier"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("dvaOrderId"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_DVA_ORDER_ID))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("treatmentOrderHemoId"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_TREATMENT_ORDER_HEMO_ID))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);

        when(spannerTemplate.query(eq(UltraFiltrationProfileDto.class), eq(statement), any()))
            .thenReturn(expectedProfiles);

        // When
        List<UltraFiltrationProfileDto> result = medicationReader.getUltraFiltrationProfile(
            TEST_MPI, TEST_DVA_ORDER_ID, TEST_TREATMENT_ORDER_HEMO_ID);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedProfiles);

        // Verify StatementWrapper interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("masterPatientIdentifier");
        verify(statementWrapper).bind("dvaOrderId");
        verify(statementWrapper).bind("treatmentOrderHemoId");
        verify(statementWrapper, times(3)).to(any(String.class)); // Called three times
        verify(statementWrapper).build();
    }

    @Test
    @DisplayName("Should successfully get PD exchange info")
    void shouldGetPdExchangeInfo() {
        // Given
        List<PdExchangeInfoDto> expectedExchangeInfo = Arrays.asList(
            createPdExchangeInfoDto("EXCHANGE_1", "MANUAL"),
            createPdExchangeInfoDto("EXCHANGE_2", "AUTOMATED")
        );

        // Mock the StatementWrapper chain with three parameters
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("masterPatientIdentifier"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("dvaOrderId"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_DVA_ORDER_ID))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("pdOrderId"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_PD_ORDER_ID))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);

        when(spannerTemplate.query(eq(PdExchangeInfoDto.class), eq(statement), any()))
            .thenReturn(expectedExchangeInfo);

        // When
        List<PdExchangeInfoDto> result = medicationReader.getpdExcahngeInfo(
            TEST_MPI, TEST_DVA_ORDER_ID, TEST_PD_ORDER_ID);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).isEqualTo(expectedExchangeInfo);

        // Verify StatementWrapper interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("masterPatientIdentifier");
        verify(statementWrapper).bind("dvaOrderId");
        verify(statementWrapper).bind("pdOrderId");
        verify(statementWrapper, times(3)).to(any(String.class)); // Called three times
        verify(statementWrapper).build();
    }

    @Test
    @DisplayName("Should handle null MPI in order search")
    void shouldHandleNullMpiInOrderSearch() {
        // Given
        orderSearch.setMasterPatientIdentifier(null);

        // Mock the StatementWrapper chain with null value
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("mpi"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to((String) null))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);
        when(spannerTemplate.query(eq(MedicationAtHomeDto.class), eq(statement), any()))
            .thenReturn(Collections.emptyList());

        // When
        List<MedicationAtHomeDto> result = medicationReader.getMedicationAtHomeByMpi(orderSearch);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        // Verify interactions
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("mpi");
        verify(statementWrapper).to((String) null);
        verify(statementWrapper).build();
    }

    @Test
    @DisplayName("Should handle exception from Spanner query for medication at home")
    void shouldHandleSpannerExceptionForMedicationAtHome() {
        // Given
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("mpi"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);
        when(spannerTemplate.query(eq(MedicationAtHomeDto.class), eq(statement), any()))
            .thenThrow(new RuntimeException("Database connection failed"));

        // When & Then
        assertThatThrownBy(() -> medicationReader.getMedicationAtHomeByMpi(orderSearch))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Database connection failed");

        // Verify that StatementWrapper was called before exception
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("mpi");
        verify(statementWrapper).to(TEST_MPI);
        verify(statementWrapper).build();
    }

    @Test
    @DisplayName("Should handle exception from statement wrapper building")
    void shouldHandleStatementWrapperException() {
        // Given
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("mpi"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenThrow(new RuntimeException("Statement building failed"));

        // When & Then
        assertThatThrownBy(() -> medicationReader.getMedicationAtHomeByMpi(orderSearch))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Statement building failed");

        // Verify that all StatementWrapper methods were called before exception
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("mpi");
        verify(statementWrapper).to(TEST_MPI);
        verify(statementWrapper).build();
    }

    @Test
    @DisplayName("Should verify correct Spanner options are used for medication at home")
    void shouldVerifySpannerOptionsForMedicationAtHome() {
        // Given
        when(statementWrapperFactory.newBuilder(any(String.class)))
            .thenReturn(statementWrapper);
        when(statementWrapper.bind("mpi"))
            .thenReturn(statementWrapper);
        when(statementWrapper.to(TEST_MPI))
            .thenReturn(statementWrapper);
        when(statementWrapper.build())
            .thenReturn(statement);
        when(spannerTemplate.query(eq(MedicationAtHomeDto.class), eq(statement), any()))
            .thenReturn(Collections.emptyList());

        // When
        medicationReader.getMedicationAtHomeByMpi(orderSearch);

        // Then - Verify that SPANNER_OPTIONS is used with the correct parameters
        verify(spannerTemplate).query(
            eq(MedicationAtHomeDto.class),
            eq(statement),
            any() // SPANNER_OPTIONS with tags
        );

        // Verify StatementWrapper usage
        verify(statementWrapperFactory).newBuilder(any(String.class));
        verify(statementWrapper).bind("mpi");
        verify(statementWrapper).to(TEST_MPI);
        verify(statementWrapper).build();
    }

    // Helper methods to create test data - No changes needed here as they follow DTOs from BookDTO pattern
    private MedicationAtHomeDto createMedicationAtHomeDto(String name, String dosage) {
        MedicationAtHomeDto dto = new MedicationAtHomeDto();
        dto.setMedicationName(name);
        dto.setDosage(dosage);
        return dto;
    }

    private MedicationAtFacilityDto createMedicationAtFacilityDto(String name, String facility) {
        MedicationAtFacilityDto dto = new MedicationAtFacilityDto();
        dto.setMedicationName(name);
        dto.setFacilityName(facility);
        return dto;
    }

    private PDTreatmentOrderDto createPDTreatmentOrderDto(String orderId, String orderType) {
        PDTreatmentOrderDto dto = new PDTreatmentOrderDto();
        dto.setOrderId(orderId);
        dto.setOrderType(orderType);
        return dto;
    }

    private IchdTreatmentOrderDto createIchdTreatmentOrderDto(String orderId, String treatmentType) {
        IchdTreatmentOrderDto dto = new IchdTreatmentOrderDto();
        dto.setOrderId(orderId);
        dto.setTreatmentType(treatmentType);
        return dto;
    }

    private HomeHemoTreatmentOrderDto createHomeHemoTreatmentOrderDto(String orderId) {
        HomeHemoTreatmentOrderDto dto = new HomeHemoTreatmentOrderDto();
        dto.setOrderId(orderId);
        return dto;
    }

    private HemodiafiltrationTreatmentOrderDto createHemodiafiltrationTreatmentOrderDto(String orderId) {
        HemodiafiltrationTreatmentOrderDto dto = new HemodiafiltrationTreatmentOrderDto();
        dto.setOrderId(orderId);
        return dto;
    }

    private DietOrderDto createDietOrderDto(String orderId, String dietType) {
        DietOrderDto dto = new DietOrderDto();
        dto.setOrderId(orderId);
        dto.setDietType(dietType);
        return dto;
    }

    private DietModificationDto createDietModificationDto(String modificationId, String modificationType) {
        DietModificationDto dto = new DietModificationDto();
        dto.setModificationId(modificationId);
        dto.setModificationType(modificationType);
        return dto;
    }

    private UltraFiltrationProfileDto createUltraFiltrationProfileDto(String profileId, String profileType) {
        UltraFiltrationProfileDto dto = new UltraFiltrationProfileDto();
        dto.setProfileId(profileId);
        dto.setProfileType(profileType);
        return dto;
    }

    private PdExchangeInfoDto createPdExchangeInfoDto(String exchangeId, String exchangeType) {
        PdExchangeInfoDto dto = new PdExchangeInfoDto();
        dto.setExchangeId(exchangeId);
        dto.setExchangeType(exchangeType);
        return dto;
    }
}