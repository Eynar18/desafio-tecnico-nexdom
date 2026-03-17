package br.com.nexdom.desafio.repositories;

import br.com.nexdom.desafio.entities.MovimentacaoEstoqueEntity;
import br.com.nexdom.desafio.repositories.custom.MovimentacaoEstoqueCustomRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoqueEntity, UUID>, MovimentacaoEstoqueCustomRepository {
    boolean existsByProdutoId(UUID produtoId);
}
