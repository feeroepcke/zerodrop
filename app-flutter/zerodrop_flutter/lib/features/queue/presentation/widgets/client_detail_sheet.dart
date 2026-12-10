import 'package:flutter/material.dart';

import '../../../../core/app_theme.dart';
import '../../data/queue_repository.dart';
import '../../domain/queue_models.dart';

class ClientDetailSheet extends StatefulWidget {
  const ClientDetailSheet({
    super.key,
    required this.customerId,
    required this.repository,
    required this.onActionSaved,
  });
  final String customerId;
  final QueueRepository repository;
  final VoidCallback onActionSaved;
  @override
  State<ClientDetailSheet> createState() => _ClientDetailSheetState();
}

class _ClientDetailSheetState extends State<ClientDetailSheet> {
  late Future<ClientSheet> _future;
  @override
  void initState() {
    super.initState();
    _future = widget.repository.fetchClient(widget.customerId);
  }

  @override
  Widget build(BuildContext context) => DraggableScrollableSheet(
    initialChildSize: .88,
    minChildSize: .55,
    maxChildSize: .96,
    builder: (context, controller) => Container(
      decoration: const BoxDecoration(
        color: AppColors.canvas,
        borderRadius: BorderRadius.vertical(top: Radius.circular(22)),
      ),
      child: Column(
        children: [
          Container(
            width: 38,
            height: 4,
            margin: const EdgeInsets.only(top: 11, bottom: 8),
            decoration: BoxDecoration(
              color: const Color(0xFFD5DDD8),
              borderRadius: BorderRadius.circular(5),
            ),
          ),
          Expanded(
            child: FutureBuilder<ClientSheet>(
              future: _future,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting)
                  return const Center(child: CircularProgressIndicator());
                if (snapshot.hasError)
                  return Center(
                    child: Padding(
                      padding: const EdgeInsets.all(24),
                      child: Text(
                        snapshot.error.toString(),
                        textAlign: TextAlign.center,
                      ),
                    ),
                  );
                final data = snapshot.data!;
                return ListView(
                  controller: controller,
                  padding: const EdgeInsets.fromLTRB(22, 8, 22, 26),
                  children: [
                    _Header(
                      customerId: widget.customerId,
                      score: data.score,
                      onClose: () => Navigator.pop(context),
                    ),
                    const SizedBox(height: 16),
                    _ActionBanner(
                      action: data.score['suggestedAction']?.toString() ?? '',
                      queue: data.score['queue']?.toString() ?? '',
                      details: data.suggestedActionDetails,
                      onLog: () => _showActionDialog(
                        data.score['suggestedAction']?.toString() ?? '',
                      ),
                    ),
                    const SizedBox(height: 14),
                    _SectionCard(
                      title: 'Dados do cliente',
                      icon: Icons.person_outline_rounded,
                      child: _ClientFields(client: data.client),
                    ),
                    const SizedBox(height: 12),
                    _SectionCard(
                      title: 'Fatores de risco',
                      icon: Icons.insights_rounded,
                      child: _RiskFactors(score: data.score),
                    ),
                    const SizedBox(height: 12),
                    _SectionCard(
                      title: 'Histórico de abordagens',
                      icon: Icons.history_rounded,
                      child: _ActionHistory(actions: data.actionHistory),
                    ),
                  ],
                );
              },
            ),
          ),
        ],
      ),
    ),
  );

  Future<void> _showActionDialog(String suggested) async {
    late final List<ActionOption> catalog;
    try {
      catalog = await widget.repository.fetchCatalog();
    } catch (error) {
      if (mounted)
        ScaffoldMessenger.of(context)
            .showSnackBar(SnackBar(content: Text(error.toString())));
      return;
    }
    if (!mounted) return;
    final initial = catalog.any((e) => e.action == suggested)
        ? suggested
        : (catalog.isEmpty ? '' : catalog.first.action);
    final created = await showDialog<bool>(
      context: context,
      builder: (_) => _RegisterActionDialog(
        customerId: widget.customerId,
        repository: widget.repository,
        options: catalog,
        initialType: initial,
      ),
    );
    if (created == true && mounted) {
      setState(
        () => _future = widget.repository.fetchClient(widget.customerId),
      );
      widget.onActionSaved();
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Abordagem registrada com sucesso.')),
      );
    }
  }
}

class _Header extends StatelessWidget {
  const _Header({
    required this.customerId,
    required this.score,
    required this.onClose,
  });
  final String customerId;
  final Map<String, dynamic> score;
  final VoidCallback onClose;
  @override
  Widget build(BuildContext context) {
    final risk = ((score['score'] as num?)?.toDouble() ?? 0) * 100;
    return Row(
      children: [
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                'Ficha do cliente',
                style: Theme.of(context).textTheme.titleLarge,
              ),
              const SizedBox(height: 4),
              Text(
                customerId,
                style: const TextStyle(color: AppColors.muted, fontSize: 12),
              ),
            ],
          ),
        ),
        Container(
          padding: const EdgeInsets.symmetric(horizontal: 11, vertical: 7),
          decoration: BoxDecoration(
            color: const Color(0xFFFFF1EF),
            borderRadius: BorderRadius.circular(20),
          ),
          child: Text(
            '${risk.toStringAsFixed(1)}% de risco',
            style: const TextStyle(
              color: AppColors.red,
              fontWeight: FontWeight.w700,
              fontSize: 11,
            ),
          ),
        ),
        IconButton(onPressed: onClose, icon: const Icon(Icons.close_rounded)),
      ],
    );
  }
}

class _ActionBanner extends StatelessWidget {
  const _ActionBanner({
    required this.action,
    required this.queue,
    required this.details,
    required this.onLog,
  });
  final String action, queue;
  final Map<String, dynamic> details;
  final VoidCallback onLog;
  @override
  Widget build(BuildContext context) {
    final cost = (details['totalCost'] as num?)?.toDouble() ?? 0;
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: AppColors.deepGreen,
        borderRadius: BorderRadius.circular(16),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              const Icon(
                Icons.lightbulb_outline_rounded,
                color: Color(0xFF9DD3B7),
                size: 17,
              ),
              const SizedBox(width: 7),
              const Text(
                'PRÓXIMA MELHOR AÇÃO',
                style: TextStyle(
                  fontSize: 10,
                  fontWeight: FontWeight.w700,
                  letterSpacing: .6,
                  color: Color(0xFFB5D8C4),
                ),
              ),
              const Spacer(),
              Text(
                queue,
                style: const TextStyle(fontSize: 10, color: Color(0xFFB5D8C4)),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Text(
            action.isEmpty ? 'Sem ação sugerida' : action,
            style: const TextStyle(
              color: Colors.white,
              fontSize: 16,
              fontWeight: FontWeight.w700,
            ),
          ),
          if (details.isNotEmpty)
            Padding(
              padding: const EdgeInsets.only(top: 7),
              child: Text(
                'Custo estimado R\$ ${cost.toStringAsFixed(2).replaceAll('.', ',')}  ·  ${(((details['saveRate'] as num?)?.toDouble() ?? 0) * 100).toStringAsFixed(0)}% de salvamento',
                style: const TextStyle(color: Color(0xFFB5D8C4), fontSize: 11),
              ),
            ),
          const SizedBox(height: 13),
          SizedBox(
            height: 40,
            child: FilledButton.icon(
              onPressed: onLog,
              style: FilledButton.styleFrom(
                backgroundColor: const Color(0xFF62B78B),
                foregroundColor: AppColors.deepGreen,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(10),
                ),
              ),
              icon: const Icon(Icons.add_rounded, size: 18),
              label: const Text(
                'Registrar abordagem',
                style: TextStyle(fontWeight: FontWeight.w700, fontSize: 12),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _SectionCard extends StatelessWidget {
  const _SectionCard({
    required this.title,
    required this.icon,
    required this.child,
  });
  final String title;
  final IconData icon;
  final Widget child;
  @override
  Widget build(BuildContext context) => Container(
    padding: const EdgeInsets.all(16),
    decoration: BoxDecoration(
      color: Colors.white,
      borderRadius: BorderRadius.circular(15),
      border: Border.all(color: AppColors.line),
    ),
    child: Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            Icon(icon, size: 17, color: AppColors.green),
            const SizedBox(width: 8),
            Text(
              title,
              style: const TextStyle(fontSize: 13, fontWeight: FontWeight.w700),
            ),
          ],
        ),
        const SizedBox(height: 14),
        child,
      ],
    ),
  );
}

class _ClientFields extends StatelessWidget {
  const _ClientFields({required this.client});
  final Map<String, dynamic> client;
  @override
  Widget build(BuildContext context) {
    const fields = <(String, String)>[
      ('gender', 'Gênero'),
      ('seniorCitizen', 'Pessoa idosa'),
      ('partner', 'Parceiro(a)'),
      ('dependents', 'Dependentes'),
      ('tenure', 'Tempo de casa'),
      ('contract', 'Contrato'),
      ('monthlyCharges', 'Cobrança mensal'),
      ('totalCharges', 'Cobrança total'),
      ('phoneService', 'Telefonia'),
      ('multipleLines', 'Linhas múltiplas'),
      ('internetService', 'Internet'),
      ('onlineSecurity', 'Segurança online'),
      ('onlineBackup', 'Backup online'),
      ('deviceProtection', 'Proteção de dispositivo'),
      ('techSupport', 'Suporte técnico'),
      ('streamingTv', 'Streaming de TV'),
      ('streamingMovies', 'Streaming de filmes'),
      ('paymentMethod', 'Forma de pagamento'),
      ('paperlessBilling', 'Fatura digital'),
    ];
    return LayoutBuilder(
      builder: (context, c) {
        final columns = c.maxWidth > 570 ? 3 : 2;
        final width = (c.maxWidth - (columns - 1) * 10) / columns;
        return Wrap(
          spacing: 10,
          runSpacing: 14,
          children: fields
              .map(
                (f) => SizedBox(
                  width: width,
                  child: _Field(
                    label: f.$2,
                    value: _formatField(f.$1, client[f.$1]),
                  ),
                ),
              )
              .toList(),
        );
      },
    );
  }
}

class _Field extends StatelessWidget {
  const _Field({required this.label, required this.value});
  final String label, value;
  @override
  Widget build(BuildContext context) => Column(
    crossAxisAlignment: CrossAxisAlignment.start,
    children: [
      Text(label, style: const TextStyle(color: AppColors.muted, fontSize: 10)),
      const SizedBox(height: 4),
      Text(
        value,
        maxLines: 2,
        overflow: TextOverflow.ellipsis,
        style: const TextStyle(fontSize: 11, fontWeight: FontWeight.w600),
      ),
    ],
  );
}

class _RiskFactors extends StatelessWidget {
  const _RiskFactors({required this.score});
  final Map<String, dynamic> score;
  @override
  Widget build(BuildContext context) {
    final factors = (score['factors'] as List? ?? []).whereType<Map>().toList();
    return Column(
      children: [
        Row(
          children: [
            Expanded(
              child: _Field(
                label: 'Receita em risco',
                value: _money(score['revenueAtRisk']),
              ),
            ),
            Expanded(
              child: _Field(
                label: 'Lucro anual',
                value: _money(score['annualMargin']),
              ),
            ),
            Expanded(
              child: _Field(
                label: 'Lucro esperado',
                value: _money(score['expectedProfit']),
              ),
            ),
          ],
        ),
        if (factors.isNotEmpty) ...[
          const SizedBox(height: 14),
          ...factors.map((raw) {
            final f = Map<String, dynamic>.from(raw);
            final weight = (f['weight'] as num?)?.toDouble() ?? 0;
            return Padding(
              padding: const EdgeInsets.only(bottom: 9),
              child: Row(
                children: [
                  Expanded(
                    child: Text(
                      f['factor']?.toString() ?? '',
                      style: const TextStyle(fontSize: 11),
                    ),
                  ),
                  const SizedBox(width: 10),
                  SizedBox(
                    width: 90,
                    child: ClipRRect(
                      borderRadius: BorderRadius.circular(5),
                      child: LinearProgressIndicator(
                        value: weight.clamp(0, 1).toDouble(),
                        minHeight: 6,
                        backgroundColor: AppColors.mint,
                        color: AppColors.green,
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  Text(
                    '${(weight * 100).toStringAsFixed(0)}%',
                    style: const TextStyle(
                      fontSize: 10,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ],
              ),
            );
          }),
        ],
      ],
    );
  }
}

class _ActionHistory extends StatelessWidget {
  const _ActionHistory({required this.actions});
  final List<Map<String, dynamic>> actions;
  @override
  Widget build(BuildContext context) {
    if (actions.isEmpty)
      return const Text(
        'Nenhuma abordagem registrada.',
        style: TextStyle(fontSize: 11, color: AppColors.muted),
      );
    return Column(
      children: actions
          .map(
            (a) => Padding(
              padding: const EdgeInsets.only(bottom: 10),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Container(
                    width: 8,
                    height: 8,
                    margin: const EdgeInsets.only(top: 4),
                    decoration: const BoxDecoration(
                      color: AppColors.green,
                      shape: BoxShape.circle,
                    ),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          a['type']?.toString() ?? '',
                          style: const TextStyle(
                            fontSize: 11,
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                        const SizedBox(height: 3),
                        Text(
                          '${a['outcome'] ?? 'Sem status'} · ${a['owner'] ?? 'Sem responsável'}',
                          style: const TextStyle(
                            fontSize: 10,
                            color: AppColors.muted,
                          ),
                        ),
                        if ((a['notes']?.toString() ?? '').isNotEmpty)
                          Padding(
                            padding: const EdgeInsets.only(top: 3),
                            child: Text(
                              a['notes'].toString(),
                              style: const TextStyle(
                                fontSize: 10,
                                color: AppColors.muted,
                              ),
                            ),
                          ),
                      ],
                    ),
                  ),
                  Text(
                    _date(a['date']?.toString()),
                    style: const TextStyle(fontSize: 9, color: AppColors.muted),
                  ),
                ],
              ),
            ),
          )
          .toList(),
    );
  }
}

class _RegisterActionDialog extends StatefulWidget {
  const _RegisterActionDialog({
    required this.customerId,
    required this.repository,
    required this.options,
    required this.initialType,
  });
  final String customerId, initialType;
  final QueueRepository repository;
  final List<ActionOption> options;
  @override
  State<_RegisterActionDialog> createState() => _RegisterActionDialogState();
}

class _RegisterActionDialogState extends State<_RegisterActionDialog> {
  final _form = GlobalKey<FormState>();
  final _owner = TextEditingController();
  final _notes = TextEditingController();
  late String _type, _outcome = 'Em andamento';
  bool _saving = false;
  static const outcomes = ['Em andamento', 'Retido', 'Perdido', 'Sem resposta'];
  @override
  void initState() {
    super.initState();
    _type = widget.initialType;
  }

  @override
  void dispose() {
    _owner.dispose();
    _notes.dispose();
    super.dispose();
  }

  Future<void> _save() async {
    if (!_form.currentState!.validate()) return;
    setState(() => _saving = true);
    try {
      await widget.repository.createAction(
        customerId: widget.customerId,
        type: _type,
        owner: _owner.text.trim(),
        outcome: _outcome,
        notes: _notes.text,
      );
      if (mounted) Navigator.pop(context, true);
    } catch (error) {
      if (mounted) {
        setState(() => _saving = false);
        ScaffoldMessenger.of(context)
            .showSnackBar(SnackBar(content: Text(error.toString())));
      }
    }
  }

  @override
  Widget build(BuildContext context) => AlertDialog(
    title: const Text('Registrar abordagem'),
    content: SizedBox(
      width: 460,
      child: Form(
        key: _form,
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              DropdownButtonFormField<String>(
                value: widget.options.any((e) => e.action == _type)
                    ? _type
                    : null,
                isExpanded: true,
                decoration: const InputDecoration(labelText: 'Ação realizada'),
                items: widget.options
                    .map(
                      (e) => DropdownMenuItem(
                        value: e.action,
                        child: Text(e.action, overflow: TextOverflow.ellipsis),
                      ),
                    )
                    .toList(),
                onChanged: (v) {
                  if (v != null) setState(() => _type = v);
                },
                validator: (v) => v == null ? 'Selecione uma ação.' : null,
              ),
              const SizedBox(height: 12),
              TextFormField(
                controller: _owner,
                decoration: const InputDecoration(labelText: 'Responsável'),
                validator: (v) => (v?.trim().isEmpty ?? true)
                    ? 'Informe o responsável.'
                    : null,
              ),
              const SizedBox(height: 12),
              DropdownButtonFormField<String>(
                value: _outcome,
                decoration: const InputDecoration(labelText: 'Status'),
                items: outcomes
                    .map((e) => DropdownMenuItem(value: e, child: Text(e)))
                    .toList(),
                onChanged: (v) {
                  if (v != null) setState(() => _outcome = v);
                },
              ),
              const SizedBox(height: 12),
              TextFormField(
                controller: _notes,
                maxLines: 3,
                decoration: const InputDecoration(
                  labelText: 'Observações (opcional)',
                  alignLabelWithHint: true,
                ),
              ),
            ],
          ),
        ),
      ),
    ),
    actions: [
      TextButton(
        onPressed: _saving ? null : () => Navigator.pop(context, false),
        child: const Text('Cancelar'),
      ),
      FilledButton(
        onPressed: _saving ? null : _save,
        child: _saving
            ? const SizedBox(
                width: 16,
                height: 16,
                child: CircularProgressIndicator(strokeWidth: 2),
              )
            : const Text('Salvar'),
      ),
    ],
  );
}

String _formatField(String key, dynamic value) {
  if (value == null || value == '') return '—';
  if (key == 'monthlyCharges' || key == 'totalCharges') return _money(value);
  if (key == 'tenure') return '$value meses';
  if (value is bool) return value ? 'Sim' : 'Não';
  const translate = {
    'Month-to-month': 'Mensal',
    'One year': '1 ano',
    'Two year': '2 anos',
    'Fiber optic': 'Fibra óptica',
    'DSL': 'DSL',
    'No': 'Não',
    'Yes': 'Sim',
    'Electronic check': 'Débito eletrônico',
    'Mailed check': 'Boleto enviado',
  };
  return translate[value.toString()] ?? value.toString();
}

String _money(dynamic value) {
  final v = (value as num?)?.toDouble() ?? 0;
  return 'R\$ ${v.toStringAsFixed(2).replaceAll('.', ',')}';
}

String _date(String? value) {
  if (value == null) return '';
  final d = DateTime.tryParse(value)?.toLocal();
  return d == null
      ? value
      : '${d.day.toString().padLeft(2, '0')}/${d.month.toString().padLeft(2, '0')}/${d.year}';
}
