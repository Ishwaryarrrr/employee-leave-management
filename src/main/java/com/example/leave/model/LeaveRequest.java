package main.java.com.example.leave.model;

import java.time.LocalDate;

public class LeaveRequest {
    private String requestId;
    private String employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String leaveType;
    private String status;
    private String reason;

    public LeaveRequest(String requestId, String employeeId, LocalDate startDate, 
                       LocalDate endDate, String leaveType, String reason) {
        this.requestId = requestId;
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.leaveType = leaveType;
        this.reason = reason;
        this.status = "PENDING";
    }

    public String getRequestId() { 
        return requestId; 
    }

    public void setRequestId(String requestId) { 
        this.requestId = requestId; 
    }

    public String getEmployeeId() { 
        return employeeId; 
    }

    public void setEmployeeId(String employeeId) { 
        this.employeeId = employeeId; 
    }

    public LocalDate getStartDate() { 
        return startDate; 
    }

    public void setStartDate(LocalDate startDate) { 
        this.startDate = startDate; 
    }

    public LocalDate getEndDate() { 
        return endDate; 
    }

    public void setEndDate(LocalDate endDate) { 
        this.endDate = endDate; 
    }

    public String getLeaveType() { 
        return leaveType; 
    }

    public void setLeaveType(String leaveType) { 
        this.leaveType = leaveType; 
    }

    public String getStatus() { 
        return status; 
    }

    public void setStatus(String status) { 
        this.status = status; 
    }

    public String getReason() { 
        return reason; 
    }

    public void setReason(String reason) { 
        this.reason = reason; 
    }

    public long getDaysRequested() {
        return endDate.toEpochDay() - startDate.toEpochDay() + 1;
    }

    @Override
    public String toString() {
        return "LeaveRequest{" +
                "requestId='" + requestId + '\'' +
                ", employeeId='" + employeeId + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", leaveType='" + leaveType + '\'' +
                ", status='" + status + '\'' +
                ", reason='" + reason + '\'' +
                '}';
    }
}
