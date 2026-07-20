package ec.edu.espe.yugsijorge.repository;

import ec.edu.espe.yugsijorge.model.EquipmentLoan;

public interface LoanRepository {
    void save(EquipmentLoan loan);
    boolean isAlreadyLoaned(String equipmentCode);
}