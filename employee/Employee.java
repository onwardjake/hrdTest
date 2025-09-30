package mariadb.employee;

import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Scanner;

public class Employee {
    private boolean DEBUG_MODE = true;
    private boolean ADD_SAMPLE_DATA = false;
    private Scanner sc = new Scanner(System.in);
    private Connection conn;

    //////////////////////////////////////////////////////////
    /// 생성자 : DB에 접속한다
    //////////////////////////////////////////////////////////
    public Employee() {
        // DB 접속 정보
        String server = "localhost";
        String port = "3306";
        String database = "HRDTest";
        String user_name = "root";
        String password = "1234";

        try{
            // JDBC Driver 등록
            Class.forName("org.mariadb.jdbc.Driver");

            // DB에 연결한다
            conn = DriverManager.getConnection("jdbc:mariadb://" +
                    server + ":" + port + "/" +
                    database +
                    "?useSSL=false", user_name, password);

            if(DEBUG_MODE && conn != null){
                System.out.println("Connected to database successfully");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("JDBC DRIVER LOAD FAILED : " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //////////////////////////////////////////////////////////
    /// exit : 프로그램을 종료한다
    //////////////////////////////////////////////////////////
    private void exit() {
        // DB가 연결되어 있으면 종료한다
        closeDB();

        if(DEBUG_MODE)
            System.out.println("프로그램을 종료합니다.");

        // 프로그램을 종료한다.
        System.exit(0);
    }

    //////////////////////////////////////////////////////////
    /// closeDB : DB 연결을 종료한다
    //////////////////////////////////////////////////////////
    public void closeDB(){
        // 리소스를 정리한다
        try{
            conn.close();
            if(DEBUG_MODE)
                System.out.println("DB was closed successfully");
        } catch(SQLException e) {}
    }

    //////////////////////////////////////////////////////////
    /// delete : 사원 정보를 DB에서 삭제한다
    //////////////////////////////////////////////////////////
    public void delete(EmpInfo empInfo){
        try {
            // SQL 쿼리 문을 만든다
            // DELETE FROM TB_Employee WHERE EmpNo=1;
            String sql = "DELETE FROM TB_Employee WHERE EmpNo=?";

            // 쿼리를 실행한다
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, empInfo.getEmpNo());
            if(DEBUG_MODE) System.out.println(ps);
            ps.executeUpdate();
            System.out.println("사원 정보가 삭제 되었습니다.");

        } catch (SQLException e){
            e.printStackTrace();
            exit();
        }
    }


    //////////////////////////////////////////////////////////
    /// update : 사원 정보를 DB에 업데이트한다
    //////////////////////////////////////////////////////////
    public void update(EmpInfo empInfo) {
        try {
            // SQL 쿼리 문을 만든다
            // UPDATE TB_Employee
            //    SET EmpName='강감찬장군', Dept='인사부', HireDate='2025-09-30', salary=5500000
            //    WHERE EmpNo=4;
            String sql = new StringBuilder()
                    .append("UPDATE TB_Employee ")
                    .append("SET EmpName=?, Dept=?, HireDate=?, salary=? ")
                    .append("WHERE EmpNo=?")
                    .toString();

            // 쿼리를 실행한다
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, empInfo.getEmpName());
            ps.setString(2, empInfo.getDept());
            //ps.setDate(3, empInfo.getHireDate());
            ps.setDate(3, new java.sql.Date(empInfo.getHireDate().getTime()));
            ps.setInt(4, empInfo.getSalary());
            ps.setInt(5, empInfo.getEmpNo());
            if(DEBUG_MODE) System.out.println(ps);
            ps.executeUpdate();
            System.out.println("사원 정보가 업데이트 되었습니다.");

        } catch (SQLException e){
            e.printStackTrace();
            exit();
        }
    }

    //////////////////////////////////////////////////////////
    /// insert : 신규 사원을 DB에 추가한다
    //////////////////////////////////////////////////////////
    public void insert(EmpInfo empInfo) {
        try {
            // SQL 쿼리 문을 만든다
            // INSERT INTO TB_Employee VALUES(NULL, N'홍길동', N'영업부', '2020-03-01', 2500000);
            String sql = new StringBuilder()
                    .append("INSERT INTO TB_Employee ")
                    .append("VALUES(NULL, ?, ?, ?, ?)")
                    .toString();

            // 쿼리를 실행한다
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, empInfo.getEmpName());
            ps.setString(2, empInfo.getDept());
            //ps.setDate(3, empInfo.getHireDate());
            ps.setDate(3, new java.sql.Date(empInfo.getHireDate().getTime()));
            ps.setInt(4, empInfo.getSalary());
            if(DEBUG_MODE) System.out.println(ps);
            ps.executeUpdate();
            System.out.println("신규 사원 정보가 저장되었습니다.");

        } catch (SQLException e){
            e.printStackTrace();
            exit();
        }
    }

    //////////////////////////////////////////////////////////
    /// addEmp : 신규 사원 추가
    //////////////////////////////////////////////////////////
    public void addEmp(){
        // 신규 사원 정보를 입력받는다
        EmpInfo empInfo = new EmpInfo();
        System.out.println("");
        System.out.println("[신규 사원 등록]");
        System.out.print("이름: ");
        empInfo.setEmpName(sc.nextLine());
        System.out.print("부서: ");
        empInfo.setDept(sc.nextLine());

        while(true){
            try {
                System.out.print("입사일: ");
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                empInfo.setHireDate(sdf.parse(sc.nextLine()));
                break;
            } catch(ParseException e){
                System.out.println("날짜를 yyyy-MM-dd 형식으로 입력해주세요.");
            }
        }

        while(true){
            try {
                System.out.print("급여: ");
                int salary = Integer.parseInt(sc.nextLine());
                if(salary < 2000000){
                    System.out.println("최소 2000000원(2백만원) 이상으로 입력해주세요.");
                    continue;
                }
                empInfo.setSalary(salary);
                break;
            }catch(NumberFormatException e){
                System.out.println("급여는 숫자만 입력가능합니다.");
            }
        }
        System.out.println("--------------------------------------------------------------");
        while(true) {
            System.out.println("1. 저장 | 2. 취소");
            System.out.print("입력: ");
            String sel = sc.nextLine();

            if(sel.equals("1")){
                insert(empInfo);
                break ;
            }
            else if(sel.equals("2")){
                return ;
            }
            else {
                System.out.println("올바른 메뉴를 선택해주세요.");
            }
        }

    }

    //////////////////////////////////////////////////////////
    /// searchEmp : 사원 조회
    //////////////////////////////////////////////////////////
    public void searchEmp(){
        // 사원 조회
        // ㄴ 1. 이름으로 조회 -> 이름 입력 -> 조회
        // ㄴ 2. 사번으로 조회 -> 사번 입력 -> 조회
        // ㄴ 3. 부서명으로 조회 -> 부서명 입력 -> 조회
        // ㄴ 4. 급여로 조회 -> 급여 입력 -> 급여 금액 이상 사원 조회
        // ㄴ 5. 전체 사원 조회
        // ㄴ 0. 이전으로
        // 사원 조회 결과
        // ㄴ 1. 사원 정보 수정
        // ㄴ 2. 사원 삭제
        // ㄴ 0. 이전으로

        // 값을 입력받는다
        String sel = "";
        String queryStr = "";
        String queryWhere = "";
        EmpInfo empInfo = new EmpInfo();

        while(true){
            System.out.println("");
            System.out.println("[사원 조회]");
            System.out.println("--------------------------------------------------------------");
            System.out.println("검색 조건: 1. 이름  |  2. 사번  |  3. 부서명  |  4. 급여  |  5. 전체 사원 목록  |  0. 이전으로");
            System.out.print("선택: ");

            // 값을 입력받는다
            sel = sc.nextLine();
            if(sel.equals("1")){
                System.out.print("이름: ");
                queryStr = sc.nextLine();
                queryWhere = "WHERE EmpName = ? ";
                break;
            }
            else if(sel.equals("2")){
                while(true){
                    System.out.print("사번: ");
                    queryStr = sc.nextLine();
                    try{
                        Integer.parseInt(queryStr);
                        break;
                    } catch(NumberFormatException e){
                        System.out.println("사번은 숫자만 입력가능합니다.");
                    }
                }
                queryWhere = "WHERE EmpNo = ? ";
                break;
            }
            else if(sel.equals("3")){
                System.out.print("부서: ");
                queryStr = sc.nextLine();
                queryWhere = "WHERE Dept = ? ";
                break;
            }
            else if(sel.equals("4")){
                while(true){
                    System.out.print("급여: ");
                    queryStr = sc.nextLine();
                    try{
                        Integer.parseInt(queryStr);
                        break;
                    } catch(NumberFormatException e){
                        System.out.println("숫자만 입력가능합니다.");
                    }
                }
                queryWhere = "WHERE salary >= ? ";
                break;
            }
            else if(sel.equals("5")){
                queryStr = "";
                queryWhere = "";
                break;
            }
            else if(sel.equals("0")){
                return ;
            }
            else {
                System.out.println("올바른 메뉴를 선택해주세요.");
            }
        }

        try {
            // SQL 쿼리 문을 만든다
            String sql = "SELECT * FROM TB_Employee " + queryWhere;

            // 쿼리를 준비하고 파라미터를 주입한다
            PreparedStatement ps = conn.prepareStatement(sql);
            if(!sel.equals("5"))
                ps.setString(1, queryStr);
            if(DEBUG_MODE) System.out.println(ps);

            // 쿼리를 실행한다
            ResultSet rs = ps.executeQuery();
            if(rs.next() == false){
                System.out.println("조회 결과가 없습니다.");
            }
            else {
                int cnt = 1;
                // 결과를 출력한다
                System.out.println("------------------------------------------------------------------------------------");
                System.out.printf("%-5s%-10s%-10s%-10s%-15s%-10s\n", "No", "사번", "이름", "부서", "입사일", "급여");
                System.out.println("------------------------------------------------------------------------------------");
                do{
                    empInfo.setEmpNo(rs.getInt("EmpNo"));
                    empInfo.setEmpName(rs.getString("EmpName"));
                    empInfo.setDept(rs.getString("Dept"));
                    empInfo.setHireDate(rs.getDate("HireDate"));
                    empInfo.setSalary(rs.getInt("Salary"));

                    System.out.printf("%-5d%-10s%-10s%-10s%-15s%-10d\n",
                            cnt++,
                            empInfo.getEmpNo(), empInfo.getEmpName(),
                            empInfo.getDept(), empInfo.getHireDate(),
                            empInfo.getSalary()
                    );
                }while(rs.next());

                // 이름 또는 사번으로 검색한 경우, 사원 정보 수정/삭제 기능을 제공한다
                if(sel.equals("1") || sel.equals("2")){
                    System.out.println("");
                    while(true){
                        System.out.println("[사원 정보 수정]");
                        System.out.println("--------------------------------------------------------------");
                        System.out.println("메뉴: 1. 수정  |  2. 삭제  |  0. 취소");
                        System.out.print("선택: ");

                        // 값을 입력받는다
                        sel = sc.nextLine();
                        if(sel.equals("1")){
                            System.out.print("이름: ");
                            empInfo.setEmpName(sc.nextLine());
                            System.out.print("부서: ");
                            empInfo.setDept(sc.nextLine());

                            while(true){
                                try {
                                    System.out.print("입사일: ");
                                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                                    empInfo.setHireDate(sdf.parse(sc.nextLine()));
                                    break;
                                } catch(ParseException e){
                                    System.out.println("날짜를 yyyy-MM-dd 형식으로 입력해주세요.");
                                }
                            }

                            while(true){
                                try {
                                    System.out.print("급여: ");
                                    int salary = Integer.parseInt(sc.nextLine());
                                    if(salary < 2000000){
                                        System.out.println("최소 2000000원(2백만원) 이상으로 입력해주세요.");
                                        continue;
                                    }
                                    empInfo.setSalary(salary);
                                    break;
                                }catch(NumberFormatException e){
                                    System.out.println("급여는 숫자만 입력가능합니다.");
                                }
                            }
                            System.out.println("--------------------------------------------------------------");
                            while(true) {
                                System.out.println("1. 저장 | 2. 취소");
                                System.out.print("입력: ");
                                sel = sc.nextLine();

                                if(sel.equals("1")){
                                    update(empInfo);
                                    break ;
                                }
                                else if(sel.equals("2")){
                                    return ;
                                }
                                else {
                                    System.out.println("올바른 메뉴를 선택해주세요.");
                                }
                            }
                            break;
                        }
                        else if(sel.equals("2")){
                            System.out.println("--------------------------------------------------------------");
                            System.out.println("사원 정보를 삭제하시겠습니까?");
                            while(true) {
                                System.out.println("1. 삭제 | 2. 취소");
                                System.out.print("입력: ");
                                sel = sc.nextLine();

                                if(sel.equals("1")){
                                    delete(empInfo);
                                    return ;
                                }
                                else if(sel.equals("2")){
                                    return ;
                                }
                                else {
                                    System.out.println("올바른 메뉴를 선택해주세요.");
                                }
                            }

                        }
                        else if(sel.equals("0")){
                            return ;
                        }
                        else {
                            System.out.println("올바른 메뉴를 선택해주세요.");
                        }
                    }
                }
            }
        } catch(SQLException e) {
            e.printStackTrace();
            exit();
        }
    }

    //////////////////////////////////////////////////////////
    /// execute : 프로그램 실행
    //////////////////////////////////////////////////////////
    public void execute(){
        // 샘플 데이터 추가
        if(DEBUG_MODE && ADD_SAMPLE_DATA){
            // 샘플 회원 정보 추가
            // 샘플 도서 정보 추가
            // 샘플 대출 정보 추가
        }

        while (true) {
            System.out.println();
            System.out.println("[사원 관리 프로그램]");
            System.out.println("--------------------------------------------------------------");
            System.out.println("메뉴: 1. 사원 조회  |  2. 사원 등록  |  3. 종료");
            System.out.print("메뉴 선택: ");

            // 사원 조회
            // ㄴ 1. 이름으로 조회 -> 이름 입력 -> 조회
            // ㄴ 2. 사번으로 조회 -> 사번 입력 -> 조회
            // ㄴ 3. 부서명으로 조회 -> 부서명 입력 -> 조회
            // ㄴ 4. 급여로 조회 -> 급여 입력 -> 급여 금액 이상 사원 조회
            // 사원 조회 결과
            // ㄴ 1. 사원 정보 수정
            // ㄴ 2. 사원 삭제

            // 사원 등록
            // ㄴ 이름, 부서, 입사일, 급여 입력 -> INSERT

            // 값을 입력받는다
            String menuSel = sc.nextLine();

            switch(menuSel) {
                case "1" -> searchEmp();
                case "2" -> addEmp();
                case "3" -> exit();
                default -> System.out.println("1 ~ 3번 중 하나를 입력해주세요.");
            }
        }
    }

    public static void main(String[] args) {
        Employee employee = new Employee();
        employee.execute();
    }

}
