package mariadb.employee;

import lombok.Data;

import java.util.Date;

@Data
public class EmpInfo {
    private int empNo;
    private String empName;
    private String dept;
    private Date hireDate;
    private int salary;
}
