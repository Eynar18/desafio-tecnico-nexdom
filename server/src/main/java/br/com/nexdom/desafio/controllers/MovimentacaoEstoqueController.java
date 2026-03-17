package br.com.nexdom.desafio.controllers;

import br.com.nexdom.desafio.dtos.MovimentacaoEstoqueDto;
import br.com.nexdom.desafio.dtos.MovimentacaoEstoqueListagemDto;
import br.com.nexdom.desafio.dtos.TablePageResponseDto;
import br.com.nexdom.desafio.dtos.TableQueryDto;
import br.com.nexdom.desafio.services.MovimentacaoEstoqueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/movimentacoes")
@RequiredArgsConstructor
public class MovimentacaoEstoqueController {

    private final MovimentacaoEstoqueService movimentacaoEstoqueService;

    @PostMapping("/search")
    public ResponseEntity<TablePageResponseDto<MovimentacaoEstoqueDto>> listar(
            @Valid @RequestBody TableQueryDto query
    ) {
        return ResponseEntity.ok(movimentacaoEstoqueService.listar(query));
    }
}
