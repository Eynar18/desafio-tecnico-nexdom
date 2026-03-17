CREATE TABLE movimentacao_estoque
(
    id                     UUID         NOT NULL DEFAULT gen_random_uuid(),
    produto_id             UUID         NOT NULL,
    tipo                   VARCHAR(255) NOT NULL,
    quantidade             BIGINT       NOT NULL,
    preco_venda            DECIMAL(10, 2),
    data_hora_movimentacao TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_movimentacao_estoque PRIMARY KEY (id)
);

CREATE SEQUENCE produto_codigo_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE produto
(
    id                 UUID           NOT NULL DEFAULT gen_random_uuid(),
    codigo             BIGINT         NOT NULL DEFAULT nextval('produto_codigo_seq'),
    descricao          VARCHAR(100)   NOT NULL,
    tipo               VARCHAR(255)   NOT NULL,
    preco_fornecedor   DECIMAL(10, 2) NOT NULL,
    quantidade_estoque BIGINT         NOT NULL,
    CONSTRAINT pk_produto PRIMARY KEY (id)
);

ALTER TABLE produto
    ADD CONSTRAINT uc_produto_codigo UNIQUE (codigo);

ALTER TABLE movimentacao_estoque
    ADD CONSTRAINT fk_movimentacao_estoque_on_produto FOREIGN KEY (produto_id) REFERENCES produto (id);