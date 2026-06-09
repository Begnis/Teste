package com.example.bancodigital.config;

import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/* ═══════════════════════════════════════════════════════
   Jackson — Hibernate6Module
   Evita ConcurrentModificationException ao serializar
   coleções lazy-loaded do Hibernate para JSON.
 ═══════════════════════════════════════════════════════ */
@Configuration
class JacksonConfig {
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer hibernateModule() {
        return builder -> builder.modulesToInstall(new Hibernate6Module());
    }
}

/* ═══════════════════════════════════════════════════════
   Swagger / OpenAPI — metadados da documentação
 ═══════════════════════════════════════════════════════ */
@Configuration
class SwaggerConfig {
    @Bean
    public OpenAPI openApiConfig() {
        return new OpenAPI().info(
            new Info()
                .title("Banco Digital API")
                .version("1.0.0")
                .description("API REST para transferências entre contas, consulta de extrato e histórico de transações.")
                .contact(new Contact().name("Equipe Banco Digital"))
        );
    }
}

/* ═══════════════════════════════════════════════════════
   Tratamento global de exceções
   Converte exceções de negócio em respostas HTTP limpas.
 ═══════════════════════════════════════════════════════ */
@RestControllerAdvice
class ManipuladorGlobalDeExcecoes {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> naoEncontrado(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> regraDeNegocio(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
            .body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> argumentoInvalido(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> erroGeral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("erro", ex.getMessage()));
    }
}
