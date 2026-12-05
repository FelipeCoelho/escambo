import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

import '../core/api/models.dart';
import 'cu_text.dart';
import 'rating_text.dart';

class OfferTile extends StatelessWidget {
  const OfferTile({super.key, required this.offer});

  final Offer offer;

  @override
  Widget build(BuildContext context) {
    final textTheme = Theme.of(context).textTheme;
    return Card(
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: () => context.push('/ofertas/${offer.id}'),
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(offer.isService ? 'Serviço' : 'Produto', style: textTheme.labelSmall),
                    Text(offer.title, style: textTheme.titleMedium),
                    const SizedBox(height: 4),
                    Text('${offer.seller.name} · ${offer.neighborhood}', style: textTheme.bodySmall),
                    RatingText(average: offer.seller.averageRating, count: offer.seller.reviewCount),
                  ],
                ),
              ),
              CuText(offer.price),
            ],
          ),
        ),
      ),
    );
  }
}
