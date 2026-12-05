import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../core/session/session_controller.dart';

class ProfileScreen extends StatelessWidget {
  const ProfileScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final session = context.watch<SessionController>();
    final member = session.member;
    final textTheme = Theme.of(context).textTheme;
    if (member == null) {
      return const SizedBox.shrink();
    }
    return Scaffold(
      appBar: AppBar(title: const Text('Perfil')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          CircleAvatar(radius: 32, child: Text(member.name.characters.first.toUpperCase(), style: textTheme.headlineSmall)),
          const SizedBox(height: 12),
          Text(member.name, style: textTheme.headlineSmall, textAlign: TextAlign.center),
          Text(member.neighborhood, textAlign: TextAlign.center),
          const SizedBox(height: 12),
          Wrap(
            alignment: WrapAlignment.center,
            spacing: 8,
            children: [for (final skill in member.skills) Chip(label: Text(skill))],
          ),
          const SizedBox(height: 24),
          const Text(
            'Para publicar ofertas e administrar, use o portal web do Escambo. '
            'Coin Unidos não é dinheiro e não pode ser trocado por reais.',
            textAlign: TextAlign.center,
          ),
          const SizedBox(height: 24),
          OutlinedButton.icon(
            onPressed: () {
              session.logout();
              context.go('/');
            },
            icon: const Icon(Icons.logout),
            label: const Text('Sair'),
          ),
        ],
      ),
    );
  }
}
