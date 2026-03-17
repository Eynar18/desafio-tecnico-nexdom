package br.com.nexdom.desafio.mappers;

import br.com.nexdom.desafio.dtos.MovimentacaoEstoqueDto;
import br.com.nexdom.desafio.dtos.MovimentacaoEstoqueListagemDto;
import br.com.nexdom.desafio.entities.MovimentacaoEstoqueEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ProdutoMapper.class})
public interface MovimentacaoEstoqueMapper {

    MovimentacaoEstoqueDto toDto(MovimentacaoEstoqueEntity entity);

    MovimentacaoEstoqueEntity toEntity(MovimentacaoEstoqueDto dto);

    @Mapping(target = "produtoId", source = "produto.id")
    @Mapping(target = "codigoProduto", source = "produto.codigo")
    @Mapping(target = "produtoDescricao", source = "produto.descricao")
    @Mapping(target = "quantidade", source = "quantidade")
    @Mapping(target = "precoVenda", source = "precoVenda")
    @Mapping(target = "dataHoraMovimentacao", source = "dataHoraMovimentacao")
    MovimentacaoEstoqueListagemDto toListagemDto(MovimentacaoEstoqueEntity entity);
}
