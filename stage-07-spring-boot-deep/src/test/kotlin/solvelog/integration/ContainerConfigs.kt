package solvelog.integration

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.containers.GenericContainer
import org.testcontainers.postgresql.PostgreSQLContainer

// 레슨 07: 컨테이너 Bean
// - @ServiceConnection: 컨테이너 주소, 포트, 계정으로 spring.datasource, spring.data.redis 연결 정보 대체
// - 시작, 종료: Spring 컨텍스트 생명 주기와 동일 (컨텍스트 캐시 공유 시 컨테이너도 공유)
// - postgres:17: Debian 기반 이미지, 데이터베이스 기본 정렬 규칙 en_US.utf8
@TestConfiguration(proxyBeanMethods = false)
class PostgresContainerConfig {
    @Bean
    @ServiceConnection
    fun postgres() = PostgreSQLContainer("postgres:17")
}

// name = "redis": GenericContainer는 이미지 이름으로 연결 종류를 판별할 수 없으므로 지정
@TestConfiguration(proxyBeanMethods = false)
class RedisContainerConfig {
    @Bean
    @ServiceConnection(name = "redis")
    fun redis(): GenericContainer<*> = GenericContainer("redis:7").withExposedPorts(6379)
}
