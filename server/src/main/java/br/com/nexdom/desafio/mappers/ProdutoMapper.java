package br.com.nexdom.desafio.mappers;

import br.com.nexdom.desafio.dtos.ProdutoAtualizacaoDto;
import br.com.nexdom.desafio.dtos.ProdutoDto;
import br.com.nexdom.desafio.entities.ProdutoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProdutoMapper {

    ProdutoDto toDto(ProdutoEntity entity);

    ProdutoEntity toEntity(ProdutoDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "codigo", ignore = true)
    @Mapping(target = "quantidadeEstoque", ignore = true)
    void updateEntityFromDto(ProdutoDto dto, @MappingTarget ProdutoEntity entity);
}
