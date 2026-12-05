import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

import '../core/session/session_controller.dart';
import 'router.dart';
import 'theme.dart';

class EscamboApp extends StatefulWidget {
  const EscamboApp({super.key, required this.session});

  final SessionController session;

  @override
  State<EscamboApp> createState() => _EscamboAppState();
}

class _EscamboAppState extends State<EscamboApp> {
  late final GoRouter _router = buildRouter(widget.session);

  @override
  void dispose() {
    _router.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp.router(
      title: 'Escambo',
      debugShowCheckedModeBanner: false,
      theme: AppTheme.light(),
      darkTheme: AppTheme.dark(),
      routerConfig: _router,
    );
  }
}
