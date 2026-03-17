package br.com.nexdom.desafio.enums;

import br.com.nexdom.desafio.utils.EnumLabelValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TipoMovimentacao implements EnumLabelValue {
    ENTRADA("Entrada"),
    SAIDA("Saída");

    @JsonValue
    private final String label;

    @JsonCreator
    public static TipoMovimentacao fromValue(String value) {
        for (TipoMovimentacao tipoMovimentacao : values()) {
            if (tipoMovimentacao.name().equalsIgnoreCase(value)
                    || tipoMovimentacao.getLabel().equalsIgnoreCase(value)) {
                return tipoMovimentacao;
            }
        }

        throw new IllegalArgumentException("Tipo de movimentacao invalido: " + value);
    }
}
