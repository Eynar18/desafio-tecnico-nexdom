package br.com.nexdom.desafio.services.impl;

import br.com.nexdom.desafio.dtos.ProdutoDto;
import br.com.nexdom.desafio.dtos.TablePageResponseDto;
import br.com.nexdom.desafio.dtos.TableQueryDto;
import br.com.nexdom.desafio.entities.ProdutoEntity;
import br.com.nexdom.desafio.exceptions.QuantidadeEstoqueInvalidaException;
import br.com.nexdom.desafio.exceptions.RecursoEmUsoException;
import br.com.nexdom.desafio.exceptions.RecursoNaoEncontradoException;
import br.com.nexdom.desafio.mappers.ProdutoMapper;
import br.com.nexdom.desafio.repositories.MovimentacaoEstoqueRepository;
import br.com.nexdom.desafio.repositories.ProdutoRepository;
import br.com.nexdom.desafio.services.ProdutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
public class ProdutoServiceImpl implements ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    private final ProdutoMapper produtoMapper;

    @Override
    @Transactional
    public ProdutoDto cadastrar(ProdutoDto dto) {
        validarQuantidadeEstoque(dto.getQuantidadeEstoque());

        var produto = produtoMapper.toEntity(dto);
        return produtoMapper.toDto(produtoRepository.save(produto));
    }

    @Override
    @Transactional
    public ProdutoDto editar(UUID id, ProdutoDto dto) {
        var produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado para o id informado."));

        produtoMapper.updateEntityFromDto(dto, produto);
        return produtoMapper.toDto(produtoRepository.save(produto));
    }

    @Override
    @Transactional
    public void excluir(UUID id) {
        var produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado para o id informado."));

        if (movimentacaoEstoqueRepository.existsByProdutoId(id)) {
            throw new RecursoEmUsoException("Não é possivel excluir um produto que possui movimentações.");
        }

        produtoRepository.delete(produto);
    }

    @Override
    @Transactional(readOnly = true)
    public TablePageResponseDto<ProdutoDto> listar(TableQueryDto query) {
        Page<ProdutoEntity> page = produtoRepository.buscar(query);
        return TablePageResponseDto.from(page, produtoMapper::toDto);
    }

    private void validarQuantidadeEstoque(Long quantidadeEstoque) {
        if (isNull(quantidadeEstoque)|| quantidadeEstoque < 0) {
            throw new QuantidadeEstoqueInvalidaException("Quantidade de estoque nao deve ser negativa.");
        }
    }
}
