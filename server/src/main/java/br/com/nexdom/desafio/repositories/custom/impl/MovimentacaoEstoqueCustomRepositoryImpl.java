package br.com.nexdom.desafio.repositories.custom.impl;

import br.com.nexdom.desafio.dtos.TableFilterDto;
import br.com.nexdom.desafio.dtos.TableQueryDto;
import br.com.nexdom.desafio.entities.MovimentacaoEstoqueEntity;
import br.com.nexdom.desafio.entities.QMovimentacaoEstoqueEntity;
import br.com.nexdom.desafio.entities.QProdutoEntity;
import br.com.nexdom.desafio.enums.TipoMovimentacao;
import br.com.nexdom.desafio.repositories.custom.MovimentacaoEstoqueCustomRepository;
import br.com.nexdom.desafio.utils.QueryDslUtils;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.ComparableExpressionBase;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class MovimentacaoEstoqueCustomRepositoryImpl implements MovimentacaoEstoqueCustomRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<MovimentacaoEstoqueEntity> buscar(TableQueryDto query) {
        var movimentacao = QMovimentacaoEstoqueEntity.movimentacaoEstoqueEntity;
        var produto = QProdutoEntity.produtoEntity;
        Pageable pageable = QueryDslUtils.createPageable(query);
        BooleanBuilder predicates = buildPredicates(query, movimentacao, produto);
        OrderSpecifier<?> order = QueryDslUtils.buildOrder(query,
                getSortableFields(movimentacao, produto),
                movimentacao.dataHoraMovimentacao.desc()
        );

        JPAQuery<MovimentacaoEstoqueEntity> contentQuery = new JPAQueryFactory(em)
                .selectFrom(movimentacao)
                .join(movimentacao.produto, produto).fetchJoin()
                .where(predicates)
                .orderBy(order)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize());

        Long total = new JPAQueryFactory(em)
                .select(movimentacao.count())
                .from(movimentacao)
                .join(movimentacao.produto, produto)
                .where(predicates)
                .fetchOne();

        return new PageImpl<>(contentQuery.fetch(), pageable, total == null ? 0L : total);
    }

    private BooleanBuilder buildPredicates(
            TableQueryDto query,
            QMovimentacaoEstoqueEntity movimentacao,
            QProdutoEntity produto
    ) {
        BooleanBuilder builder = new BooleanBuilder();
        Map<String, TableFilterDto> filters = QueryDslUtils.getFilters(query);

        QueryDslUtils.append(builder, QueryDslUtils.buildLocalDateTimePredicate(
                movimentacao.dataHoraMovimentacao,
                filters.get("dataHoraMovimentacao"),
                QueryDslUtils.DATE_IS
        ));
        QueryDslUtils.append(builder, QueryDslUtils.buildStringPredicate(
                produto.descricao,
                filters.get("produtoDescricao"),
                QueryDslUtils.CONTAINS
        ));
        QueryDslUtils.append(builder, QueryDslUtils.buildNumberPredicate(
                produto.codigo,
                filters.get("codigoProduto"),
                QueryDslUtils::parseLong,
                QueryDslUtils.EQUALS
        ));
        QueryDslUtils.append(builder, QueryDslUtils.buildEnumPredicate(
                movimentacao.tipo,
                filters.get("tipo"),
                TipoMovimentacao.class,
                QueryDslUtils.EQUALS
        ));
        QueryDslUtils.append(builder, QueryDslUtils.buildNumberPredicate(
                movimentacao.quantidade,
                filters.get("quantidade"),
                QueryDslUtils::parseLong,
                QueryDslUtils.EQUALS
        ));
        QueryDslUtils.append(builder, QueryDslUtils.buildNumberPredicate(
                movimentacao.precoVenda,
                filters.get("precoVenda"),
                QueryDslUtils::parseBigDecimal,
                QueryDslUtils.EQUALS
        ));
        QueryDslUtils.append(builder, buildGlobalSearch(query, movimentacao, produto));

        return builder;
    }

    private Predicate buildGlobalSearch(
            TableQueryDto query,
            QMovimentacaoEstoqueEntity movimentacao,
            QProdutoEntity produto
    ) {
        if (!QueryDslUtils.hasText(query.getGlobalSearch())) {
            return null;
        }

        String search = query.getGlobalSearch().trim();
        BooleanBuilder globalBuilder = new BooleanBuilder();
        globalBuilder.or(produto.descricao.containsIgnoreCase(search));

        QueryDslUtils.parseLong(search).ifPresent(value -> {
            globalBuilder.or(produto.codigo.eq(value));
            globalBuilder.or(movimentacao.quantidade.eq(value));
        });

        QueryDslUtils.parseBigDecimal(search).ifPresent(value ->
                globalBuilder.or(movimentacao.precoVenda.eq(value))
        );

        QueryDslUtils.parseEnum(search, TipoMovimentacao.class).ifPresent(value ->
                globalBuilder.or(movimentacao.tipo.eq(value))
        );

        QueryDslUtils.parseLocalDate(search).ifPresent(value ->
                globalBuilder.or(movimentacao.dataHoraMovimentacao
                        .between(value.atStartOfDay(), value.atTime(java.time.LocalTime.MAX)))
        );

        return globalBuilder;
    }

    private Map<String, ComparableExpressionBase<?>> getSortableFields(
            QMovimentacaoEstoqueEntity movimentacao,
            QProdutoEntity produto
    ) {
        Map<String, ComparableExpressionBase<?>> fields = new LinkedHashMap<>();
        fields.put("dataHoraMovimentacao", movimentacao.dataHoraMovimentacao);
        fields.put("produtoDescricao", produto.descricao);
        fields.put("codigoProduto", produto.codigo);
        fields.put("tipo", movimentacao.tipo);
        fields.put("quantidade", movimentacao.quantidade);
        fields.put("precoVenda", movimentacao.precoVenda);
        return fields;
    }
}
