package br.com.nexdom.desafio.dtos;

import br.com.nexdom.desafio.enums.TipoMovimentacao;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class MovimentacaoEstoqueDto {

    private UUID id;

    @NotNull(message = "Produto é obrigatório.")
    private ProdutoDto produto;

    @NotNull(message = "Tipo é obrigatório")
    private TipoMovimentacao tipo;

    @NotNull(message = "Quantidade é obrigatório.")
    @Positive(message = "Quantidade deve ser maior que '0'.")
    private Long quantidade;

    @NotNull(message = "Preço de venda é obrigatório.")
    @Positive(message = "Preço de venda deve ser positivo.")
    private BigDecimal precoVenda;

    private LocalDateTime dataHoraMovimentacao;
}
