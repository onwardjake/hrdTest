-- DATABASE를 만든다
DROP DATABASE IF EXISTS HRDTest;
CREATE DATABASE HRDTest;
USE HRDTest;

-- ---------------------------------------------------------------------
-- Employee 테이블
CREATE TABLE TB_Employee
(
    EmpNo       INT AUTO_INCREMENT PRIMARY KEY, -- 사번
    EmpName     VARCHAR(30) UNIQUE NOT NULL, -- 사원 이름
    Dept        VARCHAR(20) NOT NULL, -- 소속 부서
    HireDate    DATE NOT NULL, -- 입사일
    Salary      INT, -- 급여
    CONSTRAINT CK_salary CHECK (Salary >= 2000000)
);
-- Employee 테이블
-- ---------------------------------------------------------------------

-- 샘플 데이터 입력
INSERT INTO TB_Employee VALUES(NULL, N'홍길동', N'영업부', '2020-03-01', 2500000);
INSERT INTO TB_Employee VALUES(NULL, N'이순신', N'인사부', '2019-07-15', 3200000);
INSERT INTO TB_Employee VALUES(NULL, N'강감찬', N'개발부', '2021-01-10', 2800000);

-- 이름으로 검색
SELECT * FROM TB_Employee WHERE EmpName='홍길동';

-- 부서로 검색
SELECT EmpNo, EmpName, Salary FROM TB_Employee WHERE Dept='개발부';

-- 사원 정보 수정
UPDATE TB_Employee
    SET EmpName='강감찬장군', Dept='인사부', HireDate='2025-09-30', salary=5500000
    WHERE EmpNo=4;

-- 사원 삭제
DELETE FROM TB_Employee WHERE EmpNo=1;