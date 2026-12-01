# 리뷰 프로젝트 개발 서버 연결

개발 서버 `seulgae-lab-dev`의 PostgreSQL을 사용합니다. DB와 스키마 이름은 모두 `review`입니다. `review_owner`는 DB와 스키마를 소유하고, 앱은 `review_admin`으로 접속합니다.

## 1. 서버에서 DB와 역할 생성

Windows의 프로젝트 루트에서 초기화 SQL을 복사하고 개발 서버에 접속합니다.

```powershell
scp .\deploy\dev\bootstrap-db.sql dev:review-bootstrap-db.sql
ssh dev
```

서버에서 PostgreSQL 관리자 역할로 기존 DB와 리뷰 역할을 확인합니다.

```bash
hostname
sudo docker exec -it -u postgres postgresql psql -X -U postgres -d postgres -c '\l review'
sudo docker exec -it -u postgres postgresql psql -X -U postgres -d postgres -c '\du review_*'
```

리뷰 DB와 역할이 아직 없으면 최초 한 번 실행합니다. `\password` 프롬프트에서 `review_admin` 비밀번호를 설정하세요. SQL은 첫 오류에서 중단하므로, 중간에 실패했다면 이미 생성된 DB와 역할을 확인하고 빠진 단계부터 실행합니다.

```bash
sudo docker cp "$HOME/review-bootstrap-db.sql" postgresql:/tmp/review-bootstrap-db.sql
sudo docker exec -it -u postgres postgresql psql -X -U postgres -d postgres -f /tmp/review-bootstrap-db.sql
sudo docker exec -it -u postgres postgresql psql -X -U postgres -d review -c '\dn+ review'
```

리뷰 목록을 테스트하려면 review DB에 접속한 상태에서 [샘플 테이블 SQL](../deploy/dev/create-sample-table.sql)을 한 번 실행하세요. 앱 시작 시 테이블을 생성하는 단계는 없습니다.

## 2. Windows에서 연결 및 실행

프로젝트 루트에서 다음 환경변수를 설정합니다. `Read-Host -MaskInput`에는 PowerShell 7이 필요합니다.

```powershell
$env:DB_URL = 'jdbc:postgresql://192.168.250.10:5432/review?currentSchema=review'
$env:DB_USERNAME = 'review_admin'
$env:DB_PASSWORD = Read-Host 'review_admin password' -MaskInput
mvn spring-boot:run
```

### IntelliJ에서 실행

루트의 `pom.xml`을 Maven 프로젝트로 열고 프로젝트 SDK를 JDK 17로 설정합니다. 프로젝트 루트에서 PowerShell 7로 비밀번호 파일을 한 번 만듭니다.

```powershell
New-Item -ItemType Directory -Force .review-secrets | Out-Null
$reviewPassword = Read-Host 'review_admin password' -MaskInput
Set-Content -LiteralPath .review-secrets/DB_PASSWORD -Value $reviewPassword -Encoding utf8 -NoNewline
Remove-Variable reviewPassword
```

실행 구성에서 **ReviewApplication (DEV)**를 선택하고 Run 또는 Debug를 누릅니다. 이 구성은 저장소 루트의 `.run`에 있고, Spring Boot가 `.review-secrets/DB_PASSWORD`를 읽습니다. 기본 API 주소는 `127.0.0.1:8081`입니다. 포트가 사용 중이면 실행 구성의 환경변수에 `SERVER_PORT`를 지정하세요.

## 3. DB 및 API 확인

별도 PowerShell 창에서 실행합니다.

```powershell
Invoke-RestMethod 'http://127.0.0.1:8081/actuator/health'
Invoke-RestMethod 'http://127.0.0.1:8081/api/v1/reviews' | ConvertTo-Json -AsArray
```

브라우저에서 [리뷰 목록](http://127.0.0.1:8081/reviews)을 열면 같은 데이터를 JSP 화면에서 확인할 수 있습니다. 정상이라면 상태는 `UP`이고 목록에 `첫 번째 샘플 리뷰`가 포함됩니다.

서버에서 앱을 직접 실행하려면 동일한 환경변수 세 개를 설정한 뒤 저장소 루트에서 JDK 17과 Maven으로 `mvn spring-boot:run`을 실행합니다. JDBC 주소는 서버에서 접속 가능한 PostgreSQL 주소를 사용하세요.
