package mariadb.library;
import java.sql.*;
import java.util.Scanner;

public class Library {
    private boolean DEBUG_MODE = true;
    private boolean ADD_SAMPLE_DATA = false;
    private Scanner sc = new Scanner(System.in);
    private Connection conn;


    //////////////////////////////////////////////////////////
    /// 생성자 : DB에 접속한다
    //////////////////////////////////////////////////////////
    public Library() {
        // DB 접속 정보
        String server = "localhost";
        String port = "3306";
        String database = "library";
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
            System.out.println("도서관 프로그램을 종료합니다.");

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
    /// searchBook : 도서를 조회한다
    //////////////////////////////////////////////////////////
    public void searchBook(){
        while(true) {
            // 도서 검색
            // ㄴ 1. 소장 도서 전체 조회
            // ㄴ 2. 대출 중인 도서 조회
            // ㄴ 3. 입력 년도 이후 출반 도서로 조회 -> 년도 입력 -> 조회
            // ㄴ 4. 가장 비싼 도서 조회
            // ㄴ 5. 도서별 대출 회수 조회
            System.out.println("[도서 조회]");
            System.out.println("--------------------------------------------------------------");
            System.out.println("메뉴: 1. 전체 도서  |  2. 대출 도서  |  3. 입력 년도 이후 출판 도서  |  4. 가장 비싼 도서  |  5. 도서별 대출 회수 | 0. 이전 메뉴로 돌아가기");
            System.out.print("메뉴 선택: ");

            // 값을 입력받는다
            String sel = sc.nextLine();
            String sql = "";
            String queryStr = "";
            String queryWhere = "";

            // 이전 메뉴로 돌아가기
            if(sel.equals("0")){
                return ;
            }
            else if(sel.equals("1")){
                // 1. 소장 도서 전체 조회
                // SQL 쿼리 문을 만든다
                sql = "SELECT * FROM TB_Book ORDER BY bookID DESC";
            }
            else if(sel.equals("2")){
                // 2. 대출 중인 도서 조회
                // SQL 쿼리 문을 만든다
                sql = "SELECT * FROM TB_Book " +
                        "INNER JOIN TB_Rental " +
                        "ON TB_Book.bookID = TB_Rental.bookID " +
                        "ORDER BY TB_Book.bookID DESC";
            }
            else if(sel.equals("3")){
                // 3. 입력 년도 이후 출반 도서로 조회 -> 년도 입력 -> 조회
                System.out.print("연도: ");
                queryStr = sc.nextLine();
                try{
                    Integer.parseInt(queryStr);
                    sql = "SELECT * FROM TB_Book WHERE pubYear >= " + queryStr;
                } catch (NumberFormatException e) {
                    // 입력 값을 숫자로 변환할 수 없는 경우 예외 처리
                    System.out.println("숫자만 입력 가능합니다.");
                    continue;
                }
            }
            else if(sel.equals("4")){
                // 4. 가장 비싼 도서 조회
                // SQL 쿼리 문을 만든다
                sql = "SELECT * FROM TB_Book ORDER BY price DESC LIMIT 1";
            }
            else if(sel.equals("5")){
                // 5. 도서별 대출 회수 조회
                // SQL 쿼리 문을 만든다
                sql = "SELECT * FROM TB_Book ORDER BY rentCnt DESC";
            }
            else {
                System.out.println("잘못된 입력입니다.");
                continue;
            }

            try{
                // 쿼리를 준비하고 파라미터를 주입한다
                PreparedStatement ps = conn.prepareStatement(sql);
                if(DEBUG_MODE) System.out.println(ps);

                // 쿼리를 실행한다
                ResultSet rs = ps.executeQuery();
                if(rs.next() == false){
                    System.out.println("조회 결과가 없습니다.");
                }
                else {
                    int cnt = 1;
                    // 결과를 출력한다
                    System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------");
                    System.out.printf("%-5s%-50s%-20s%-15s%-15s%-8s%-15s%-5s\n", "No", "도서명", "도서 ID", "저자", "출판사", "가격", "출판년도", "대출 회수");
                    System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------");
                    do{
                        System.out.printf("%-5d%-50s%-20s%-15s%-15s%-8d%-15s%-5d\n",
                                cnt++,
                                rs.getString("title"), rs.getString("bookID"),
                                rs.getString("author"), rs.getString("publisher"),
                                rs.getInt("price"), rs.getDate("pubYear"),
                                rs.getInt("rentCnt")
                        );
                    }while(rs.next());
                    System.out.println("");
                }

            } catch (SQLException e) {
                e.printStackTrace();
                exit();
            }
        }
    }

    //////////////////////////////////////////////////////////
    /// manageRent : 대출 관리를 한다
    //////////////////////////////////////////////////////////
    public void manageRent(){
        while(true) {
            // 대출 조회
            // ㄴ 1. 회원 이름 검색 -> 이름 입력 -> 조회
            // ㄴ 2. 회원 ID 검색 -> ID 입력 -> 조회
            System.out.println();
            System.out.println("[대출 조회]");
            System.out.println("--------------------------------------------------------------");
            System.out.println("메뉴: 1. 회원 이름으로 조회  |  2. 회원 ID로 조회  |  0. 이전 메뉴로 돌아가기");
            System.out.print("메뉴 선택: ");

            // 값을 입력받는다
            String sel = sc.nextLine();
            String queryStr = "";
            String queryWhere = "";

            // 이전 메뉴로 돌아가기
            if(sel.equals("0")){
                return ;
            }
            else if(sel.equals("1")){
                // 1. 회원 이름 검색 -> 이름 입력 -> 조회
                System.out.print("회원 이름: ");
                queryStr = sc.nextLine();
                queryWhere = "WHERE M.name = ? ";
            }
            else if(sel.equals("2")){
                // 2. 회원 ID 검색 -> ID 입력 -> 조회
                System.out.print("회원 ID: ");
                queryStr = sc.nextLine();
                queryWhere = "WHERE M.memberID = ? ";
            }
            else {
                System.out.println("잘못된 입력입니다.");
                continue;
            }

            try{
                // SQL 쿼리 문을 만든다
                String sql = new StringBuilder()
                        .append("SELECT M.name, M.memberID, M.phone, B.title, B.bookID, R.rentalID, R.rentDate, R.returnDate, B.author, B.price ")
                        .append("FROM TB_Member M ")
                        .append("INNER JOIN TB_Rental R ")
                        .append("ON M.memberID = R.memberID ")
                        .append("INNER JOIN TB_Book B ")
                        .append("ON R.bookID = B.bookID ")
                        .append(queryWhere)
                        .append("ORDER BY R.rentDate ASC")
                        .toString();

                // 쿼리를 준비하고 파라미터를 주입한다
                PreparedStatement ps = conn.prepareStatement(sql);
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
                    System.out.println("------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");
                    System.out.printf("%-5s%-10s%-15s%-15s%-50s%-20s%-15s%-15s%-15s%-15s%-5s\n", "No", "이름", "아이디", "연락처", "대출 도서명", "도서 ID", "대출 ID", "대출일", "반납일", "저자", "가격");
                    System.out.println("------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");
                    do{
                        System.out.printf("%-5d%-10s%-15s%-15s%-50s%-20s%-15s%-15s%-15s%-15s%5d\n",
                                cnt++,
                                rs.getString("M.name"), rs.getString("M.memberID"),
                                rs.getString("M.phone"), rs.getString("B.title"),
                                rs.getString("B.bookID"), rs.getString("R.rentalID"),
                                rs.getDate("R.rentDate"), rs.getDate("R.returnDate"),
                                rs.getString("B.author"), rs.getInt("B.price")
                        );
                    }while(rs.next());
                    System.out.println("");
                }

            } catch (SQLException e) {
                e.printStackTrace();
                exit();
            }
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
            System.out.println("[도서관 관리 프로그램]");
            System.out.println("--------------------------------------------------------------");
            System.out.println("메뉴: 1. 도서 검색  |  2. 대출 관리  |  3. 종료");
            System.out.print("메뉴 선택: ");

            // 도서 검색
            // ㄴ 1. 소장 도서 전체 조회
            // ㄴ 2. 대출 중인 도서 조회
            // ㄴ 3. 입력 년도 이후 출반 도서로 조회 -> 년도 입력 -> 조회
            // ㄴ 4. 가장 비싼 도서 조회
            // ㄴ 5. 도서별 대출 회수 조회

            // 대출 조회
            // ㄴ 1. 회원 이름 검색 -> 이름 입력 -> 조회
            // ㄴ 2. 회원 ID 검색 -> ID 입력 -> 조회

            // 값을 입력받는다
            String menuSel = sc.nextLine();

            switch(menuSel) {
                case "1" -> searchBook();
                case "2" -> manageRent();
                case "3" -> exit();
                default -> System.out.println("1 ~ 3번 중 하나를 입력해주세요.");
            }
        }
    }

    public static void main(String[] args) {
        Library library = new Library();
        library.execute();
    }
}
