package br.com.nexdom.desafio.enums;

import br.com.nexdom.desafio.utils.EnumLabelValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TipoProduto implements EnumLabelValue {
    ELETRONICO("Eletrônico"),
    ELETRO_DOMESTICO("Eletrodoméstico"),
    MOVEL("Móvel");

    @JsonValue
    private final String label;

    @JsonCreator
    public static TipoProduto fromValue(String value) {
        for (TipoProduto tipoProduto : values()) {
            if (tipoProduto.name().equalsIgnoreCase(value) || tipoProduto.getLabel().equalsIgnoreCase(value)) {
                return tipoProduto;
            }
        }

        throw new IllegalArgumentException("Tipo de produto inválido: " + value);
    }
}
