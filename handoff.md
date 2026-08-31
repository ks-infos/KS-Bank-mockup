# backend-java-strict 인수인계 (handoff)

최종 갱신: 2026-08-31

이 문서는 `backend-java-strict` 모듈(온라인 CGI 프로그램들을 COBOL 원문과 1:1 대응되도록
Java로 옮기는 작업)이 **지금 어디까지 되어있는지**, **어떤 규칙으로 만들어졌는지**를
다음 작업자가 이어받을 수 있도록 정리한 것이다.

## 한눈에 보는 현재 상태

| 프로그램 | 상태 |
|---|---|
| **NOTICE** | ✅ 완료 — COBOL 원문 전체(MAIN/DO-LIST/EMIT-NOTICE/DO-CREATE) 줄 단위 1:1 검증 끝남 |
| **LOGIN** | ✅ 완료 — COBOL 원문 전체(MAIN/BUILD-JSON) 줄 단위 1:1 검증 끝남 |
| ZANDAKA / HOLDINGS / SIGNUP / REPAY / FURIKOMI / LOAN / MEISAI | 미착수 |
| 배치 프로그램 10개(KYUMBAT/MASTBAT/MKDAT/NIPPOBAT/SORTDAT/SORTRPT/TESUBAT/TOKEBAT/YAKANBAT/ZANDABAT) | 손 안 댐 — 이 문서가 다루는 온라인 CGI 방식과 다른 아키텍처(독립 JVM 프로세스)로 이미 별도 구현되어 있음 |

**지금 이 모듈에 실제로 존재하는 온라인 프로그램은 NOTICE와 LOGIN, 단 둘뿐이다.**
`backend-java-strict/src/main/java/.../online/` 밑에 `notice/`, `login/` 패키지와
공용 인프라(`cgi/`, `db/`, `dto/`, `dao/`, `err/`, `util/`)만 남아있다.

## 방법론 — "1:1 리터럴 트랜스리터레이션"

COBOL 소스를 **문장 단위로 그대로** Java로 옮긴다. COBOL에 없는 로직을 새로 추가하지
않고, COBOL에 있는 문장을 임의로 생략/병합하지 않는다. 다음 두 부류만 예외로 구분한다:

- COBOL 원본이 실제로 갖고 있는 약점(SQLCODE 미체크로 죽은 분기, 초기값 그대로 진행 등)은
  **고치지 않고 그대로 재현**한다. "고칠지"는 1:1 매핑과 별개의 의사결정이라 문서에만 기록.
- Java 언어/실행모델이 COBOL과 근본적으로 다른 지점(예: CGI 프로세스 경계 vs 상시 구동
  서버)만 최소한으로 규칙화해서 메꾼다.

## 아키텍처

- Spring Boot + MyBatis(`mybatis-spring-boot-starter`) + **HikariCP 커넥션 풀**
  (`spring.datasource.*`, `application.yml`).
- 회사 실무 배치 툴 예시(`PGM_PHASE3.java`/`PGM_PHASE3Dto.java`/`PGM_PHASE3Dao.java`)의
  네이밍/구조 컨벤션을 온라인 CGI에도 동일 적용(온라인/배치 구분 없이 하나의 표준).
- COBOL의 `EXEC SQL CONNECT/DISCONNECT/COMMIT/ROLLBACK`은 스프링이 관리하는 풀이 대신
  처리하므로, Java 쪽엔 **실제 코드 없이 주석만** 남는다(PGM_PHASE3.java 자체도 이 패턴).
- `@MapperScan("com.ksbank.minibank.strict.online.dao")`(`MinibankStrictApplication.java`)
  + `mapper-locations: classpath:.../online/dao/*.xml`(`application.yml`)로 Dao/Mapper XML
  자동 등록.

## 규칙 목록 (NOTICE/LOGIN에서 확정, 이후 모든 프로그램에 그대로 적용)

### 1. 프로그램당 6개 파일
`dto/<PROGRAM>Dto.java`, `dao/<PROGRAM>Dao.java`(+Mapper XML),
`<program>/<PROGRAM>Service.java`(인터페이스), `<program>/<PROGRAM>ServiceImpl.java`,
`<program>/<PROGRAM>Controller.java`. 프로그램명은 COBOL `PROGRAM-ID`를 대문자 그대로 씀.

### 2. COBOL 구성요소 → Java 매핑
| COBOL | Java |
|---|---|
| `COPY xxx.cpy`의 단락(예: `DB-CONNECT`) | static 클래스의 static 메서드(`PDBCONService.DB_CONNECT()`) |
| `CALL "PROGRAM" USING ...` | `new XxxService()` (부작용으로 동작, 리턴값 없어도 인스턴스화 자체가 호출을 표현) |
| `PERFORM <단락>` (같은 프로그램 내) | `private void <단락명>(dto)` 메서드 호출 |
| WORKING-STORAGE 01-item | dto 필드(로컬 변수 아님) — COBOL 하이픈`-`→Java 언더스코어`_`만 바꾸고 이름 그대로 |
| `VALUE` 절 | dto 필드의 Java 기본값(`= "ACTIVE"`, `= 550` 등) |
| `STOP RUN` | **NOTICE/LOGIN 둘 다 `System.exit(0)`** (리터럴 우선 — `return`이 기술적으로는 더 정확하지만 사용자가 명시적으로 리터럴 유지를 선택함) |

### 3. DB 접근 — 항상 List, 진짜 스트리밍 Cursor 금지
- `EXEC SQL DECLARE CURSOR` + `OPEN` + `FETCH` 루프 + `CLOSE` 전체가 **Dao 메서드 호출
  하나(`List<RowDto> select_NN(dto)`)** 로 대체된다.
- `OPEN`/`CLOSE` 문장은 실행되는 코드 없이 **그 위치에 주석만** 남긴다
  (`// EXEC SQL OPEN C-NOTICE END-EXEC. — 툴 컨벤션: 커서는 항상 열려있는 것으로 취급...`).
- FETCH의 `INTO` 절에 있는 필드만 커서-행 Dto(`CNOTICEDto`처럼 `C`+프로그램명+`Dto`)에 담는다.
- `IF SQLCODE = 0 PERFORM ...`처럼 리터럴 IF문이 있으면, **`SQLCODE`를 Service 클래스
  자신의 `private int SQLCODE = 0;` 필드**로 두고(dto 필드 아님) 그대로 옮긴다 — 이 필드는
  절대 재할당되지 않는 죽은 필드이지만, 이게 회사 레퍼런스(`PGM_PHASE3.java`) 자체의
  알려진 버그라 **일부러 그대로 재현**한다(고치지 않음).
- SELECT COUNT(*)로 존재를 먼저 확인한 뒤의 단건 SELECT는 존재가 보장되니 null 체크 불필요.
  COUNT 없이 바로 단건 SELECT하는 경우(COBOL의 `IF SQLCODE = 0`에 대응)는 MyBatis가
  결과 없을 때 반환하는 `null`을 그대로 "찾음/못찾음" 신호로 쓴다.

### 4. STRING/UNSTRING → Java (자세한 표는 아래 "참고 문서" 메모리 파일 참고)
- `DELIMITED SIZE` 리터럴/필드 → `.append(그대로)`. 부분참조(`FIELD(a:b)`)는
  `.append(field, a-1, a-1+b)`.
- `FUNCTION TRIM(x) DELIMITED SIZE` → `.append(Cobol.TRIM(x))`.
- `DELIMITED BY SPACE`는 TRIM과 **다른 동작**(첫 스페이스에서 끊김) — 아직 실제 등장 안 함,
  나오면 별도 유틸 필요(TRIM으로 대체하면 안 됨).
- `WITH POINTER RESP-PTR`는 그 STRING 문장의 모든 조각 append가 끝난 뒤 **한 번만**
  `dto.setRESP_PTR(dto.getRESP_BUF().length() + 1)`.
- NULL 인디케이터(`:HV-X:IND-X`, `IF IND-X < 0`)는 별도 인디케이터 필드 없이 **Java `null`을
  그대로 신호로 사용**(`if (field == null)`) — MyBatis가 NULL 컬럼을 자동으로 null 매핑.

### 5. 에러 처리
COBOL `PERFORM ERR-400/404/409/500`(PERRJSON.cpy) → `CgiError.ERR_400(key)` 등 예외를
`throw` → `CgiErrorHandler`(`@RestControllerAdvice`)가 JSON 에러 응답으로 변환.

### 6. 공용 유틸(`util/Cobol.java`, `util/NumFmt.java`)
COBOL 컴파일러/런타임 자체가 제공하는 기능(`FUNCTION NUMVAL/TRIM/CURRENT-DATE`, PIC 편집)
만 여기 모은다 — 특정 프로그램이 지은 이름은 안 됨. `NumFmt.trim(long)`은 `PFMTNUM.cpy`의
`FMT-NUM`+`FUNCTION TRIM(NUM-STR)` 조합 전체를 대응.

## NOTICE 상세 (파일: `online/notice/`, `online/dto/NOTICEDto.java`, `online/dto/CNOTICEDto.java`, `online/dao/NOTICEDao.java`, `resources/.../dao/NOTICEMapper.xml`)

- `MAIN`: CGIINIT → DB_CONNECT → (POST면 DO_CREATE / 아니면 DO_LIST) → DB_DISCONNECT →
  CGIRESP → `System.exit(0)`.
- `DO_LIST`: List 기반 공지 목록 조회, `EMIT_NOTICE`로 각 행을 JSON 배열 항목으로 조립.
- `EMIT_NOTICE`: 날짜 부분참조(YYYY/MM/DD 분해) + `FUNCTION TRIM`으로 태그/제목 조립.
- `DO_CREATE`: 공지 등록 — UTF2SJIS 변환(이 모듈 DB는 PostgreSQL/UTF-8이라 실제로는
  no-op, 구조만 보존) 3회, NEXTVAL 채번, 본문 유무에 따라 INSERT 분기.
- ⚠️ **테스트 시 주의**: `System.exit(0)`이 살아있으면 `/api/notice` 호출 시 **JVM 전체가
  죽는다**(컨테이너가 `restart: unless-stopped`라 자동 재기동은 됨). 응답 바디를 직접
  확인하려면 이 줄을 임시로 주석 처리하고 재빌드/재배포한 뒤, 테스트 끝나면 반드시 다시 살려야 함.

## LOGIN 상세 (파일: `online/login/`, `online/dto/LOGINDto.java`, `online/dao/LOGINDao.java`, `resources/.../dao/LOGINMapper.xml`)

- `MAIN`: CGIPARM 3번(branch/acct/pw) → 비밀번호 없으면 409 → DB_CONNECT → COUNT(*)로
  계정 일치 확인(0건이면 409) → 단건 SELECT로 상세 조회 → DB_DISCONNECT → BUILD_JSON →
  CGIRESP → `System.exit(0)`.
- `BUILD_JSON`: 계좌번호 7자리 zero-pad, `Cobol.TRIM` 여러 번, 잔액은 `NumFmt.trim`.
- Docker+curl로 성공(`{"ok":true,"kouza":"2000456",...}`)/실패(409) 양쪽 다 실제 검증 완료.


## 참고 문서 상태

- `COBOL-JAVA-1대1-이식-규칙.md`(레포 루트) — **주의: 이 파일은 지금 아키텍처 전환(HikariCP
  풀 도입) 이전, `Db.DB_CONNECT()`/`try-with-resources Cursor` 기반의 옛 설계를 기준으로
  쓰여 있어 지금 코드와 안 맞는 부분이 있다(예: 지금은 진짜 스트리밍 `Cursor`를 아예 안 씀).
  참고할 때 "그 시점 기준 기록"으로 읽을 것 — 이 handoff.md가 더 최신 상태를 반영함.
- Claude Code 메모리(`~/.claude/projects/.../memory/`)에 이번 작업 중 정립된 규칙들이
  더 세분화되어 저장돼 있음(`batch-pgm-dto-dao-convention.md`, `string-unstring-conversion-rule.md`,
  `notice-rebuild-naming-convention.md`, `notice-as-pilot-program.md` 등) — Claude Code로
  이어서 작업한다면 자동으로 불러와짐.

## 다음 작업 제안

1. ZANDAKA부터 순서대로(ZANDAKA → HOLDINGS → SIGNUP → REPAY → FURIKOMI → LOAN →
   MEISAI) 위 규칙들을 그대로 적용해서 작성. NOTICE를 항상 기준(파일럿)으로 삼고, 새 COBOL
   구문이 나오면 NOTICE에서 먼저 규칙을 정한 뒤 나머지에 적용하는 순서를 유지할 것.
2. NOTICE/LOGIN 포함 전체에 대해 Docker+curl 기능 테스트를 한 번에 몰아서 진행(사용자가
   기능 테스트는 나중에 한 번에 처리하겠다고 명시함).

