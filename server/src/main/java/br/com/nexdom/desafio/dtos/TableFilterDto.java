package br.com.nexdom.desafio.dtos;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TableFilterDto {

    private JsonNode value;

    private String matchMode;

    public boolean hasValue() {
        if (value == null || value.isNull()) {
            return false;
        }

        if (value.isTextual()) {
            return !value.asText().isBlank();
        }

        if (value.isArray()) {
            return value.size() > 0;
        }

        return true;
    }
}
