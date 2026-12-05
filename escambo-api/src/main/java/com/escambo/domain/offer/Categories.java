package com.escambo.domain.offer;

import com.escambo.domain.shared.BusinessRuleException;

import java.util.List;
import java.util.Optional;

/** Categorias iniciais do piloto — revisáveis na etapa "medir e ajustar". */
public final class Categories {

    public static final List<Category> ALL = List.of(
            new Category("REPAROS", "Reparos e manutenção", "build"),
            new Category("LIMPEZA", "Limpeza e organização", "cleaning_services"),
            new Category("ALIMENTOS", "Alimentos e doces", "bakery_dining"),
            new Category("AULAS", "Aulas e idiomas", "school"),
            new Category("BELEZA", "Beleza e bem-estar", "spa"),
            new Category("TECNOLOGIA", "Tecnologia", "computer"),
            new Category("TRANSPORTE", "Transporte e entregas", "local_shipping"),
            new Category("CUIDADOS", "Cuidados com pessoas e pets", "pets"),
            new Category("ARTESANATO", "Artesanato e costura", "palette"),
            new Category("OUTROS", "Outros", "category"));

    private Categories() {
    }

    public static Category require(String code) {
        return Optional.ofNullable(code)
                .flatMap(value -> ALL.stream().filter(category -> category.code().equalsIgnoreCase(value)).findFirst())
                .orElseThrow(() -> new BusinessRuleException("Categoria inexistente: " + code));
    }
}
