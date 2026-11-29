package com.empresa.chamados.controller;

import com.empresa.chamados.dto.ChamadoRequestDTO;
import com.empresa.chamados.dto.ChamadoResponseDTO;
import com.empresa.chamados.dto.ResumoStatus;
import com.empresa.chamados.model.Chamado;
import com.empresa.chamados.model.Prioridade;
import com.empresa.chamados.model.Status;
import com.empresa.chamados.repository.ChamadoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Controller REST de /chamados.
 *
 * Agora todas as operações usam o {@link ChamadoRepository} (Spring Data JPA),
 * que acessa o PostgreSQL. A conversão para/de JSON passa pelos DTOs.
 */
@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoRepository repository;

    public ChamadoController(ChamadoRepository repository) {
        this.repository = repository;
    }

    // GET /chamados
    @GetMapping
    public List<ChamadoResponseDTO> listar() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(ChamadoResponseDTO::fromEntity)
                .toList();
    }

    // GET /chamados/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        Chamado chamado = repository.findById(id).orElse(null);
        if (chamado == null) {
            return naoEncontrado(id);
        }
        return ResponseEntity.ok(ChamadoResponseDTO.fromEntity(chamado));
    }

    // GET /chamados/setor?nome=financeiro
    @GetMapping("/setor")
    public List<ChamadoResponseDTO> filtrarPorSetor(@RequestParam String nome) {
        return repository.findBySetorIgnoreCase(nome.trim()).stream()
                .map(ChamadoResponseDTO::fromEntity)
                .toList();
    }

    // GET /chamados/prioridade?nivel=alta
    @GetMapping("/prioridade")
    public ResponseEntity<?> filtrarPorPrioridade(@RequestParam String nivel) {
        Prioridade prioridade;
        try {
            prioridade = Prioridade.valueOf(nivel.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "erro", "Prioridade inválida: " + nivel + ". Use BAIXA, MEDIA ou ALTA."));
        }
        return ResponseEntity.ok(repository.findByPrioridade(prioridade).stream()
                .map(ChamadoResponseDTO::fromEntity)
                .toList());
    }

    // GET /chamados/busca?texto=impressora
    @GetMapping("/busca")
    public List<ChamadoResponseDTO> buscarPorTitulo(@RequestParam String texto) {
        return repository.findByTituloContainingIgnoreCase(texto.trim()).stream()
                .map(ChamadoResponseDTO::fromEntity)
                .toList();
    }

    // GET /chamados/criticos
    @GetMapping("/criticos")
    public List<ChamadoResponseDTO> criticos() {
        return repository.findByPrioridadeAndStatusNot(Prioridade.ALTA, Status.RESOLVIDO).stream()
                .map(ChamadoResponseDTO::fromEntity)
                .toList();
    }

    // GET /chamados/resumo
    @GetMapping("/resumo")
    public ResumoStatus resumo() {
        int abertos = (int) repository.countByStatus(Status.ABERTO);
        int emAndamento = (int) repository.countByStatus(Status.EM_ANDAMENTO);
        int resolvidos = (int) repository.countByStatus(Status.RESOLVIDO);
        int total = (int) repository.count();
        return new ResumoStatus(abertos, emAndamento, resolvidos, total);
    }

    // POST /chamados
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody ChamadoRequestDTO dto) {
        String erro = validar(dto);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        Chamado salvo = repository.save(montar(new Chamado(), dto));
        URI location = URI.create("/chamados/" + salvo.getId());
        return ResponseEntity.created(location).body(ChamadoResponseDTO.fromEntity(salvo));
    }

    // PUT /chamados/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody ChamadoRequestDTO dto) {
        Chamado existente = repository.findById(id).orElse(null);
        if (existente == null) {
            return naoEncontrado(id);
        }
        String erro = validar(dto);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        Chamado salvo = repository.save(montar(existente, dto));
        return ResponseEntity.ok(ChamadoResponseDTO.fromEntity(salvo));
    }

    // DELETE /chamados/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return naoEncontrado(id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> corpoInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "erro", "Corpo da requisição inválido. Verifique o JSON e os valores de 'prioridade' (BAIXA, MEDIA, ALTA) e 'status' (ABERTO, EM_ANDAMENTO, RESOLVIDO)."));
    }

    private ResponseEntity<?> naoEncontrado(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Chamado " + id + " não encontrado."));
    }

    private String validar(ChamadoRequestDTO dto) {
        if (dto.titulo() == null || dto.titulo().isBlank()
                || dto.solicitante() == null || dto.solicitante().isBlank()
                || dto.setor() == null || dto.setor().isBlank()) {
            return "Os campos 'titulo', 'solicitante' e 'setor' são obrigatórios.";
        }
        return null;
    }

    private Chamado montar(Chamado chamado, ChamadoRequestDTO dto) {
        chamado.setTitulo(dto.titulo().trim());
        chamado.setSolicitante(dto.solicitante().trim());
        chamado.setSetor(dto.setor().trim());
        chamado.setPrioridade(dto.prioridade() != null
                ? dto.prioridade()
                : (chamado.getPrioridade() != null ? chamado.getPrioridade() : Prioridade.BAIXA));
        chamado.setStatus(dto.status() != null
                ? dto.status()
                : (chamado.getStatus() != null ? chamado.getStatus() : Status.ABERTO));
        return chamado;
    }
}
