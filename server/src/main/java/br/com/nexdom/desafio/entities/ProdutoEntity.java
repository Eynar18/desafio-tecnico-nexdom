package br.com.nexdom.desafio.entities;

import br.com.nexdom.desafio.enums.TipoProduto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "produto")
public class ProdutoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, updatable = false, insertable = false)
    private Long codigo;

    @Column(nullable = false, length = 100)
    private String descricao;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoProduto tipo;

    @Column(nullable = false, name = "preco_fornecedor", precision = 10, scale = 2)
    private BigDecimal precoFornecedor;

    @Column(nullable = false, name = "quantidade_estoque")
    private Long quantidadeEstoque;
}
