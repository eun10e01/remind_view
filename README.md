# 리마인드뷰 (Remind View)

유튜브 영상을 보고 떠오른 생각을 기록하고, 다른 사람과 공유하는 Java 데스크톱 서비스

영상을 시청한 뒤 쉽게 잊히는 생각과 감상을 유튜브 URL과 함께 남길 수 있습니다. 공개한 기록을 바탕으로 댓글, 좋아요, 스크랩, 팔로우 등 사용자 간 교류를 지원합니다.

## 주요 기능

| 구분 | 기능 |
| --- | --- |
| 회원 | 회원가입, 로그인, 로그아웃, 사용자 정보 조회 |
| 영상 기록 | 유튜브 URL·제목·내용·공개 여부를 포함한 기록 작성, 조회, 수정, 삭제 |
| 탐색 | 공개 기록 목록, 제목 키워드 검색, 내 기록 조회 |
| 댓글 | 댓글 작성·조회·수정·삭제, 작성자 권한 검증 |
| 좋아요·스크랩 | 등록/취소 토글, 좋아요 수 및 스크랩 목록 조회 |
| 사용자 관계 | 프로필 조회, 팔로우·언팔로우, 팔로워·팔로잉 목록 |
| 알림 | 댓글·팔로우 알림, 목록 조회, 읽음 처리 및 관련 화면 이동 |

## 기술 스택

| 영역 | 기술 |
| --- | --- |
| 언어 | Java (프로젝트 설정: Java 21) |
| GUI | Java Swing, WindowBuilder |
| 네트워크 | TCP Socket |
| 동시 처리 | 클라이언트별 스레드 |
| 데이터베이스 | MariaDB, SQL |
| DB 연동 | JDBC |
| 설계 | 책임 분리, 인터페이스 기반 의존성 분리 |
| 협업 | Git, GitHub |

## 시스템 구조

```text
[Java Swing Client]
  View / Controller
          |
          v
  Network API / NetworkClient
          |
          | TCP Socket
          v
[Java Socket Server]
  ClientHandler (클라이언트별 스레드)
          |
          v
     RequestRouter
          |
          v
        Service
          |
          v
 Repository Interface
          |
          v
       JDBC DAO
          |
          | JDBC
          v
       MariaDB
```

### DB 구성

`sql/schema.sql`에는 **users, content_records, comments, likes, scraps, follows, notifications**의 **7개 테이블**이 정의되어 있습니다.

## 팀원 및 역할

| 팀원 | 담당 영역 | 주요 작업 |
| --- | --- | --- |
| **문희성** | DB·네트워크 | DB 스키마 및 JDBC DAO, 소켓 서버·클라이언트 통신 구조, 요청 라우팅 및 서버 연동 |
| **김서연** | View·Controller | Java Swing 화면, 화면·이벤트 처리 분리, 네트워크 API 연동, 화면 전환과 UI 처리 |
| **김은채** | 메인 기능·로직·QA | 기록·댓글·좋아요·스크랩 관련 로직(domain, repository, service), 권한 및 예외 상황 검토, 기능 테스트 |
| **김서현** | 부가 기능·로직 | 회원가입·로그인, 팔로우·알림 관련 로직(domain, repository, service) |

## 시연 영상 및 개발 기록

### 시연 영상

- **[프로젝트 시연 영상 — 링크 추가 예정](#)**


**UI 와이어프레임:** [Figma에서 보기](https://www.figma.com/design/OHbfrea549FWLc5KFj2VHS/%EB%A6%AC%EB%A7%88%EC%9D%B8%EB%93%9C%EB%B7%B0-%EC%99%80%EC%9D%B4%EC%96%B4%ED%94%84%EB%A0%88%EC%9E%84?node-id=0-1&p=f&t=KvlBGLxnIBamw7T4-0)
