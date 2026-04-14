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
scp docker/docker-compose.yml  admin@NAS_IP:/volume1/docker/hitel-board/
scp docker/init/01_schema.sql  admin@NAS_IP:/volume1/docker/hitel-board/init/
```

### 1-5. NAS에 .env 파일 생성
```bash
# NAS SSH 접속 후
cd /volume1/docker/hitel-board
cat > .env << 'ENV'
GITHUB_REPOSITORY_OWNER=your-github-username
DB_ROOT_PASSWORD=강한비밀번호
DB_USERNAME=hiteluser
DB_PASSWORD=강한비밀번호2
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
git remote add origin https://github.com/your-username/hitel-board.git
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
  mysql -u hitel_db -p !!002013pK < /volume1/data/fanclub_boards_mariadb.sql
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

---

## 오류 해결: permission denied - docker.sock

### 원인
SSH 로그인 계정이 `docker` 그룹에 속하지 않아 Docker 소켓 접근이 거부됩니다.

### 해결 방법 2가지 중 선택

#### 방법 A: sudo 사용 (권장 — 이미 워크플로우에 적용됨)
NAS에서 SSH 접속 후 아래 명령으로 sudo 비밀번호 없이 docker 명령 실행 허용:

```bash
# NAS SSH 접속 후 root로 실행
sudo synogroup --add docker lcorea    # lcorea 계정을 docker 그룹에 추가
# 또는 직접 sudoers 편집
echo "lcorea ALL=(ALL) NOPASSWD: /usr/local/bin/docker, /usr/local/bin/docker-compose" \
  | sudo tee /etc/sudoers.d/docker-nopasswd
```

#### 방법 B: docker 그룹에 계정 추가 (sudo 불필요)
```bash
# NAS SSH 접속 후
sudo synogroup --add docker lcorea   # admin 자리에 실제 NAS 계정명 입력

# 그룹 적용 확인
id lcorea   # docker 그룹 포함 여부 확인

# SSH 재접속 후 적용됨 (재로그인 필요)
docker ps   # sudo 없이 실행 확인
```

방법 B를 사용하면 `deploy.yml`의 `sudo docker` → `docker` 로 변경해도 됩니다.

### NAS_PASSWORD에 sudo 비밀번호 포함 주의
`appleboy/ssh-action`은 sudo 프롬프트에 자동 응답하지 않으므로
**방법 A의 NOPASSWD 설정이 필수**입니다.

---

## Self-hosted Runner 설치 (SSH 타임아웃 문제 해결)

GitHub Actions의 IP는 수시로 바뀌어 SSH 방화벽 화이트리스트로는 관리가 불가능합니다.
**NAS 안에 Runner를 설치**하면 외부 SSH 연결 없이 NAS가 직접 배포를 처리합니다.

### 구조 변경
```
[기존] GitHub Actions → SSH → NAS  (외부 접속 필요 ❌)
[변경] GitHub Actions → ghcr.io 이미지 푸시
       NAS Runner → 이미지 pull → docker-compose 재시작 ✅
```

---

### 1. Runner 등록 토큰 발급

**GitHub 저장소 → Settings → Actions → Runners → New self-hosted runner**
- OS: Linux / Architecture: x64 선택
- 화면에 표시된 **토큰** 복사 (60분 유효)

---

### 2. NAS에 .runner.env 파일 생성

```bash
# NAS SSH 접속 후
cd /volume1/docker/hitel-board

# Docker 그룹 GID 확인
grep docker /etc/group | cut -d: -f3   # 예: 998

# 환경변수 파일 생성
cat > .runner.env << 'ENV'
GITHUB_OWNER=lcorea81-lee
GITHUB_REPO=hitel-board
RUNNER_TOKEN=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
DOCKER_GID=998
ENV
```

---

### 3. Runner 컨테이너 시작

```bash
cd /volume1/docker/hitel-board
docker-compose -f runner-compose.yml --env-file .runner.env up -d
```

---

### 4. Runner 등록 확인

**GitHub 저장소 → Settings → Actions → Runners**
- `nas-runner` 상태가 **Idle** 이면 정상

---

### 5. 이후 자동 배포

```bash
git push origin main
# → GitHub Actions 빌드 → ghcr.io 푸시
# → NAS Runner가 감지 → pull → docker-compose 재시작
```

### Runner 토큰 만료 시 갱신
토큰은 등록 시 1회만 사용하며 이후 자동 갱신됩니다.
컨테이너가 재시작되면 토큰이 필요하므로 장기 실행 중에는 재시작 최소화 권장.
