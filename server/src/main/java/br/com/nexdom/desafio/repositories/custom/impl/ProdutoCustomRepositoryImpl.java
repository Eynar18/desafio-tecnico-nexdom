package br.com.nexdom.desafio.repositories.custom.impl;

import br.com.nexdom.desafio.dtos.TableFilterDto;
import br.com.nexdom.desafio.dtos.TableQueryDto;
import br.com.nexdom.desafio.entities.ProdutoEntity;
import br.com.nexdom.desafio.entities.QProdutoEntity;
import br.com.nexdom.desafio.enums.TipoProduto;
import br.com.nexdom.desafio.repositories.custom.ProdutoCustomRepository;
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

import static java.util.Objects.isNull;

@Repository
public class ProdutoCustomRepositoryImpl implements ProdutoCustomRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<ProdutoEntity> buscar(TableQueryDto query) {
        var produto = QProdutoEntity.produtoEntity;
        Pageable pageable = QueryDslUtils.createPageable(query);
        BooleanBuilder predicates = buildPredicates(query, produto);
        OrderSpecifier<?> order = QueryDslUtils.buildOrder(query, getSortableFields(produto), produto.codigo.asc());

        JPAQuery<ProdutoEntity> contentQuery = new JPAQueryFactory(em)
                .selectFrom(produto)
                .where(predicates)
                .orderBy(order)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize());

        Long total = new JPAQueryFactory(em)
                .select(produto.count())
                .from(produto)
                .where(predicates)
                .fetchOne();

        return new PageImpl<>(contentQuery.fetch(), pageable, isNull(total) ? 0L : total);
    }

    private BooleanBuilder buildPredicates(TableQueryDto query, QProdutoEntity produto) {
        BooleanBuilder builder = new BooleanBuilder();
        Map<String, TableFilterDto> filters = QueryDslUtils.getFilters(query);

        QueryDslUtils.append(builder, QueryDslUtils.buildNumberPredicate(
                produto.codigo,
                filters.get("codigo"),
                QueryDslUtils::parseLong,
                QueryDslUtils.EQUALS
        ));
        QueryDslUtils.append(builder, QueryDslUtils.buildStringPredicate(
                produto.descricao,
                filters.get("descricao"),
                QueryDslUtils.CONTAINS
        ));
        QueryDslUtils.append(builder, QueryDslUtils.buildEnumPredicate(
                produto.tipo,
                filters.get("tipo"),
                TipoProduto.class,
                QueryDslUtils.EQUALS
        ));
        QueryDslUtils.append(builder, QueryDslUtils.buildNumberPredicate(
                produto.precoFornecedor,
                filters.get("precoFornecedor"),
                QueryDslUtils::parseBigDecimal,
                QueryDslUtils.EQUALS
        ));
        QueryDslUtils.append(builder, QueryDslUtils.buildNumberPredicate(
                produto.quantidadeEstoque,
                filters.get("quantidadeEstoque"),
                QueryDslUtils::parseLong,
                QueryDslUtils.EQUALS
        ));
        QueryDslUtils.append(builder, buildGlobalSearch(query, produto));

        return builder;
    }

    private Predicate buildGlobalSearch(TableQueryDto query, QProdutoEntity produto) {
        if (!QueryDslUtils.hasText(query.getGlobalSearch())) {
            return null;
        }

        String search = query.getGlobalSearch().trim();
        BooleanBuilder globalBuilder = new BooleanBuilder();
        globalBuilder.or(produto.descricao.containsIgnoreCase(search));

        QueryDslUtils.parseLong(search).ifPresent(value -> {
            globalBuilder.or(produto.codigo.eq(value));
            globalBuilder.or(produto.quantidadeEstoque.eq(value));
        });

        QueryDslUtils.parseBigDecimal(search).ifPresent(value ->
                globalBuilder.or(produto.precoFornecedor.eq(value))
        );

        QueryDslUtils.parseEnum(search, TipoProduto.class).ifPresent(value ->
                globalBuilder.or(produto.tipo.eq(value))
        );

        return globalBuilder;
    }

    private Map<String, ComparableExpressionBase<?>> getSortableFields(QProdutoEntity produto) {
        Map<String, ComparableExpressionBase<?>> fields = new LinkedHashMap<>();
        fields.put("codigo", produto.codigo);
        fields.put("descricao", produto.descricao);
        fields.put("tipo", produto.tipo);
        fields.put("precoFornecedor", produto.precoFornecedor);
        fields.put("quantidadeEstoque", produto.quantidadeEstoque);
        return fields;
    }
}
