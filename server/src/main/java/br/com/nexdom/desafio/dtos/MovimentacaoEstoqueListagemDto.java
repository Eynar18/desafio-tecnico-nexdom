package br.com.nexdom.desafio.dtos;

import br.com.nexdom.desafio.enums.TipoMovimentacao;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MovimentacaoEstoqueListagemDto {

    private UUID id;

    private UUID produtoId;

    private Long codigoProduto;

    private String produtoDescricao;

    private TipoMovimentacao tipo;

    @JsonProperty("quantidadeMovimentada")
    private Long quantidade;

    @JsonProperty("valorVenda")
    private BigDecimal precoVenda;

    @JsonProperty("dataVenda")
    private LocalDateTime dataHoraMovimentacao;
}
