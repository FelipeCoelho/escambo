package com.escambo.adapter.out.persistence.inmemory;

import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;

import java.util.List;

final class InMemoryPages {

    private InMemoryPages() {
    }

    static <T> PageResult<T> page(List<T> ordered, PageQuery query) {
        var items = ordered.stream().skip((long) query.page() * query.size()).limit(query.size()).toList();
        return new PageResult<>(items, query.page(), query.size(), ordered.size());
    }
}
