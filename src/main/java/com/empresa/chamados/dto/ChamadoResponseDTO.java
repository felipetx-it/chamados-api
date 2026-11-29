package com.empresa.chamados.dto;

import com.empresa.chamados.model.Chamado;
import com.empresa.chamados.model.Prioridade;
import com.empresa.chamados.model.Status;

/**
 * DTO de saída, usado nas respostas da API.
 * Mantém o mesmo contrato JSON dos endpoints do Trabalho 01
 * (id, titulo, solicitante, setor, prioridade, status).
 */
public record ChamadoResponseDTO(
        Long id,
        String titulo,
        String solicitante,
        String setor,
        Prioridade prioridade,
        Status status) {

    public static ChamadoResponseDTO fromEntity(Chamado chamado) {
        return new ChamadoResponseDTO(
                chamado.getId(),
                chamado.getTitulo(),
                chamado.getSolicitante(),
                chamado.getSetor(),
                chamado.getPrioridade(),
                chamado.getStatus());
    }
}
