# 레슨 08. 관측과 배포

> **요약** (기준일 2026-11-29)
>
> - Actuator 엔드포인트 4개(health, info, metrics, prometheus)를 노출합니다. 상태 확인은 토큰 없이 허용하고 지표 조회는 `SCOPE_ADMIN` 권한이 필요합니다.
> - 강의별 등록 수 카운터 `solvelog.solves.registered`와 HTTP 응답 시간 백분위(0.5, 0.95)를 Prometheus 형식으로 출력합니다. 카운터 이름 끝의 `.created`는 Prometheus 이름에서 제거됩니다.
> - 실행 가능 jar는 87,162,854 바이트이고 계층 4개로 분리됩니다. 컨테이너 이미지 크기는 Docker 미실행으로 미측정입니다.
>
> | 항목 | 값 | 비교 기준 |
> | --- | --- | --- |
> | 실행 가능 jar 크기 | 87,162,854 바이트 (83.1 MiB) | 6단계 코드 61,962,098 바이트 (59.1 MiB) |
> | 시작 시간 (`java -jar`, JDK 17) | 2.795~3.091초 | 6단계 코드 1.806~2.069초 |
> | 라이브러리 | Micrometer 1.18.0, Prometheus 클라이언트 1.10.0 | Spring Boot 4.2.0 BOM 관리 버전 |
> | 레슨 테스트 | `ObservabilityTest` 4개, 퀴즈 검증 2개 | 2026-11-29 통과 |
>
> **다음 작업**: 그림 오른쪽 위 3개 지표 이름의 변환 규칙을 2절 표와 대조하십시오.

![관측 엔드포인트와 배포 산출물](../images/08-observability-deploy.svg)

## 1. Actuator: 노출 범위와 접근 규칙

**1-1. `management.endpoints.web.exposure.include`에 지정한 엔드포인트만 HTTP로 노출됩니다.** 목록에 없는 `/actuator/env`, `/actuator/beans`는 ADMIN 토큰으로 요청해도 404입니다. 접근 규칙은 레슨 04의 `SecurityConfig`에서 지정합니다.

| 경로 | 토큰 없음 | scope `USER` | scope `ADMIN` |
| --- | --- | --- | --- |
| `/actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness` | 200 | 200 | 200 |
| `/actuator/prometheus`, `/actuator/metrics/{이름}` | 401 | 403 | 200 |
| `/actuator/env` | 401 | 403 | 404 |

**1-2. 상태 확인 응답은 `status`만 포함합니다.** `show-details` 기본값이 `never`이므로 DB, 디스크 항목(`components`)을 출력하지 않습니다. `management.endpoint.health.probes.enabled=true`로 Kubernetes 활성 상태(`liveness`), 준비 상태(`readiness`) 경로를 추가했습니다.

```text
$ curl -s localhost:8080/actuator/health
{"groups":["liveness","readiness"],"status":"UP"}
```

**1-3. 기본 프로파일은 Redis 상태 확인 항목을 끕니다(`management.health.redis.enabled=false`).** Redis 의존성이 있으면 상태 확인에 Redis 항목이 추가되고, Redis가 실행 중이지 않으면 그 항목은 DOWN입니다. 캐시 저장소가 Caffeine인 기본 프로파일에서 Redis 상태는 서비스 상태와 무관합니다.

## 2. Micrometer 지표: 등록 수, 응답 시간 백분위

**2-1. [`SolveService.kt`](../src/main/kotlin/solvelog/solve/SolveService.kt)의 `create`는 INSERT 후 강의별 카운터를 증가시킵니다.** 태그 `lecture`의 값은 최대 37개(`0x00`~`0x1F`, `A`~`E`)입니다. 태그 값마다 시계열 1개가 생성되므로 id처럼 값 범위가 넓은 항목은 태그로 쓰지 않습니다.

```kotlin
val saved = repository.save(request.toEntity(clock.instant())).toResponse()
meterRegistry.counter("solvelog.solves.registered", "lecture", request.lecture).increment()
```

**2-2. 응답 시간 백분위는 `management.metrics.distribution.percentiles.http.server.requests=0.5,0.95`로 추가합니다.** 서버에서 계산한 백분위이므로 서버 인스턴스 여러 대의 값을 합산할 수 없습니다. 합산이 필요하면 히스토그램 구간(`percentiles-histogram`)을 출력하고 Prometheus에서 계산합니다.

**2-3. Micrometer 이름은 Prometheus 출력에서 아래 규칙으로 바뀝니다.** `ObservabilityTest`, `QuizAnswersTest` 레슨 08의 결과입니다.

| Micrometer 이름 | Prometheus 이름 | 규칙 |
| --- | --- | --- |
| `solvelog.solves.registered` (카운터) | `solvelog_solves_registered_total` | 점은 밑줄, 카운터는 `_total` |
| `http.server.requests` (타이머) | `http_server_requests_seconds{quantile="0.95"}` | 시간 단위 `_seconds` |
| `demo.jobs.created` (카운터) | `demo_jobs_total` | `_created` 접미사 제거 |

**2-4. OpenMetrics 형식은 `_created`를 카운터 생성 시각 샘플의 접미사로 사용합니다.** 2026-11-29 Prometheus 클라이언트 1.10.0에서 `demo.jobs.created` 카운터는 `demo_jobs_total`로 출력되었습니다. 처음에 `solvelog.solves.created`로 작성한 카운터가 `solvelog_solves_total`로 출력되어 이름을 `registered`로 바꾸었습니다.

```text
$ curl -s localhost:8080/actuator/prometheus -H "Authorization: Bearer $ADMIN_TOKEN" | grep solvelog_
solvelog_solves_registered_total{lecture="0x09"} 2.0
```

## 3. 배포 산출물: 실행 가능 jar와 계층

**3-1. `./gradlew :stage-07-spring-boot-deep:bootJar`의 결과는 `build/libs/stage-07-spring-boot-deep.jar`입니다.** 6단계 코드 대비 25,200,756 바이트 증가했습니다. Security, Actuator, Redis 클라이언트(Lettuce, Netty), Kotlin JDSL, 코루틴 의존성이 추가되었습니다.

**3-2. `java -Djarmode=tools -jar app.jar extract --layers --launcher`는 jar를 계층 4개로 분리합니다.** 2026-11-29 JDK 21.0.4로 실행한 결과입니다. 분리한 디렉터리에서 `java org.springframework.boot.loader.launch.JarLauncher`로 서버가 시작되는 것을 확인했습니다.

| 계층 | 크기 (`du -sk`) | 변경 빈도 |
| --- | --- | --- |
| `dependencies` | 85,068 KB | 의존성 버전 변경 시 |
| `spring-boot-loader` | 628 KB | Spring Boot 버전 변경 시 |
| `snapshot-dependencies` | 0 KB | SNAPSHOT 의존성 없음 |
| `application` | 340 KB | 코드 변경마다 |

**3-3. 모듈의 `Dockerfile`은 계층을 COPY 4회로 나눕니다.** 코드만 바꾸면 Docker 빌드 캐시로 `dependencies` 계층을 재사용하고 `application` 계층만 다시 만듭니다. 빌드 컨텍스트는 저장소 루트이고, `Dockerfile.dockerignore`가 jar와 `problems.json`만 전송합니다. 이미지 빌드는 Docker 미실행으로 확인하지 못했습니다.

```bash
./gradlew :stage-07-spring-boot-deep:bootJar
docker build -f stage-07-spring-boot-deep/Dockerfile -t solvelog:7-layered .
docker run --rm -p 8080:8080 solvelog:7-layered
```

**3-4. `bootBuildImage`는 Dockerfile 없이 Cloud Native Buildpacks로 이미지를 만듭니다.** `build.gradle.kts`에서 이미지 이름 `solvelog:7`, JDK 버전 21(`BP_JVM_VERSION`)을 지정했습니다. Docker 데몬이 필요하므로 실행하지 않았습니다. Buildpacks 이미지에는 `problems.json`이 없으므로 최근 기록 API의 제목은 빈 값입니다(`ProblemCatalog` 경고 로그 1줄).

```bash
./gradlew :stage-07-spring-boot-deep:bootBuildImage
docker image ls solvelog
```

## 4. 시작 시간: 6단계와 7단계

**4-1. 시작 시간은 로그 `Started SolvelogApplicationKt in N seconds`의 값입니다.** 각 jar를 5회 실행했고 포트는 `--server.port=0`, 작업 디렉터리는 모듈 폴더입니다.

| 조건 | 6단계 코드 jar | 7단계 jar |
| --- | --- | --- |
| JDK 17.0.14, `java -jar` | 1.806~2.069초 (중앙값 1.847) | 2.795~3.091초 (중앙값 2.917) |
| JDK 21.0.4, `java -jar` | 미측정 | 2.927~3.115초 |
| JDK 21.0.4, 계층 분리 후 `JarLauncher` | 미측정 | 3.033~3.609초 |

## 5. 측정 비교: 이미지 크기, 시작 시간

| 항목 | 변경 전 | 변경 후 | 측정 조건 |
| --- | --- | --- | --- |
| 실행 가능 jar 크기 | 61,962,098 바이트 | 87,162,854 바이트 | `bootJar`, 6단계 코드 복사 직후와 비교 |
| 시작 시간 | 1.806~2.069초 | 2.795~3.091초 | JDK 17.0.14, `java -jar`, 5회 |
| 지표 노출 | 없음 | 4개 엔드포인트, 사용자 지표 1개 | `ObservabilityTest` |
| Dockerfile 이미지 크기 | 미측정 | 미측정 | Docker 필요, 측정 절차 5-1절 |
| `bootBuildImage` 이미지 크기 | 미측정 | 미측정 | Docker 필요, 측정 절차 5-1절 |
| 컨테이너 시작 시간 | 미측정 | 미측정 | Docker 필요, 측정 절차 5-1절 |

**5-1. 이미지 크기와 컨테이너 시작 시간은 Docker 실행 환경에서 아래 순서로 측정하십시오.**

1. 3-3절 명령으로 `solvelog:7-layered`, 3-4절 명령으로 `solvelog:7`을 빌드하십시오.
2. `docker image ls solvelog`의 `SIZE` 값을 기록하십시오.
3. `docker run --rm solvelog:7-layered`를 3회 실행하고 로그의 `Started SolvelogApplicationKt in` 값을 기록하십시오.

## 6. Java Spring과 비교: 지표 코드

| 항목 | Java | Kotlin |
| --- | --- | --- |
| 카운터 증가 | `meterRegistry.counter("name", "lecture", lecture).increment();` | 같은 API |
| 태그 값 null 처리 | null 전달 시 예외, 호출 측 검사 | 매개변수 타입 `String`으로 null 차단 |
| Actuator 설정 | 같은 속성 | 같은 속성 |
| 이미지 빌드 | `bootBuildImage`, Dockerfile | 같음 |

## 7. 퀴즈

**Q1.** 토큰 없이 `GET /actuator/health`를 요청하면 응답 코드와 본문 필드는 무엇입니까?

<details><summary>정답</summary>

200이고 본문은 `status`와 `groups`만 포함합니다. `show-details` 기본값이 `never`이므로 `components`가 없습니다.

</details>

**Q2.** 카운터 `solvelog.solves.registered`(태그 `lecture=0x0C`)의 Prometheus 이름은 무엇입니까?

<details><summary>정답</summary>

`solvelog_solves_registered_total{lecture="0x0C"}`입니다. 점은 밑줄로 바뀌고 카운터는 `_total`이 붙습니다.

</details>

**Q3.** ADMIN 토큰으로 `GET /actuator/env`를 요청하면 응답 코드는 무엇입니까?

<details><summary>정답</summary>

404입니다. `env`는 노출 목록에 없으므로 엔드포인트가 HTTP 경로로 등록되지 않습니다.

</details>

## 8. 흔한 실수

| 실수 | 결과 | 수정 |
| --- | --- | --- |
| 카운터 이름을 `.created`로 끝냄 | Prometheus 이름에서 `_created` 제거 (`demo_jobs_total`) | `.registered` 등 다른 이름 |
| 태그 값에 id 사용 | id 100개면 시계열 100개 | 값 범위가 작은 항목만 태그로 사용 |
| Redis 의존성이 있는 앱을 Redis 없이 실행하고 상태 확인 항목 유지 | Redis 항목 DOWN | 사용하지 않는 프로파일에서 `management.health.redis.enabled=false` |

## 9. 연습 과제

| 과제 | 기대 결과 |
| --- | --- |
| `management.endpoint.health.show-details=when-authorized` 지정 후 ADMIN 토큰으로 상태 확인 요청 | `components`에 `db`, `diskSpace` 항목 표시 |
| CSV 가져오기 행 수 카운터 `solvelog.import.lines` 추가 | 3행 CSV 등록 후 `solvelog_import_lines_total 3.0` |
| Docker 실행 환경에서 5-1절 측정 | 5절 표의 미측정 칸 기록 |

## 10. 다음 작업

| 작업 | 기한 | 담당 |
| --- | --- | --- |
| `bootRun` 실행 후 `/actuator/health`, `/actuator/prometheus` 요청 | 2027-04-17 | 학습자 |
| Docker 실행 환경에서 5-1절 측정, 결과 기록 | 2027-04-18 | 학습자 |
| [단계 README](../README.md) 완료 조건 확인, 20주 회고 작성 | 2027-04-18 | 학습자 |
