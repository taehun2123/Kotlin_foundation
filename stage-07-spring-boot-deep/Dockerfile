# 레슨 08: 계층 분리 컨테이너 이미지
# - 준비: 저장소 루트에서 ./gradlew :stage-07-spring-boot-deep:bootJar
# - 빌드: docker build -f stage-07-spring-boot-deep/Dockerfile -t solvelog:7-layered .
# - 실행: docker run --rm -p 8080:8080 solvelog:7-layered
# - 빌드 컨텍스트: 저장소 루트 (problems.json 복사), 포함 파일은 Dockerfile.dockerignore
FROM eclipse-temurin:21-jre AS extract
WORKDIR /build
COPY stage-07-spring-boot-deep/build/libs/stage-07-spring-boot-deep.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

FROM eclipse-temurin:21-jre
RUN useradd --system --uid 1001 solvelog
WORKDIR /app
# 변경 빈도가 낮은 계층부터 복사: 코드만 바꾸면 application 계층만 다시 생성
COPY --from=extract /build/extracted/dependencies/ ./
COPY --from=extract /build/extracted/spring-boot-loader/ ./
COPY --from=extract /build/extracted/snapshot-dependencies/ ./
COPY --from=extract /build/extracted/application/ ./
COPY .vitepress/data/problems.json data/problems.json
ENV SOLVELOG_IMPORT_PROBLEMS_FILE=/app/data/problems.json
USER solvelog
EXPOSE 8080
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
