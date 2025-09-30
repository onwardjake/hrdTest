-- DATABASE를 만든다
DROP DATABASE IF EXISTS library;
CREATE DATABASE library;
USE library;

-- ---------------------------------------------------------------------
-- BOOK 테이블
CREATE TABLE TB_Book
(
    bookID    CHAR(20) PRIMARY KEY, -- 도서번호 (PK)
    title     VARCHAR(50) NOT NULL, -- 도서명
    author	 VARCHAR(20), -- 저자
    publisher VARCHAR(20), -- 출판사
    price     INT, -- 가격, CHECK Price >= 0
    pubYear   YEAR, -- YYYY 형식
    rentCnt    INT NOT NULL DEFAULT 0
);

-- rentCnt 열을 추가하고 기본값을 0으로 설정한다
ALTER TABLE TB_Book
    ADD COLUMN rentCnt INT
    DEFAULT 0
    NOT NULL;

-- price가 0 이상인 값만 저장되도록 CHECK 제약 조건을 추가한다
ALTER TABLE TB_Book
    ADD CONSTRAINT CK_price
        CHECK (price >= 0);


-- 샘플 데이터 입력
INSERT INTO TB_Book VALUES ('979-11-6224-162-2', N'이것이 MariaDB다', N'우재남', N'한빛미디어', 30000, 2019, 75);
INSERT INTO TB_Book VALUES ('979-11-6921-228-1', N'이것이 자바다', N'신용권,임경균', N'한빛미디어', 38000, 2024, 101);
INSERT INTO TB_Book VALUES ('979-11-6921-133-8', N'이것이 백엔드 개발이다', N'이준형', N'한빛미디어', 36000, 2024, 5);
INSERT INTO TB_Book VALUES ('979-11-6303-622-7', N'Do it! HTML+CSS+자바스크립트 웹 표준의 정석', N'고경희', N'이지스퍼블리싱', 27000, 2024, 138);
INSERT INTO TB_Book VALUES ('979-11-6921-169-7', N'소플의 처음 만난 리액트', N'이인제', N'한빛미디어', 33000, 2023, 98);
INSERT INTO TB_Book VALUES ('979-11-6592-076-0', N'Vue.js 프로젝트 투입 일주일 전', N'고승원', N'비제이퍼블릭', 22050, 2021, 54);
INSERT INTO TB_Book VALUES ('979-11-9817-089-7', N'스프링 웹 프로그래밍', N'전병선', N'리얼데브러닝', 35100, 2023, 0);
INSERT INTO TB_Book VALUES ('979-11-9299-174-0', N'피그마 스타터: 처음부터 차근차근 배우는 UI UX 디자인', N'엄은영', N'아티오', 24300, 2025, 37);

-- 데이터 확인
SELECT * FROM TB_Book;
-- BOOK 테이블
-- ---------------------------------------------------------------------

-- ---------------------------------------------------------------------
-- Member 테이블
CREATE TABLE TB_Member
(
    memberID    CHAR(20) PRIMARY KEY, -- 회원번호 (PK)
    name        VARCHAR(20) NOT NULL, -- 회원 이름
    phone       CHAR(13), -- 연락처
    address     VARCHAR(50) -- 주소
);
-- Member 테이블
-- ---------------------------------------------------------------------

-- 샘플 데이터 입력
INSERT INTO TB_Member VALUES('flyljj', N'이정재', '010-8527-0999', '경기도 용인시 기흥구');
INSERT INTO TB_Member VALUES('bluered', N'다독왕', '010-3400-5678', '경기도 수원시 영통구');
INSERT INTO TB_Member VALUES('honggd', N'홍길동', '010-1234-5678', '경기도 수원시 팔달구');
INSERT INTO TB_Member VALUES('kogd', N'고길동', '010-9999-5555', '경기도 화성시 동탄구');

-- ---------------------------------------------------------------------
-- Rental 테이블
CREATE TABLE TB_Rental
(
    rentalID    CHAR(10) PRIMARY KEY, -- 대출번호 (PK)
    memberID    CHAR(20), -- 회원번호 (FK)
    bookID      CHAR(20), -- 도서번호 (FK)
    rentDate    DATE, -- 대출일자
    returnDate  DATE, -- 반납일자
    FOREIGN KEY(memberID) REFERENCES TB_Member(memberID),
    FOREIGN KEY(bookID) REFERENCES TB_Book(bookID)
);
-- Rental 테이블
-- ---------------------------------------------------------------------

INSERT INTO TB_Rental VALUES('250924_001', 'flyljj', '979-11-6921-169-7', '2025-09-24', ADDDATE('2025-09-24', 15));
INSERT INTO TB_Rental VALUES('250925_001', 'honggd', '979-11-6921-133-8', '2025-09-25', ADDDATE('2025-09-25', 15));
INSERT INTO TB_Rental VALUES('250926_001', 'kogd', '979-11-6303-622-7', '2025-09-26', ADDDATE('2025-09-26', 15));
INSERT INTO TB_Rental VALUES('250927_001', 'bluered', '979-11-9817-089-7', '2025-09-27', ADDDATE('2025-09-27', 15));
INSERT INTO TB_Rental VALUES('250929_001', 'flyljj', '979-11-6224-162-2', CURDATE(), ADDDATE(CURDATE(), 15));
INSERT INTO TB_Rental VALUES('250929_002', 'flyljj', '979-11-6921-228-1', CURDATE(), ADDDATE(CURDATE(), 15));
INSERT INTO TB_Rental VALUES('250929_003', 'bluered', '979-11-9299-174-0', CURDATE(), ADDDATE(CURDATE(), 15));


-- 2020년 이후 출판된 도서를 검색한다
SELECT * FROM TB_Book WHERE pubYear >= 2020;

-- 가장 비싼 도서를 검색한다
SELECT * FROM TB_Book
    ORDER BY price DESC
    LIMIT 1;

-- 도서별 대출 회수
SELECT * FROM TB_Book
    ORDER BY rentCnt DESC;

-- 홍길동 회원이 대출한 도서를 검색한다, 대출일 오름차순
-- TB_Member : 이름, ID, 연락처
-- TB_Rental : 대출ID, 대출일, 반납일
-- TB_Book : 도서명, 도서ID, 저자, 가격
SELECT M.name AS '이름', M.memberID AS '아이디', M.phone AS '연락처', B.title AS '도서명', B.bookID AS '도서 ID', R.rentalID AS '대출 ID', R.rentDate AS '대출일', R.returnDate AS '반납일', B.author AS '저자', B.price AS '가격'
    FROM TB_Member M
         INNER JOIN TB_Rental R
                    ON M.memberID = R.memberID
         INNER JOIN TB_Book B
                    ON R.bookID = B.bookID
    WHERE M.name = '홍길동'
    ORDER BY R.rentDate ASC;


-- 대여중인 책 정보를 가지고 온다
-- TB_Rental : 대출일, 반납일
-- TB_Book : 도서명, 도서 ID
-- TB_Member : 이름, ID, 연락처
SELECT R.rentalID AS '대출 ID', R.rentDate AS '대출일', R.returnDate AS '반납일', B.title AS '도서명', B.bookID AS '도서 ID', M.name AS '이름', M.memberID AS '아이디', M.phone AS '연락처'
    FROM TB_Book B
        INNER JOIN TB_Rental R
            ON B.bookID = R.bookID
        INNER JOIN TB_Member M
            ON R.memberId = M.memberID
    ORDER BY R.returnDate ASC;


-
