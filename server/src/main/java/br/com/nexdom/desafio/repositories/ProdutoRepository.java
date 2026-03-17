package br.com.nexdom.desafio.repositories;

import br.com.nexdom.desafio.entities.ProdutoEntity;
import br.com.nexdom.desafio.repositories.custom.ProdutoCustomRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

public interface ProdutoRepository extends JpaRepository<ProdutoEntity, UUID>, ProdutoCustomRepository {

}
