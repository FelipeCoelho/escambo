package com.escambo.application.service;

import com.escambo.application.port.in.OfferUseCase;
import com.escambo.application.port.out.MemberRepository;
import com.escambo.application.port.out.OfferRepository;
import com.escambo.application.port.out.OfferRepository.OfferFilter;
import com.escambo.domain.coin.Cu;
import com.escambo.domain.member.Member;
import com.escambo.domain.offer.Categories;
import com.escambo.domain.offer.Category;
import com.escambo.domain.offer.Offer;
import com.escambo.domain.shared.ForbiddenOperationException;
import com.escambo.domain.shared.PageQuery;
import com.escambo.domain.shared.PageResult;
import com.escambo.domain.shared.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.util.List;

@RequiredArgsConstructor
public class OfferService implements OfferUseCase {

    private final OfferRepository offers;
    private final MemberRepository members;
    private final Clock clock;

    @Override
    public List<Category> categories() {
        return Categories.ALL;
    }

    @Override
    public PageResult<Offer> search(OfferFilter filter, PageQuery pageQuery) {
        return offers.searchActive(filter, pageQuery);
    }

    @Override
    public Offer get(String offerId) {
        return offers.findById(offerId)
                .filter(Offer::active)
                .orElseThrow(() -> new ResourceNotFoundException("Oferta"));
    }

    @Override
    public List<Offer> mine(String ownerId) {
        return offers.findByOwner(ownerId);
    }

    @Override
    public Offer publish(String ownerId, OfferCommand command) {
        var owner = activeMember(ownerId);
        return offers.save(Offer.publish(ownerId, command.type(), command.title(), command.description(),
                command.categoryCode(), Cu.price(command.price()), command.photoUrl(), owner.neighborhood(),
                clock.instant()).withActive(command.active(), clock.instant()));
    }

    @Override
    public Offer update(String ownerId, String offerId, OfferCommand command) {
        var owner = activeMember(ownerId);
        var current = offers.findById(offerId)
                .filter(offer -> offer.ownerId().equals(ownerId))
                .orElseThrow(() -> new ResourceNotFoundException("Oferta"));
        return offers.save(current.withContent(command.type(), command.title(), command.description(),
                command.categoryCode(), Cu.price(command.price()), command.photoUrl(), owner.neighborhood(),
                command.active(), clock.instant()));
    }

    private Member activeMember(String memberId) {
        return members.findById(memberId)
                .filter(Member::isActive)
                .orElseThrow(() -> new ForbiddenOperationException("Conta suspensa ou inexistente"));
    }
}
