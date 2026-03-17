package br.com.nexdom.desafio.dtos;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record TablePageResponseDto<T>(
        List<T> data,
        long total,
        int page,
        int rows,
        int totalPages
) {

    public static <T, R> TablePageResponseDto<R> from(Page<T> page, Function<T, R> mapper) {
        return new TablePageResponseDto<>(
                page.getContent().stream().map(mapper).toList(),
                page.getTotalElements(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages()
        );
    }
}
