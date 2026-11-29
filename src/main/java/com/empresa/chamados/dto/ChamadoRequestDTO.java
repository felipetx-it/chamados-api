package com.empresa.chamados.dto;

import com.empresa.chamados.model.Prioridade;
import com.empresa.chamados.model.Status;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO de entrada, usado no cadastro (POST) e na atualização (PUT).
 * Não contém o "id": ele é gerado pelo banco no cadastro e vem da URL na atualização.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ChamadoRequestDTO(
        String titulo,
        String solicitante,
        String setor,
        Prioridade prioridade,
        Status status) {
}
