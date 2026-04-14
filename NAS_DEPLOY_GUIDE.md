# 시놀로지 NAS 배포 가이드

## 전체 흐름

```
로컬 개발 → git push → GitHub Actions → ghcr.io 이미지 빌드/푸시 → SSH → NAS Docker 재시작
```

---

## 1. 시놀로지 NAS 사전 준비

### 1-1. Docker 패키지 설치
- DSM → 패키지 센터 → **Container Manager** 설치

### 1-2. SSH 활성화
- DSM → 제어판 → 터미널 및 SNMP → **SSH 서비스 활성화** 체크
- 포트: 기본 22 (보안상 변경 권장, 예: 2222)

### 1-3. NAS에 SSH 접속 후 배포 디렉토리 생성
```bash
mkdir -p /volume1/docker/hitel-board/init
```

### 1-4. docker-compose.yml 및 .env 파일 NAS에 업로드
```bash
# 로컬 PC에서 실행 (scp 또는 FileStation 사용)
scp docker/docker-compose.yml  lcorea@192.168.0.4:/volume1/docker/hitel-board/
scp docker/init/01_schema.sql  lcorea@192.168.0.4:/volume1/docker/hitel-board/init/
```

### 1-5. NAS에 .env 파일 생성
```bash
# NAS SSH 접속 후
cd /volume1/docker/hitel-board
cat > .env << 'ENV'
GITHUB_REPOSITORY_OWNER=lcorea81-lee
DB_ROOT_PASSWORD=!!002013pK
DB_USERNAME=hitel_db
DB_PASSWORD=!!002013pK
ENV
```

---

## 2. GitHub 저장소 설정

### 2-1. Repository Secrets 등록
**GitHub 저장소 → Settings → Secrets and variables → Actions → New repository secret**

| Secret 이름     | 값 설명                        |
|----------------|-------------------------------|
| `NAS_HOST`     | NAS IP 주소 (예: 192.168.1.10) |
| `NAS_USER`     | NAS 관리자 계정 (예: admin)     |
| `NAS_PASSWORD` | NAS SSH 비밀번호                |
| `NAS_SSH_PORT` | SSH 포트 (기본: 22)             |

> `GITHUB_TOKEN`은 자동 제공되므로 별도 등록 불필요

### 2-2. GitHub Packages 공개 설정 (선택)
- GitHub → Settings → Packages → 이미지 공개/비공개 설정

---

## 3. 최초 배포

```bash
# 로컬에서
git init
git remote add origin https://github.com/lcorea81-lee/hitel-board.git
git add .
git commit -m "initial commit"
git push origin main
```

→ GitHub Actions가 자동으로 빌드 후 NAS에 배포됩니다.

---

## 4. 이후 배포 (자동)

```bash
# 코드 수정 후
git add .
git commit -m "변경 내용"
git push origin main
# → 자동으로 빌드 → NAS 배포
```

---

## 5. 수동 배포

GitHub → Actions 탭 → **Build & Deploy to Synology NAS** → **Run workflow**

---

## 6. NAS에서 직접 관리

```bash
# NAS SSH 접속 후
cd /volume1/docker/hitel-board

# 로그 확인
docker logs -f hitel-board

# 컨테이너 상태
docker ps

# 수동 재시작
docker-compose restart hitel-board

# 완전 재생성
docker-compose down && docker-compose up -d
```

---

## 7. 포트 포워딩 (외부 접속 시)

공유기 관리 페이지에서:
- 외부 포트 `8080` → NAS IP : `8080` 포워딩

또는 Synology **Reverse Proxy** (HTTPS 적용 권장):
- DSM → 제어판 → 응용 프로그램 포털 → 역방향 프록시

---

## 8. 게시판 DB 데이터 임포트

```bash
# NAS SSH에서 직접 실행
docker exec -i hitel-mariadb \
  mysql -u hiteluser -p hiteldb < /volume1/data/fanclub_boards_mariadb.sql
```

---

## 트러블슈팅

| 증상 | 해결 |
|------|------|
| Actions에서 SSH 연결 실패 | NAS 방화벽 확인, SSH 포트 확인 |
| 이미지 Pull 실패 | `GITHUB_TOKEN` 권한 확인, 패키지 공개 설정 |
| DB 연결 실패 | `.env` 비밀번호 확인, mariadb 컨테이너 상태 확인 |
| 포트 충돌 | `docker ps -a`로 기존 컨테이너 확인 후 제거 |

---

## 오류 해결: denied: installation not allowed to Create organization package

### 원인
`github.repository_owner`가 **조직(Organization)** 계정명을 반환할 경우,
조직 패키지 생성 권한이 없어서 발생합니다.

### 해결 방법

#### 1. GHCR_TOKEN 시크릿 추가 (필수)
NAS에서 ghcr.io 로그인 시 `GITHUB_TOKEN` 대신 **PAT(Personal Access Token)** 사용.

**GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic)**
- `write:packages` 체크
- `read:packages` 체크
- `delete:packages` 체크 (선택)

생성한 토큰을 **Repository Secret**에 `GHCR_TOKEN` 이름으로 등록.

#### 2. 패키지 공개 설정 확인
배포 후 이미지가 생성되면:
- **GitHub → 프로필 → Packages → hitel-board → Package settings**
- Visibility: `Private` → `Public` 변경 (또는 NAS에서 토큰 로그인 유지)

#### 3. 워크플로우 변경 내용
- `github.repository_owner` → `github.actor` (항상 개인 계정)
- NAS 배포 시 `GHCR_TOKEN` 사용 (PAT)
