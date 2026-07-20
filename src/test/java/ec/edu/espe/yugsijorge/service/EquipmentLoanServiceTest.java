package ec.edu.espe.yugsijorge.service;

import ec.edu.espe.yugsijorge.dto.LoanResponse;
import ec.edu.espe.yugsijorge.exception.BusinessException;
import ec.edu.espe.yugsijorge.exception.ValidationException;
import ec.edu.espe.yugsijorge.model.EquipmentLoan;
import ec.edu.espe.yugsijorge.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipmentLoanServiceTest {

    private LoanRepository loanRepository;
    private EquipmentPolicyClient policyClient;
    private EquipmentLoanService loanService;

    // Personalización
    private final String EMAIL_YUGSI = "jorge.yugsi@espe.edu.ec";
    private final String EQUIPO_YUGSI = "LAPTOP-YUGSI";

    @BeforeEach
    void setUp() {
        loanRepository = mock(LoanRepository.class);
        policyClient = mock(EquipmentPolicyClient.class);
        loanService = new EquipmentLoanService(loanRepository, policyClient);
    }

    // CASO 1: Creación exitosa de un préstamo
    @Test
    void testCreateLoan_Success() {
        // Arrange
        int days = 5;
        when(policyClient.isUserBlocked(EMAIL_YUGSI)).thenReturn(false);
        when(loanRepository.isAlreadyLoaned(EQUIPO_YUGSI)).thenReturn(false);
        ArgumentCaptor<EquipmentLoan> captor = ArgumentCaptor.forClass(EquipmentLoan.class);

        // Act
        LoanResponse response = loanService.createLoan(EQUIPO_YUGSI, EMAIL_YUGSI, days);

        // Assert
        assertNotNull(response);
        assertNotNull(response.getLoanId());
        assertTrue(response.getApprovalCode().startsWith("AUTH-"));

        verify(loanRepository).save(captor.capture());
        EquipmentLoan savedLoan = captor.getValue();
        assertEquals(EQUIPO_YUGSI, savedLoan.getEquipmentCode());
        assertEquals(EMAIL_YUGSI, savedLoan.getBorrowerEmail());
        assertEquals("APPROVED", savedLoan.getStatus());
    }

    // CASO 2: Correo electrónico inválido
    @Test
    void testCreateLoan_InvalidEmail_ThrowsException() {
        // Arrange
        String invalidEmail = "jorge.yugsi.espe.edu.ec"; // Sin arroba

        // Act & Assert
        Exception exception = assertThrows(ValidationException.class, () -> {
            loanService.createLoan(EQUIPO_YUGSI, invalidEmail, 5);
        });

        assertEquals("Correo electrónico inválido", exception.getMessage());
        verifyNoInteractions(policyClient, loanRepository);
    }

    // CASO 3: Cantidad de días fuera del rango permitido
    @Test
    void testCreateLoan_InvalidDays_ThrowsException() {
        // Arrange
        int invalidDays = 20;

        // Act & Assert
        assertThrows(ValidationException.class, () -> {
            loanService.createLoan(EQUIPO_YUGSI, EMAIL_YUGSI, invalidDays);
        });

        verifyNoInteractions(policyClient, loanRepository);
    }

    // CASO 4: Equipo ya prestado
    @Test
    void testCreateLoan_EquipmentAlreadyLoaned_ThrowsException() {
        // Arrange
        when(policyClient.isUserBlocked(EMAIL_YUGSI)).thenReturn(false);
        when(loanRepository.isAlreadyLoaned(EQUIPO_YUGSI)).thenReturn(true);

        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            loanService.createLoan(EQUIPO_YUGSI, EMAIL_YUGSI, 5);
        });

        verify(loanRepository).isAlreadyLoaned(EQUIPO_YUGSI);
        verify(loanRepository, never()).save(any(EquipmentLoan.class));
    }
}