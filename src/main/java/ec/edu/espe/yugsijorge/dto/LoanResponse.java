package ec.edu.espe.yugsijorge.dto;

public class LoanResponse {
    private String loanId;
    private String approvalCode;

    public LoanResponse(String loanId, String approvalCode) {
        this.loanId = loanId;
        this.approvalCode = approvalCode;
    }

    public String getLoanId() { return loanId; }
    public String getApprovalCode() { return approvalCode; }
}