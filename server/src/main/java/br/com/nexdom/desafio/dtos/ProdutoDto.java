package br.com.nexdom.desafio.dtos;

import br.com.nexdom.desafio.enums.TipoProduto;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProdutoDto {
    private UUID id;

    private Long codigo;

    @NotBlank(message = "Descricao e obrigatoria.")
    @Size(min = 1, max = 100, message = "Descricao deve ter no maximo 100 caracteres.")
    private String descricao;

    @JsonProperty("valorFornecedor")
    @JsonAlias("precoFornecedor")
    @DecimalMin(value = "0.01", message = "Preco do fornecedor deve ser maior que 0.00.")
    @NotNull(message = "Preco do fornecedor e obrigatorio.")
    private BigDecimal precoFornecedor;

    @NotNull(message = "Tipo do produto e obrigatorio.")
    private TipoProduto tipo;

    @NotNull(message = "Quantidade em estoque e obrigatoria.")
    private Long quantidadeEstoque;
}
