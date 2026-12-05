package com.escambo.adapter.out.persistence.mongo;

import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.function.Function;

final class MongoPages {

    private MongoPages() {
    }

    static PageRequest request(PageQuery query, Sort sort) {
        return PageRequest.of(query.page(), query.size(), sort);
    }

    static <D, T> PageResult<T> result(Page<D> page, Function<D, T> mapper) {
        return new PageResult<>(page.getContent().stream().map(mapper).toList(), page.getNumber(), page.getSize(),
                page.getTotalElements());
    }
}
