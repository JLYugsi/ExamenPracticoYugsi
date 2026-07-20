package ec.edu.espe.yugsijorge.model;

import java.util.UUID;

public class EquipmentLoan {
    private String id;
    private String equipmentCode;
    private String borrowerEmail;
    private int loanDays;
    private String status;

    public EquipmentLoan(String equipmentCode, String borrowerEmail, int loanDays, String status) {
        this.id = UUID.randomUUID().toString();
        this.equipmentCode = equipmentCode;
        this.borrowerEmail = borrowerEmail;
        this.loanDays = loanDays;
        this.status = status;
    }

    public String getId() { return id; }
    public String getEquipmentCode() { return equipmentCode; }
    public String getBorrowerEmail() { return borrowerEmail; }
    public int getLoanDays() { return loanDays; }
    public String getStatus() { return status; }
}