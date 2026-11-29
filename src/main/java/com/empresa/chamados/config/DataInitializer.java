package com.empresa.chamados.config;

import com.empresa.chamados.model.Chamado;
import com.empresa.chamados.model.Prioridade;
import com.empresa.chamados.model.Status;
import com.empresa.chamados.repository.ChamadoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Popula o banco com 10 chamados fictícios na primeira execução.
 *
 * Só insere se a tabela estiver vazia, para não duplicar os dados a cada
 * reinício da aplicação (e para demonstrar que a persistência é mantida).
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ChamadoRepository repository;

    public DataInitializer(ChamadoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.save(new Chamado(null, "Computador não liga", "João Silva", "TI", Prioridade.ALTA, Status.ABERTO));
        repository.save(new Chamado(null, "Impressora sem toner", "Maria Souza", "Financeiro", Prioridade.MEDIA, Status.ABERTO));
        repository.save(new Chamado(null, "Rede wifi instável", "Pedro Santos", "TI", Prioridade.ALTA, Status.EM_ANDAMENTO));
        repository.save(new Chamado(null, "Acesso bloqueado ao sistema", "Ana Lima", "RH", Prioridade.ALTA, Status.ABERTO));
        repository.save(new Chamado(null, "Atualização de software", "Carlos Pereira", "Comercial", Prioridade.BAIXA, Status.RESOLVIDO));
        repository.save(new Chamado(null, "Troca de mouse com defeito", "Fernanda Costa", "Operações", Prioridade.BAIXA, Status.RESOLVIDO));
        repository.save(new Chamado(null, "Configuração de e-mail", "Ricardo Alves", "Financeiro", Prioridade.MEDIA, Status.EM_ANDAMENTO));
        repository.save(new Chamado(null, "Impressora não imprime frente e verso", "Juliana Rocha", "Administrativo", Prioridade.MEDIA, Status.ABERTO));
        repository.save(new Chamado(null, "Reset de senha do ERP", "Marcos Oliveira", "Vendas", Prioridade.ALTA, Status.RESOLVIDO));
        repository.save(new Chamado(null, "Instalação de impressora nova", "Beatriz Mendes", "RH", Prioridade.BAIXA, Status.EM_ANDAMENTO));
    }
}
