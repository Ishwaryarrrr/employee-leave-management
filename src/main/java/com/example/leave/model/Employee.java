package main.java.com.example.leave.model;

import java.util.HashMap;
import java.util.Map;

public class Employee {
    private String employeeId;
    private String name;
    private Map<String, Integer> leaveBalance;

    public Employee(String employeeId, String name) {
        this.employeeId = employeeId;
        this.name = name;
        this.leaveBalance = new HashMap<>();
        
        this.leaveBalance.put("SICK", 10);
        this.leaveBalance.put("CASUAL", 12);
        this.leaveBalance.put("EARNED", 20);
    }

    public String getEmployeeId() { 
        return employeeId; 
    }

    public void setEmployeeId(String employeeId) { 
        this.employeeId = employeeId; 
    }

    public String getName() { 
        return name; 
    }

    public void setName(String name) { 
        this.name = name; 
    }

    public Map<String, Integer> getLeaveBalance() { 
        return leaveBalance; 
    }

    public int getLeaveBalance(String leaveType) {
        return leaveBalance.getOrDefault(leaveType, 0);
    }

    public void deductLeave(String leaveType, int days) {
        int currentBalance = leaveBalance.getOrDefault(leaveType, 0);
        leaveBalance.put(leaveType, currentBalance - days);
    }

    public void addLeave(String leaveType, int days) {
        int currentBalance = leaveBalance.getOrDefault(leaveType, 0);
        leaveBalance.put(leaveType, currentBalance + days);
    }

    @Override
    public String toString() {
        return "Employee{" +
                "employeeId='" + employeeId + '\'' +
                ", name='" + name + '\'' +
                ", leaveBalance=" + leaveBalance +
                '}';
    }
}
