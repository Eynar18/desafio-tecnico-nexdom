package br.com.nexdom.desafio.controllers;

import br.com.nexdom.desafio.dtos.ProdutoDto;
import br.com.nexdom.desafio.dtos.TablePageResponseDto;
import br.com.nexdom.desafio.dtos.TableQueryDto;
import br.com.nexdom.desafio.services.ProdutoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/produtos")
@RequiredArgsConstructor
public class ProdutoController {

    private final ProdutoService produtoService;

    @PostMapping
    public ResponseEntity<ProdutoDto> cadastrar(@Valid @RequestBody ProdutoDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoService.cadastrar(dto));
    }

    @PostMapping("/search")
    public ResponseEntity<TablePageResponseDto<ProdutoDto>> listar(@Valid @RequestBody TableQueryDto query) {
        return ResponseEntity.ok(produtoService.listar(query));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoDto> editar(@PathVariable UUID id, @Valid @RequestBody ProdutoDto dto) {
        return ResponseEntity.ok(produtoService.editar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        produtoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
