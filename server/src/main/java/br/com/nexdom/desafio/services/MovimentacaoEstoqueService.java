package br.com.nexdom.desafio.services;

import br.com.nexdom.desafio.dtos.MovimentacaoEstoqueDto;
import br.com.nexdom.desafio.dtos.MovimentacaoEstoqueListagemDto;
import br.com.nexdom.desafio.dtos.TablePageResponseDto;
import br.com.nexdom.desafio.dtos.TableQueryDto;

public interface MovimentacaoEstoqueService {

    TablePageResponseDto<MovimentacaoEstoqueDto> listar(TableQueryDto query);
}
