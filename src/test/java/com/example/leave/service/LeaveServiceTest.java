package test.java.com.example.leave.service;

import main.java.com.example.leave.model.LeaveRequest;
import main.java.com.example.leave.model.Employee;
import main.java.com.example.leave.exception.LeaveException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

public class LeaveServiceTest {
    private main.java.com.example.leave.service.LeaveService leaveService;
    private Employee employee;

    @BeforeEach
    public void setUp() {
        leaveService = new main.java.com.example.leave.service.LeaveService();
        employee = new Employee("E001", "John Doe");
        leaveService.addEmployee(employee);
    }

    // ============= SUBMIT LEAVE TESTS =============
    @Test
    public void testSubmitValidLeaveRequest() throws LeaveException {
        LeaveRequest request = new LeaveRequest(
            "REQ001",
            "E001",
            LocalDate.of(2026, 5, 1),
            LocalDate.of(2026, 5, 5),
            "CASUAL",
            "Summer vacation"
        );
        
        leaveService.submitLeaveRequest(request);
        assertNotNull(leaveService.getLeaveRequest("REQ001"));
        assertEquals("PENDING", leaveService.getLeaveRequest("REQ001").getStatus());
    }

    @Test
    public void testSubmitPastDateLeaveRequest() {
        LeaveRequest request = new LeaveRequest(
            "REQ002",
            "E001",
            LocalDate.of(2020, 1, 1),
            LocalDate.of(2020, 1, 5),
            "CASUAL",
            "Past leave"
        );
        
        Exception exception = assertThrows(LeaveException.class, () -> {
            leaveService.submitLeaveRequest(request);
        });
        assertEquals("Cannot submit leave for past dates", exception.getMessage());
    }

    @Test
    public void testSubmitInvalidDateRange() {
        LeaveRequest request = new LeaveRequest(
            "REQ003",
            "E001",
            LocalDate.of(2026, 5, 10),
            LocalDate.of(2026, 5, 5),
            "CASUAL",
            "Invalid range"
        );
        
        Exception exception = assertThrows(LeaveException.class, () -> {
            leaveService.submitLeaveRequest(request);
        });
        assertEquals("Start date cannot be after end date", exception.getMessage());
    }

    // ============= APPROVAL TESTS =============
    @Test
    public void testApproveValidLeaveRequest() throws LeaveException {
        LeaveRequest request = new LeaveRequest(
            "REQ004",
            "E001",
            LocalDate.of(2026, 5, 1),
            LocalDate.of(2026, 5, 3),
            "CASUAL",
            "Vacation"
        );
        
        leaveService.submitLeaveRequest(request);
        leaveService.approveLeaveRequest("REQ004");
        
        assertEquals("APPROVED", leaveService.getLeaveRequest("REQ004").getStatus());
        assertEquals(9, employee.getLeaveBalance("CASUAL")); // 12 - 3 = 9
    }

    @Test
    public void testApproveInsufficientBalance() throws LeaveException {
        LeaveRequest request = new LeaveRequest(
            "REQ005",
            "E001",
            LocalDate.of(2026, 5, 1),
            LocalDate.of(2026, 5, 15),
            "CASUAL",
            "Extended vacation"
        );
        
        leaveService.submitLeaveRequest(request);
        
        Exception exception = assertThrows(LeaveException.class, () -> {
            leaveService.approveLeaveRequest("REQ005");
        });
        assertTrue(exception.getMessage().contains("Insufficient leave balance"));
    }

    @Test
    public void testApproveNonexistentRequest() {
        Exception exception = assertThrows(LeaveException.class, () -> {
            leaveService.approveLeaveRequest("NONEXISTENT");
        });
        assertEquals("Leave request not found", exception.getMessage());
    }

    @Test
    public void testApproveAlreadyApprovedRequest() throws LeaveException {
        LeaveRequest request = new LeaveRequest(
            "REQ006",
            "E001",
            Local
