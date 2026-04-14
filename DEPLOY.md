# 시놀로지 NAS 배포 가이드

## 전체 흐름

```
로컬 코드 수정
    ↓
git push → GitHub
    ↓
GitHub Actions 자동 실행
  1. Maven 빌드
  2. Docker 이미지 생성
  3. GHCR(GitHub Container Registry) 푸시
    ↓
NAS SSH 접속
  4. 최신 이미지 Pull
  5. 컨테이너 재시작
```

---

## 1단계: GitHub 저장소 설정

### 1-1. 저장소 생성 후 코드 푸시
```bash
git init
git remote add origin https://github.com/{your-username}/hitel-board.git
git add .
git commit -m "초기 커밋"
git push -u origin main
```

### 1-2. GitHub Secrets 등록
저장소 → Settings → Secrets and variables → Actions → New repository secret

| Secret 이름     | 값 설명                              |
|----------------|--------------------------------------|
| `NAS_HOST`     | NAS IP (예: 192.168.1.100)           |
| `NAS_USER`     | NAS SSH 사용자 (예: admin)           |
| `NAS_PASSWORD` | NAS SSH 비밀번호                     |
| `NAS_SSH_PORT` | NAS SSH 포트 (기본: 22)              |
| `GHCR_TOKEN`   | GitHub Personal Access Token (아래 참고) |

#### GHCR_TOKEN 발급
GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic)
→ New token → 권한: `write:packages`, `read:packages` 체크 → 생성

---

## 2단계: 시놀로지 NAS 설정

### 2-1. SSH 활성화
DSM → 제어판 → 터미널 및 SNMP → SSH 서비스 활성화

### 2-2. Docker 패키지 설치
DSM → 패키지 센터 → Docker 검색 후 설치

### 2-3. NAS SSH 접속
```bash
ssh admin@192.168.1.100 -p 22
```

### 2-4. 배포 디렉토리 생성
```bash
mkdir -p /volume1/docker/hitel-board/{data/mariadb,logs,init}
```

### 2-5. .env 파일 생성
```bash
cat > /volume1/docker/hitel-board/.env << 'ENV'
GITHUB_REPOSITORY_OWNER=your-github-username
DB_ROOT_PASSWORD=your_root_password
DB_USERNAME=hiteluser
DB_PASSWORD=your_db_password
ENV
```

### 2-6. 초기 스키마 복사
```bash
# docker/init/01_schema.sql 을 NAS에 복사 (SCP 또는 직접 작성)
scp docker/init/01_schema.sql admin@192.168.1.100:/volume1/docker/hitel-board/init/
```

---

## 3단계: 첫 배포

GitHub Actions 탭 → "Build & Deploy to Synology NAS" → Run workflow

또는 `main` 브랜치에 push 하면 자동 실행

---

## 4단계: 확인

```bash
# NAS에서 컨테이너 상태 확인
docker ps
docker logs hitel-board

# 접속 확인
curl http://192.168.219.2:8080
```

브라우저: `http://192.168.219.2:8080`

---

## DB 데이터 임포트 (게시판 SQL)

컨테이너가 실행 중인 상태에서:
```bash
# NAS SSH 접속 후
docker exec -i hitel-mariadb mariadb -u hitel_db -p !!002013pK \
  < /path/to/fanclub_boards_mariadb.sql
```

---

## 자주 쓰는 명령어

```bash
# NAS에서 수동 재시작
cd /volume1/docker/hitel-board
docker compose restart hitel-board

# 로그 확인
docker logs -f hitel-board

# 완전 중지 (DB 포함)
docker compose down

# 이미지 포함 완전 삭제
docker compose down --rmi all
```
