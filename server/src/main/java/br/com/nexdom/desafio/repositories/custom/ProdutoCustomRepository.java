package br.com.nexdom.desafio.repositories.custom;

import br.com.nexdom.desafio.dtos.TableQueryDto;
import br.com.nexdom.desafio.entities.ProdutoEntity;
import org.springframework.data.domain.Page;

public interface ProdutoCustomRepository {
    Page<ProdutoEntity> buscar(TableQueryDto query);
}
