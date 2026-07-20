package ec.edu.espe.yugsijorge.service;

import ec.edu.espe.yugsijorge.dto.LoanResponse;
import ec.edu.espe.yugsijorge.exception.BusinessException;
import ec.edu.espe.yugsijorge.exception.ValidationException;
import ec.edu.espe.yugsijorge.model.EquipmentLoan;
import ec.edu.espe.yugsijorge.repository.LoanRepository;
import java.util.UUID;

public class EquipmentLoanService {

    private final LoanRepository loanRepository;
    private final EquipmentPolicyClient policyClient;

    public EquipmentLoanService(LoanRepository loanRepository, EquipmentPolicyClient policyClient) {
        this.loanRepository = loanRepository;
        this.policyClient = policyClient;
    }

    public LoanResponse createLoan(String equipmentCode, String borrowerEmail, int loanDays) {
        // Validaciones iniciales (antes de consultas externas)
        if (equipmentCode == null || equipmentCode.trim().isEmpty()) {
            throw new ValidationException("Código de equipo inválido");
        }
        if (borrowerEmail == null || !borrowerEmail.contains("@")) {
            throw new ValidationException("Correo electrónico inválido");
        }
        if (loanDays < 1 || loanDays > 15) {
            throw new ValidationException("Los días de préstamo deben estar entre 1 y 15");
        }

        // Validaciones de negocio (dependencias externas)
        if (policyClient.isUserBlocked(borrowerEmail)) {
            throw new BusinessException("Usuario bloqueado por políticas institucionales");
        }
        if (loanRepository.isAlreadyLoaned(equipmentCode)) {
            throw new BusinessException("El equipo ya se encuentra prestado");
        }

        // Creación y guardado
        EquipmentLoan loan = new EquipmentLoan(equipmentCode, borrowerEmail, loanDays, "APPROVED");
        loanRepository.save(loan);

        String approvalCode = "AUTH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new LoanResponse(loan.getId(), approvalCode);
    }
}