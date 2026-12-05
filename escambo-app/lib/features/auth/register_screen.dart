import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../core/session/session_controller.dart';
import '../../shared/async_view.dart';

class RegisterScreen extends StatefulWidget {
  const RegisterScreen({super.key});

  @override
  State<RegisterScreen> createState() => _RegisterScreenState();
}

class _RegisterScreenState extends State<RegisterScreen> {
  final _formKey = GlobalKey<FormState>();
  final _name = TextEditingController();
  final _neighborhood = TextEditingController();
  final _skills = TextEditingController();
  final _email = TextEditingController();
  final _password = TextEditingController();
  bool _loading = false;
  String? _error;

  @override
  void dispose() {
    for (final controller in [_name, _neighborhood, _skills, _email, _password]) {
      controller.dispose();
    }
    super.dispose();
  }

  String? _required(String? value) => (value == null || value.trim().isEmpty) ? 'Campo obrigatório' : null;

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      await context.read<SessionController>().register(
            email: _email.text.trim(),
            password: _password.text,
            name: _name.text.trim(),
            neighborhood: _neighborhood.text.trim(),
            skills: _skills.text.split(',').map((skill) => skill.trim()).where((skill) => skill.isNotEmpty).toList(),
          );
      if (mounted) context.go('/');
    } on Exception catch (error) {
      if (!mounted) return;
      setState(() {
        _loading = false;
        _error = errorMessageOf(error);
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final textTheme = Theme.of(context).textTheme;
    return Scaffold(
      appBar: AppBar(title: const Text('Participar')),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(24),
          child: Form(
            key: _formKey,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Text('Você começa com 0 CU e pode ficar até −50 CU enquanto oferece seus serviços.',
                    style: textTheme.bodyMedium),
                const SizedBox(height: 16),
                TextFormField(controller: _name, decoration: const InputDecoration(labelText: 'Nome'), validator: _required),
                const SizedBox(height: 12),
                TextFormField(controller: _neighborhood, decoration: const InputDecoration(labelText: 'Bairro'), validator: _required),
                const SizedBox(height: 12),
                TextFormField(
                  controller: _skills,
                  decoration: const InputDecoration(labelText: 'Habilidades', helperText: 'Separadas por vírgula'),
                ),
                const SizedBox(height: 12),
                TextFormField(
                  controller: _email,
                  keyboardType: TextInputType.emailAddress,
                  decoration: const InputDecoration(labelText: 'E-mail'),
                  validator: (value) => (value == null || !value.contains('@')) ? 'Informe um e-mail válido' : null,
                ),
                const SizedBox(height: 12),
                TextFormField(
                  controller: _password,
                  obscureText: true,
                  decoration: const InputDecoration(labelText: 'Senha', helperText: 'Mínimo de 10 caracteres, com letras e números'),
                  validator: (value) => (value == null || value.length < 10) ? 'Senha muito curta' : null,
                ),
                if (_error != null) ...[
                  const SizedBox(height: 12),
                  Text(_error!, style: textTheme.bodyMedium?.copyWith(color: Theme.of(context).colorScheme.error)),
                ],
                const SizedBox(height: 24),
                FilledButton(onPressed: _loading ? null : _submit, child: Text(_loading ? 'Criando…' : 'Criar conta')),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
