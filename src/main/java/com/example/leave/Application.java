package main.java.com.example.leave;

import main.java.com.example.leave.model.Employee;
import main.java.com.example.leave.model.LeaveRequest;
import main.java.com.example.leave.service.LeaveService;
import main.java.com.example.leave.exception.LeaveException;
import java.time.LocalDate;

public class Application {
    
    public static void main(String[] args) {
        LeaveService leaveService = new LeaveService();

        // Create employees
        Employee emp1 = new Employee("E001", "John Doe");
        Employee emp2 = new Employee("E002", "Jane Smith");
        leaveService.addEmployee(emp1);
        leaveService.addEmployee(emp2);

        System.out.println("=== Employee Leave Management System ===\n");
        System.out.println("Initial Employee Details:");
        System.out.println(emp1);
        System.out.println(emp2);
        System.out.println("\n");

        try {
            // Submit leave request
            LeaveRequest request1 = new LeaveRequest(
                "REQ001",
                "E001",
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 5),
                "CASUAL",
                "Summer vacation"
            );
            leaveService.submitLeaveRequest(request1);
            System.out.println("✓ Leave request submitted: " + request1);

            // Approve leave request
            leaveService.approveLeaveRequest("REQ001");
            System.out.println("✓ Leave request approved");
            System.out.println("Updated Employee Balance: " + emp1.getLeaveBalance());
            System.out.println("\n");

            // Test Case 2: Reject Leave Request
            LeaveRequest request2 = new LeaveRequest(
                "REQ002",
                "E002",
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 3),
                "SICK",
                "Medical checkup"
            );
            leaveService.submitLeaveRequest(request2);
            System.out.println("✓ Leave request 2 submitted: " + request2);

            leaveService.rejectLeaveRequest("REQ002");
            System.out.println("✓ Leave request 2 rejected");
            System.out.println("\n");

            // Test Case 3: Check Leave Conflict
            LeaveRequest request3 = new LeaveRequest(
                "REQ003",
                "E001",
                LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 5),
                "EARNED",
                "Vacation"
            );
            leaveService.submitLeaveRequest(request3);
            leaveService.approveLeaveRequest("REQ003");
            System.out.println("✓ Leave request 3 approved");

            boolean conflict = leaveService.hasLeaveConflict("E001", 
                LocalDate.of(2026, 7, 3), LocalDate.of(2026, 7, 6));
            System.out.println("✓ Conflict Check: " + (conflict ? "CONFLICT FOUND" : "NO CONFLICT"));

            System.out.println("\n=== Final Employee Balances ===");
            System.out.println(emp1);
            System.out.println(emp2);

        } catch (LeaveException e) {
            System.out.println("✗ Error: " + e.getMessage());
        }
    }
}