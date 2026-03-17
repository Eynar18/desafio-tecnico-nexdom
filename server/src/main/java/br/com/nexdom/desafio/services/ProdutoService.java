package br.com.nexdom.desafio.services;

import br.com.nexdom.desafio.dtos.ProdutoDto;
import br.com.nexdom.desafio.dtos.TablePageResponseDto;
import br.com.nexdom.desafio.dtos.TableQueryDto;

import java.util.UUID;

public interface ProdutoService {

    ProdutoDto cadastrar(ProdutoDto dto);

    ProdutoDto editar(UUID id, ProdutoDto dto);

    void excluir(UUID id);

    TablePageResponseDto<ProdutoDto> listar(TableQueryDto query);
}
