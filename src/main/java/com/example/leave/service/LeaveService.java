package main.java.com.example.leave.service;

import main.java.com.example.leave.model.LeaveRequest;
import main.java.com.example.leave.model.Employee;
import main.java.com.example.leave.exception.LeaveException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class LeaveService {
    private Map<String, LeaveRequest> leaveRequests = new HashMap<>();
    private Map<String, Employee> employees = new HashMap<>();

    public void addEmployee(Employee employee) {
        employees.put(employee.getEmployeeId(), employee);
    }

    public void submitLeaveRequest(LeaveRequest request) throws LeaveException {
        if (request.getStartDate().isBefore(LocalDate.now())) {
            throw new LeaveException("Cannot submit leave for past dates");
        }
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new LeaveException("Start date cannot be after end date");
        }
        leaveRequests.put(request.getRequestId(), request);
    }

    public void approveLeaveRequest(String requestId) throws LeaveException {
        LeaveRequest request = leaveRequests.get(requestId);
        if (request == null) {
            throw new LeaveException("Leave request not found");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new LeaveException("Only PENDING requests can be approved");
        }

        Employee employee = employees.get(request.getEmployeeId());
        if (employee == null) {
            throw new LeaveException("Employee not found");
        }

        int availableBalance = employee.getLeaveBalance(request.getLeaveType());
        long daysRequested = request.getDaysRequested();

        if (availableBalance < daysRequested) {
            throw new LeaveException("Insufficient leave balance. Available: " + 
                                   availableBalance + ", Requested: " + daysRequested);
        }

        employee.deductLeave(request.getLeaveType(), (int) daysRequested);
        request.setStatus("APPROVED");
    }

    public void rejectLeaveRequest(String requestId) throws LeaveException {
        LeaveRequest request = leaveRequests.get(requestId);
        if (request == null) {
            throw new LeaveException("Leave request not found");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new LeaveException("Only PENDING requests can be rejected");
        }
        request.setStatus("REJECTED");
    }

    public LeaveRequest getLeaveRequest(String requestId) {
        return leaveRequests.get(requestId);
    }

    public Employee getEmployee(String employeeId) {
        return employees.get(employeeId);
    }

    public boolean hasLeaveConflict(String employeeId, LocalDate startDate, LocalDate endDate) {
        for (LeaveRequest request : leaveRequests.values()) {
            if (request.getEmployeeId().equals(employeeId) && 
                "APPROVED".equals(request.getStatus())) {
                
                if (!(endDate.isBefore(request.getStartDate()) || 
                      startDate.isAfter(request.getEndDate()))) {
                    return true;
                }
            }
        }
        return false;
    }
}