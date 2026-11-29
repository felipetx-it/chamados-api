package com.empresa.chamados.repository;

import com.empresa.chamados.model.Chamado;
import com.empresa.chamados.model.Prioridade;
import com.empresa.chamados.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository do Spring Data JPA para {@link Chamado}.
 * Os métodos de consulta são derivados a partir do nome (query derivation),
 * sem precisar escrever SQL/JPQL manualmente.
 */
public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    List<Chamado> findBySetorIgnoreCase(String setor);

    List<Chamado> findByPrioridade(Prioridade prioridade);

    List<Chamado> findByTituloContainingIgnoreCase(String texto);

    List<Chamado> findByPrioridadeAndStatusNot(Prioridade prioridade, Status status);

    long countByStatus(Status status);
}
