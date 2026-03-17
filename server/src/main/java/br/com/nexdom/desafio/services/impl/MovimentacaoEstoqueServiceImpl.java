package br.com.nexdom.desafio.services.impl;

import br.com.nexdom.desafio.dtos.MovimentacaoEstoqueDto;
import br.com.nexdom.desafio.dtos.MovimentacaoEstoqueListagemDto;
import br.com.nexdom.desafio.dtos.TablePageResponseDto;
import br.com.nexdom.desafio.dtos.TableQueryDto;
import br.com.nexdom.desafio.mappers.MovimentacaoEstoqueMapper;
import br.com.nexdom.desafio.repositories.MovimentacaoEstoqueRepository;
import br.com.nexdom.desafio.services.MovimentacaoEstoqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MovimentacaoEstoqueServiceImpl implements MovimentacaoEstoqueService {

    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    private final MovimentacaoEstoqueMapper movimentacaoEstoqueMapper;

    @Override
    @Transactional(readOnly = true)
    public TablePageResponseDto<MovimentacaoEstoqueDto> listar(TableQueryDto query) {
        var page = movimentacaoEstoqueRepository.buscar(query);
        return TablePageResponseDto.from(page, movimentacaoEstoqueMapper::toDto);
    }
}
