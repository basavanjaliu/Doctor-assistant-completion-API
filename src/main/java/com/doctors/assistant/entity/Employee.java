package com.doctors.assistant.entity;

public class Employee {

    private int id;
    private String employeeName;
    private int salary;
    private String department;
    public void setId(int id) {
        this.id = id;
    }
    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }
    public void setSalary(int salary) {
        this.salary = salary;
    }
    public void setDepartment(String department) {
        this.department = department;
    }
    public Employee(int id, String employeeName, int salary, String department) {
        this.id = id;
        this.employeeName = employeeName;
        this.salary = salary;
        this.department = department;
    }
    public int getId() {
        return id;
    }
    public String getEmployeeName() {
        return employeeName;
    }
    public int getSalary() {
        return salary;
    }
    public String getDepartment() {
        return department;
    }
    @Override
    public String toString() {
        return "Employee [id=" + id + ", employeeName=" + employeeName + ", salary=" + salary + ", department="
                + department + "]";
    }

    

    
}
