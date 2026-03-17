package br.com.nexdom.desafio.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TableQueryDto {

    @Min(value = 0, message = "page deve ser maior ou igual a zero.")
    private Integer page = 0;

    @Min(value = 1, message = "rows deve ser maior que zero.")
    @Max(value = 100, message = "rows deve ser menor ou igual a 100.")
    private Integer rows = 10;

    private String sortField;

    private Integer sortOrder;

    private String globalSearch;

    private Map<String, TableFilterDto> filters = new HashMap<>();
}
