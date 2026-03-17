package br.com.nexdom.desafio.repositories.custom;

import br.com.nexdom.desafio.dtos.TableQueryDto;
import br.com.nexdom.desafio.entities.MovimentacaoEstoqueEntity;
import org.springframework.data.domain.Page;

public interface MovimentacaoEstoqueCustomRepository {

    Page<MovimentacaoEstoqueEntity> buscar(TableQueryDto query);
}
