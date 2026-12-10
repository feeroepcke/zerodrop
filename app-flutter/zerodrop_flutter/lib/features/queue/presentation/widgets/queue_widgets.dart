import 'package:flutter/material.dart';
import '../../domain/queue_models.dart';

abstract final class QueueColors {
  static const navy = Color(0xFF0B214B);
  static const navyDark = Color(0xFF071A3D);
  static const blue = Color(0xFF1769D2);
  static const blueLight = Color(0xFFE9F1FF);
  static const canvas = Color(0xFFF4F7FC);
  static const ink = Color(0xFF172A4D);
  static const muted = Color(0xFF6F7C91);
  static const line = Color(0xFFE4EAF3);
  static const red = Color(0xFFCF5660);
  static const amber = Color(0xFFC48224);
  static const green = Color(0xFF25856A);
}

class QueueSidebar extends StatelessWidget {
  const QueueSidebar({super.key});

  @override
  Widget build(BuildContext context) => Container(
        width: 234,
        color: QueueColors.navy,
        padding: const EdgeInsets.fromLTRB(16, 18, 12, 18),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Container(
                  width: 38,
                  height: 38,
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(11),
                  ),
                  child: const Icon(
                    Icons.track_changes_rounded,
                    color: QueueColors.blue,
                    size: 26,
                  ),
                ),
                const SizedBox(width: 10),
                const Text(
                  'ZeroDrop.',
                  style: TextStyle(
                    color: Colors.white,
                    fontSize: 19,
                    fontWeight: FontWeight.w800,
                    letterSpacing: -.5,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 32),
            const _SidebarLabel('OPERAÇÃO'),
            const SizedBox(height: 10),
            const _SidebarItem(
              icon: Icons.receipt_long_outlined,
              label: 'Fila priorizada',
              selected: true,
            ),
            const _SidebarItem(
              icon: Icons.center_focus_strong_rounded,
              label: 'Modo Foco',
            ),
            const _SidebarItem(
              icon: Icons.bar_chart_rounded,
              label: 'O que está\nfuncionando',
            ),
            const _SidebarItem(
              icon: Icons.trending_up_rounded,
              label: 'Resultados do modelo',
            ),
            const SizedBox(height: 20),
            const _SidebarLabel('MONITORAMENTO'),
            const SizedBox(height: 10),
            const _SidebarItem(
              icon: Icons.desktop_windows_outlined,
              label: 'Modo Telão',
            ),
            const _SidebarItem(
              icon: Icons.settings_outlined,
              label: 'Configurar telão',
            ),
            const Spacer(),
            Container(
              padding: const EdgeInsets.all(11),
              decoration: BoxDecoration(
                color: Colors.white.withValues(alpha: .08),
                borderRadius: BorderRadius.circular(13),
              ),
              child: const Row(
                children: [
                  CircleAvatar(
                    radius: 16,
                    backgroundColor: Color(0xFFD9E8FF),
                    child: Icon(
                      Icons.people_alt_rounded,
                      color: QueueColors.navy,
                      size: 17,
                    ),
                  ),
                  SizedBox(width: 10),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          'Operação de retenção',
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(
                            color: Colors.white,
                            fontSize: 11,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                        SizedBox(height: 3),
                        Text(
                          'ZeroDrop',
                          style:
                              TextStyle(color: Color(0xFFB8C8E2), fontSize: 10),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      );
}

class _SidebarLabel extends StatelessWidget {
  const _SidebarLabel(this.label);
  final String label;
  @override
  Widget build(BuildContext context) => Padding(
        padding: const EdgeInsets.only(left: 8),
        child: Text(
          label,
          style: const TextStyle(
            color: Color(0xFF9FB1CC),
            fontSize: 10,
            fontWeight: FontWeight.w700,
            letterSpacing: 1.1,
          ),
        ),
      );
}

class _SidebarItem extends StatelessWidget {
  const _SidebarItem({
    required this.icon,
    required this.label,
    this.selected = false,
  });
  final IconData icon;
  final String label;
  final bool selected;

  @override
  Widget build(BuildContext context) => Container(
        margin: const EdgeInsets.only(bottom: 4),
        decoration: BoxDecoration(
          color: selected ? QueueColors.blue : Colors.transparent,
          borderRadius: BorderRadius.circular(9),
          border: selected
              ? const Border(
                  left: BorderSide(color: Color(0xFF7BB4FF), width: 3))
              : null,
        ),
        child: ListTile(
          dense: true,
          minLeadingWidth: 20,
          horizontalTitleGap: 10,
          contentPadding:
              const EdgeInsets.symmetric(horizontal: 10, vertical: 0),
          leading: Icon(
            icon,
            size: 17,
            color: selected ? Colors.white : const Color(0xFFC0CEE2),
          ),
          title: Text(
            label,
            style: TextStyle(
              fontSize: 11,
              height: 1.25,
              fontWeight: selected ? FontWeight.w700 : FontWeight.w500,
              color: selected ? Colors.white : const Color(0xFFD4DEEC),
            ),
          ),
        ),
      );
}

class QueueTopBar extends StatelessWidget {
  const QueueTopBar({super.key, required this.wide, required this.connected});
  final bool wide;
  final bool connected;

  @override
  Widget build(BuildContext context) {
    final date = _formattedDate(DateTime.now());
    return Container(
      height: 64,
      padding: EdgeInsets.symmetric(horizontal: wide ? 30 : 16),
      decoration: const BoxDecoration(
        color: Colors.white,
        border: Border(bottom: BorderSide(color: QueueColors.line)),
      ),
      child: Row(
        children: [
          if (wide) ...[
            const Text('Operação', style: TextStyle(color: QueueColors.muted)),
            const Padding(
              padding: EdgeInsets.symmetric(horizontal: 12),
              child:
                  Icon(Icons.chevron_right, size: 17, color: QueueColors.muted),
            ),
            const Text(
              'Fila priorizada',
              style: TextStyle(
                  fontWeight: FontWeight.w700, color: QueueColors.ink),
            ),
          ] else ...[
            const Icon(Icons.track_changes_rounded, color: QueueColors.blue),
            const SizedBox(width: 8),
            const Text('ZeroDrop',
                style: TextStyle(fontWeight: FontWeight.w700)),
          ],
          const Spacer(),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 11, vertical: 7),
            decoration: BoxDecoration(
              color:
                  connected ? QueueColors.blueLight : const Color(0xFFFFF1E8),
              borderRadius: BorderRadius.circular(18),
            ),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Icon(
                  Icons.circle,
                  size: 7,
                  color: connected ? QueueColors.blue : QueueColors.amber,
                ),
                const SizedBox(width: 6),
                Text(
                  connected ? 'API conectada' : 'Aguardando API',
                  style: TextStyle(
                    color: connected ? QueueColors.navy : QueueColors.amber,
                    fontSize: 10,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ],
            ),
          ),
          if (wide) ...[
            const SizedBox(width: 16),
            const Icon(Icons.calendar_today_outlined,
                size: 15, color: QueueColors.muted),
            const SizedBox(width: 7),
            Text(date,
                style: const TextStyle(fontSize: 11, color: QueueColors.muted)),
          ],
        ],
      ),
    );
  }
}

class QueueHero extends StatelessWidget {
  const QueueHero({super.key, required this.onStart});
  final VoidCallback onStart;

  @override
  Widget build(BuildContext context) => Container(
        height: 188,
        clipBehavior: Clip.antiAlias,
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(16),
          gradient: const LinearGradient(
            colors: [
              QueueColors.navyDark,
              Color(0xFF154F9F),
              Color(0xFF1769D2)
            ],
            begin: Alignment.centerLeft,
            end: Alignment.centerRight,
          ),
        ),
        child: Stack(
          children: [
            Positioned.fill(
              child: CustomPaint(painter: _RadarPainter()),
            ),
            Positioned.fill(
              child: Padding(
                padding: const EdgeInsets.fromLTRB(26, 22, 26, 22),
                child: Row(
                  children: [
                    Expanded(
                      flex: 3,
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          Container(
                            padding: const EdgeInsets.symmetric(
                                horizontal: 10, vertical: 6),
                            decoration: BoxDecoration(
                              color: Colors.white.withValues(alpha: .13),
                              borderRadius: BorderRadius.circular(18),
                            ),
                            child: const Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Icon(Icons.my_location_rounded,
                                    size: 12, color: Color(0xFFB9D8FF)),
                                SizedBox(width: 6),
                                Text(
                                  'CENTRAL DE RETENÇÃO',
                                  style: TextStyle(
                                      color: Color(0xFFD6E7FF),
                                      fontSize: 10,
                                      fontWeight: FontWeight.w700,
                                      letterSpacing: .9),
                                ),
                              ],
                            ),
                          ),
                          const SizedBox(height: 12),
                          const Text(
                            'Fila priorizada',
                            style: TextStyle(
                                color: Colors.white,
                                fontSize: 30,
                                height: 1,
                                fontWeight: FontWeight.w800,
                                letterSpacing: -.8),
                          ),
                          const SizedBox(height: 10),
                          const Text(
                            'Identifique quem precisa de atenção agora e aborde\ncada cliente com a ação certa.',
                            style: TextStyle(
                                color: Color(0xFFDCE9FA),
                                fontSize: 12,
                                height: 1.4),
                          ),
                        ],
                      ),
                    ),
                    const Spacer(),
                    SizedBox(
                      width: 166,
                      child: FilledButton.icon(
                        onPressed: onStart,
                        icon: const Icon(Icons.play_arrow_rounded, size: 17),
                        label: const Text('Começar fila',
                            style: TextStyle(
                                fontSize: 11, fontWeight: FontWeight.w700)),
                        style: FilledButton.styleFrom(
                          backgroundColor: const Color(0xFF2477E3),
                          foregroundColor: Colors.white,
                          padding: const EdgeInsets.symmetric(
                              horizontal: 13, vertical: 13),
                          shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(9)),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      );
}

class _RadarPainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final center = Offset(size.width * .78, size.height * .52);
    final maxRadius = size.height * .9;
    final ringPaint = Paint()
      ..color = const Color(0xFFB8D5FB).withValues(alpha: .22)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1;
    for (var i = 1; i <= 4; i++) {
      canvas.drawCircle(center, maxRadius * i / 4, ringPaint);
    }
    final linePaint = Paint()
      ..color = const Color(0xFFB8D5FB).withValues(alpha: .16)
      ..strokeWidth = 1;
    canvas.drawLine(Offset(center.dx - maxRadius, center.dy),
        Offset(center.dx + maxRadius, center.dy), linePaint);
    canvas.drawLine(Offset(center.dx, center.dy - maxRadius),
        Offset(center.dx, center.dy + maxRadius), linePaint);
    final sweep = Path()
      ..moveTo(center.dx, center.dy)
      ..lineTo(center.dx + maxRadius * .78, center.dy - maxRadius * .8)
      ..lineTo(center.dx + maxRadius * .92, center.dy + maxRadius * .12)
      ..close();
    canvas.drawPath(
        sweep, Paint()..color = const Color(0xFF67A9FF).withValues(alpha: .13));
    for (final point in <Offset>[
      Offset(center.dx - maxRadius * .72, center.dy + maxRadius * .28),
      Offset(center.dx - maxRadius * .34, center.dy - maxRadius * .44),
      Offset(center.dx + maxRadius * .58, center.dy - maxRadius * .5),
      Offset(center.dx + maxRadius * .36, center.dy + maxRadius * .47),
      center,
    ]) {
      canvas.drawCircle(point, point == center ? 4 : 2.5,
          Paint()..color = const Color(0xFF8DC2FF));
    }
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class QueueSummaryCards extends StatelessWidget {
  const QueueSummaryCards(
      {super.key, required this.summary, this.totalInQueue});
  final QueueSummary summary;
  final int? totalInQueue;

  @override
  Widget build(BuildContext context) {
    final cards = <_MetricData>[
      _MetricData(
          'Clientes na fila',
          totalInQueue ?? summary.totalClients,
          'Em monitoramento',
          Icons.people_alt_outlined,
          QueueColors.blue,
          const Color(0xFFEAF2FF)),
      _MetricData(
          'Alto risco',
          summary.actNow,
          '${_number(summary.highRiskNotApproached)} ainda não abordados',
          Icons.warning_amber_rounded,
          QueueColors.red,
          const Color(0xFFFFECEC)),
      _MetricData(
          'Abordagens pendentes',
          summary.pendingApproaches,
          'Aguardando primeiro contato',
          Icons.schedule_rounded,
          QueueColors.amber,
          const Color(0xFFFFF3E2)),
      _MetricData(
          'Abordagens concluídas',
          summary.concludedApproaches,
          '${_number(summary.actionsLoggedToday)} ações registradas hoje',
          Icons.check_circle_outline_rounded,
          QueueColors.green,
          const Color(0xFFE7F5EE)),
    ];
    return LayoutBuilder(builder: (context, constraints) {
      final columns = constraints.maxWidth > 920
          ? 4
          : constraints.maxWidth > 580
              ? 2
              : 1;
      final width = (constraints.maxWidth - (columns - 1) * 12) / columns;
      return Wrap(
        spacing: 12,
        runSpacing: 12,
        children: cards
            .map((data) =>
                SizedBox(width: width, child: _MetricCard(data: data)))
            .toList(),
      );
    });
  }
}

class _MetricData {
  const _MetricData(
      this.label, this.value, this.caption, this.icon, this.color, this.tint);
  final String label;
  final int value;
  final String caption;
  final IconData icon;
  final Color color;
  final Color tint;
}

class _MetricCard extends StatelessWidget {
  const _MetricCard({required this.data});
  final _MetricData data;

  @override
  Widget build(BuildContext context) => Container(
        height: 122,
        padding: const EdgeInsets.all(15),
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(13),
          border: Border.all(color: QueueColors.line),
          boxShadow: const [
            BoxShadow(
                color: Color(0x080B214B), blurRadius: 10, offset: Offset(0, 3))
          ],
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(children: [
              Container(
                  width: 31,
                  height: 31,
                  decoration: BoxDecoration(
                      color: data.tint, borderRadius: BorderRadius.circular(9)),
                  child: Icon(data.icon, size: 17, color: data.color)),
              const SizedBox(width: 9),
              Expanded(
                  child: Text(data.label,
                      style: const TextStyle(
                          color: QueueColors.ink,
                          fontSize: 11,
                          fontWeight: FontWeight.w600))),
            ]),
            const SizedBox(height: 9),
            Text(_number(data.value),
                style: const TextStyle(
                    color: QueueColors.navy,
                    fontSize: 25,
                    height: 1,
                    fontWeight: FontWeight.w800,
                    letterSpacing: -.5)),
            const SizedBox(height: 5),
            Text(data.caption,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: const TextStyle(color: QueueColors.muted, fontSize: 10)),
          ],
        ),
      );
}

class QueuePanel extends StatefulWidget {
  const QueuePanel({
    super.key,
    required this.page,
    required this.loading,
    required this.error,
    required this.pageIndex,
    required this.pageSize,
    required this.queue,
    required this.contract,
    required this.internetService,
    required this.status,
    required this.onSearch,
    required this.onQueue,
    required this.onContract,
    required this.onInternetService,
    required this.onStatus,
    required this.onRetry,
    required this.onOpenClient,
    required this.onPage,
    required this.onPageSize,
  });

  final QueuePage? page;
  final bool loading;
  final String? error;
  final int pageIndex;
  final int pageSize;
  final String queue, contract, internetService, status;
  final ValueChanged<String> onSearch,
      onQueue,
      onContract,
      onInternetService,
      onStatus;
  final VoidCallback onRetry;
  final ValueChanged<QueueItem> onOpenClient;
  final ValueChanged<int> onPage, onPageSize;

  @override
  State<QueuePanel> createState() => _QueuePanelState();
}

class _QueuePanelState extends State<QueuePanel> {
  bool _filtersVisible = true;

  @override
  Widget build(BuildContext context) => Container(
        padding: const EdgeInsets.fromLTRB(16, 15, 16, 12),
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(14),
          border: Border.all(color: QueueColors.line),
          boxShadow: const [
            BoxShadow(
                color: Color(0x070B214B), blurRadius: 10, offset: Offset(0, 3))
          ],
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(crossAxisAlignment: CrossAxisAlignment.start, children: [
              Expanded(
                  child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                    Row(children: [
                      const Text('Clientes priorizados',
                          style: TextStyle(
                              fontSize: 15,
                              fontWeight: FontWeight.w800,
                              color: QueueColors.navy)),
                      const SizedBox(width: 8),
                      Container(
                          padding: const EdgeInsets.symmetric(
                              horizontal: 7, vertical: 3),
                          decoration: BoxDecoration(
                              color: QueueColors.blueLight,
                              borderRadius: BorderRadius.circular(10)),
                          child: Text(_number(widget.page?.totalElements ?? 0),
                              style: const TextStyle(
                                  fontSize: 10,
                                  color: QueueColors.blue,
                                  fontWeight: FontWeight.w700))),
                    ]),
                    const SizedBox(height: 5),
                    const Text(
                        'Ordenados do maior para o menor risco de cancelamento.',
                        style:
                            TextStyle(fontSize: 10, color: QueueColors.muted)),
                  ])),
              OutlinedButton.icon(
                onPressed: () =>
                    setState(() => _filtersVisible = !_filtersVisible),
                icon: const Icon(Icons.tune_rounded, size: 16),
                label: Text(_filtersVisible ? 'Filtros' : 'Filtros'),
                style: OutlinedButton.styleFrom(
                    foregroundColor: QueueColors.ink,
                    side: const BorderSide(color: QueueColors.line),
                    padding:
                        const EdgeInsets.symmetric(horizontal: 12, vertical: 9),
                    textStyle: const TextStyle(
                        fontSize: 11, fontWeight: FontWeight.w600),
                    shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(8))),
              ),
            ]),
            if (_filtersVisible) ...[
              const SizedBox(height: 15),
              QueueFilters(
                queue: widget.queue,
                contract: widget.contract,
                internetService: widget.internetService,
                status: widget.status,
                onSearch: widget.onSearch,
                onQueue: widget.onQueue,
                onContract: widget.onContract,
                onInternetService: widget.onInternetService,
                onStatus: widget.onStatus,
              ),
            ],
            const SizedBox(height: 13),
            if (widget.loading && widget.page == null)
              const Padding(
                  padding: EdgeInsets.all(40),
                  child: Center(
                      child:
                          CircularProgressIndicator(color: QueueColors.blue)))
            else if (widget.error != null && widget.page == null)
              _QueueError(message: widget.error!, onRetry: widget.onRetry)
            else if (widget.page != null) ...[
              LayoutBuilder(builder: (context, constraints) {
                final wide = constraints.maxWidth >= 760;
                return Column(children: [
                  if (wide) const _QueueTableHeader(),
                  if (widget.page!.items.isEmpty)
                    const Padding(
                        padding: EdgeInsets.all(34),
                        child: Center(
                            child: Text(
                                'Nenhum cliente encontrado com esses filtros.',
                                style: TextStyle(
                                    color: QueueColors.muted, fontSize: 12))))
                  else
                    ...widget.page!.items.map((item) => _QueueRow(
                        item: item,
                        wide: wide,
                        onTap: () => widget.onOpenClient(item))),
                ]);
              }),
              const SizedBox(height: 8),
              QueuePagination(
                  page: widget.page!,
                  pageIndex: widget.pageIndex,
                  pageSize: widget.pageSize,
                  onPage: widget.onPage,
                  onPageSize: widget.onPageSize),
            ] else
              const SizedBox(height: 30),
            if (widget.error != null && widget.page != null)
              Padding(
                  padding: const EdgeInsets.only(top: 8),
                  child: Text(widget.error!,
                      style: const TextStyle(
                          color: QueueColors.red, fontSize: 11))),
          ],
        ),
      );
}

class QueueFilters extends StatelessWidget {
  const QueueFilters({
    super.key,
    required this.queue,
    required this.contract,
    required this.internetService,
    required this.status,
    required this.onSearch,
    required this.onQueue,
    required this.onContract,
    required this.onInternetService,
    required this.onStatus,
  });
  final String queue, contract, internetService, status;
  final ValueChanged<String> onSearch,
      onQueue,
      onContract,
      onInternetService,
      onStatus;

  @override
  Widget build(BuildContext context) =>
      LayoutBuilder(builder: (context, constraints) {
        final searchWidth = constraints.maxWidth > 900
            ? 226.0
            : constraints.maxWidth > 600
                ? 190.0
                : constraints.maxWidth;
        final filterWidth = constraints.maxWidth > 900
            ? (constraints.maxWidth - searchWidth - 36) / 4
            : constraints.maxWidth > 600
                ? (constraints.maxWidth - 12) / 2
                : constraints.maxWidth;
        return Wrap(spacing: 8, runSpacing: 11, children: [
          SizedBox(
              width: searchWidth,
              child: _FilterField(
                  label: 'Buscar cliente',
                  child: TextField(
                      onChanged: onSearch,
                      style: const TextStyle(fontSize: 11),
                      decoration: const InputDecoration(
                          hintText: 'Nome ou ID do cliente',
                          prefixIcon: Icon(Icons.search_rounded, size: 16),
                          contentPadding: EdgeInsets.symmetric(
                              horizontal: 10, vertical: 10),
                          isDense: true,
                          border: InputBorder.none)))),
          SizedBox(
              width: filterWidth,
              child: _FilterField(
                  label: 'Faixa de risco',
                  child: _FilterSelect(
                      value: queue,
                      values: const {
                        '': 'Todas as faixas',
                        'Agir agora': 'Alto risco',
                        'Ação barata': 'Médio risco',
                        'Deixar quieto': 'Baixo risco'
                      },
                      onChanged: onQueue))),
          SizedBox(
              width: filterWidth,
              child: _FilterField(
                  label: 'Tipo de contrato',
                  child: _FilterSelect(
                      value: contract,
                      values: const {
                        '': 'Todos os contratos',
                        'Month-to-month': 'Sem fidelidade',
                        'One year': 'Fidelidade anual',
                        'Two year': 'Fidelidade de 2 anos'
                      },
                      onChanged: onContract))),
          SizedBox(
              width: filterWidth,
              child: _FilterField(
                  label: 'Serviço de internet',
                  child: _FilterSelect(
                      value: internetService,
                      values: const {
                        '': 'Todos os serviços',
                        'Fiber optic': 'Fibra óptica',
                        'DSL': 'DSL',
                        'No': 'Sem internet'
                      },
                      onChanged: onInternetService))),
          SizedBox(
              width: filterWidth,
              child: _FilterField(
                  label: 'Status da abordagem',
                  child: _FilterSelect(
                      value: status,
                      values: const {
                        '': 'Todos os status',
                        'NOT_APPROACHED': 'Sem abordagem',
                        'PENDING': 'Pendente',
                        'APPROACHED': 'Em andamento',
                        'CONCLUDED': 'Concluída'
                      },
                      onChanged: onStatus))),
        ]);
      });
}

class _FilterField extends StatelessWidget {
  const _FilterField({required this.label, required this.child});
  final String label;
  final Widget child;
  @override
  Widget build(BuildContext context) =>
      Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Padding(
            padding: const EdgeInsets.only(left: 1, bottom: 5),
            child: Text(label,
                style: const TextStyle(
                    fontSize: 10,
                    color: QueueColors.ink,
                    fontWeight: FontWeight.w600))),
        Container(
            height: 38,
            decoration: BoxDecoration(
                color: Colors.white,
                border: Border.all(color: QueueColors.line),
                borderRadius: BorderRadius.circular(8)),
            child: child),
      ]);
}

class _FilterSelect extends StatelessWidget {
  const _FilterSelect(
      {required this.value, required this.values, required this.onChanged});
  final String value;
  final Map<String, String> values;
  final ValueChanged<String> onChanged;
  @override
  Widget build(BuildContext context) => DropdownButtonHideUnderline(
          child: DropdownButton<String>(
        value: value,
        isExpanded: true,
        isDense: true,
        padding: const EdgeInsets.symmetric(horizontal: 9),
        icon: const Icon(Icons.keyboard_arrow_down_rounded,
            size: 17, color: QueueColors.muted),
        style: const TextStyle(fontSize: 10, color: QueueColors.ink),
        items: values.entries
            .map((entry) => DropdownMenuItem(
                value: entry.key,
                child: Text(entry.value,
                    maxLines: 1, overflow: TextOverflow.ellipsis)))
            .toList(),
        onChanged: (next) {
          if (next != null) onChanged(next);
        },
      ));
}

class _QueueTableHeader extends StatelessWidget {
  const _QueueTableHeader();
  @override
  Widget build(BuildContext context) => Container(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 11),
        decoration: const BoxDecoration(
            border: Border(bottom: BorderSide(color: QueueColors.line))),
        child: const Row(children: [
          Expanded(flex: 22, child: Text('Cliente', style: _tableHeaderStyle)),
          Expanded(
              flex: 14,
              child: Text('Score de risco', style: _tableHeaderStyle)),
          Expanded(
              flex: 23,
              child: Text('Principal motivo', style: _tableHeaderStyle)),
          Expanded(
              flex: 24, child: Text('Ação sugerida', style: _tableHeaderStyle)),
          Expanded(flex: 17, child: Text('Status', style: _tableHeaderStyle)),
        ]),
      );
}

const _tableHeaderStyle = TextStyle(
    color: QueueColors.muted, fontSize: 9, fontWeight: FontWeight.w700);

class _QueueRow extends StatelessWidget {
  const _QueueRow(
      {required this.item, required this.wide, required this.onTap});
  final QueueItem item;
  final bool wide;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final riskColor = item.queue == 'Agir agora'
        ? QueueColors.red
        : item.queue == 'Ação barata'
            ? QueueColors.amber
            : QueueColors.green;
    final riskLabel = item.queue == 'Agir agora'
        ? 'Alto'
        : item.queue == 'Ação barata'
            ? 'Médio'
            : 'Baixo';
    final status = item.latestActionOutcome?.trim().isNotEmpty == true
        ? item.latestActionOutcome!
        : 'Sem abordagem';
    final statusColor = status == 'Sem abordagem' || status == 'Pendente'
        ? QueueColors.amber
        : status == 'Em andamento'
            ? QueueColors.blue
            : QueueColors.green;
    final scoreCell = Row(children: [
      Text((item.score * 100).toStringAsFixed(0),
          style: const TextStyle(
              color: QueueColors.navy,
              fontSize: 18,
              fontWeight: FontWeight.w800)),
      const SizedBox(width: 6),
      Container(
          padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 3),
          decoration: BoxDecoration(
              color: riskColor.withValues(alpha: .1),
              borderRadius: BorderRadius.circular(10)),
          child: Text(riskLabel,
              style: TextStyle(
                  color: riskColor, fontSize: 9, fontWeight: FontWeight.w700))),
    ]);
    final customer = Row(children: [
      Container(
          width: 32,
          height: 32,
          alignment: Alignment.center,
          decoration: BoxDecoration(
              color: QueueColors.blueLight,
              borderRadius: BorderRadius.circular(9)),
          child: Text(_initials(item.customerId),
              style: const TextStyle(
                  color: QueueColors.blue,
                  fontSize: 10,
                  fontWeight: FontWeight.w800))),
      const SizedBox(width: 9),
      Expanded(
          child:
              Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Text(item.customerId,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: const TextStyle(
                color: QueueColors.ink,
                fontSize: 10,
                fontWeight: FontWeight.w700)),
        const SizedBox(height: 3),
        Text('Posição ${item.position}',
            style: const TextStyle(color: QueueColors.muted, fontSize: 9)),
      ])),
    ]);
    final factor = Text(item.dominantFactor.isEmpty ? '—' : item.dominantFactor,
        maxLines: 2,
        overflow: TextOverflow.ellipsis,
        style:
            const TextStyle(color: QueueColors.ink, fontSize: 10, height: 1.3));
    final action = Text(
        item.suggestedAction.isEmpty ? '—' : item.suggestedAction,
        maxLines: 2,
        overflow: TextOverflow.ellipsis,
        style: const TextStyle(
            color: QueueColors.ink,
            fontSize: 10,
            height: 1.3,
            fontWeight: FontWeight.w600));
    final statusBadge = Container(
        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 5),
        decoration: BoxDecoration(
            color: statusColor.withValues(alpha: .1),
            borderRadius: BorderRadius.circular(12)),
        child: Text(status,
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: TextStyle(
                color: statusColor, fontSize: 9, fontWeight: FontWeight.w600)));

    return Material(
        color: Colors.transparent,
        child: InkWell(
            onTap: onTap,
            child: Container(
              constraints: const BoxConstraints(minHeight: 58),
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 9),
              decoration: const BoxDecoration(
                  border: Border(bottom: BorderSide(color: QueueColors.line))),
              child: wide
                  ? Row(children: [
                      Expanded(flex: 22, child: customer),
                      Expanded(flex: 14, child: scoreCell),
                      Expanded(flex: 23, child: factor),
                      Expanded(flex: 24, child: action),
                      Expanded(
                          flex: 17,
                          child: Align(
                              alignment: Alignment.centerLeft,
                              child: statusBadge))
                    ])
                  : Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                          Row(children: [Expanded(child: customer), scoreCell]),
                          const SizedBox(height: 10),
                          Row(children: [
                            Expanded(child: factor),
                            const SizedBox(width: 10),
                            statusBadge
                          ]),
                          const SizedBox(height: 6),
                          Row(children: [
                            const Text('Ação sugerida: ',
                                style: TextStyle(
                                    fontSize: 9, color: QueueColors.muted)),
                            Expanded(child: action)
                          ])
                        ]),
            )));
  }
}

class QueuePagination extends StatelessWidget {
  const QueuePagination(
      {super.key,
      required this.page,
      required this.pageIndex,
      required this.pageSize,
      required this.onPage,
      required this.onPageSize});
  final QueuePage page;
  final int pageIndex, pageSize;
  final ValueChanged<int> onPage, onPageSize;

  @override
  Widget build(BuildContext context) {
    final total = page.totalElements;
    final first = total == 0 ? 0 : pageIndex * pageSize + 1;
    final last = (pageIndex * pageSize + page.items.length).clamp(0, total);
    final lastPage = (page.totalPages - 1).clamp(0, 100000);
    final start = (pageIndex - 1).clamp(0, lastPage);
    final end = page.totalPages == 0 ? -1 : (start + 3).clamp(start, lastPage);
    return Wrap(
        alignment: WrapAlignment.spaceBetween,
        crossAxisAlignment: WrapCrossAlignment.center,
        spacing: 12,
        runSpacing: 8,
        children: [
          Text('$first–$last de ${_number(total)} clientes',
              style: const TextStyle(color: QueueColors.muted, fontSize: 10)),
          Row(mainAxisSize: MainAxisSize.min, children: [
            const Text('Por página',
                style: TextStyle(color: QueueColors.muted, fontSize: 9)),
            const SizedBox(width: 5),
            DropdownButtonHideUnderline(
                child: DropdownButton<int>(
                    value: pageSize,
                    isDense: true,
                    items: const [6, 12, 24]
                        .map((n) =>
                            DropdownMenuItem(value: n, child: Text('$n')))
                        .toList(),
                    onChanged: (n) {
                      if (n != null) onPageSize(n);
                    })),
            const SizedBox(width: 12),
            IconButton(
                tooltip: 'Página anterior',
                visualDensity: VisualDensity.compact,
                onPressed: pageIndex > 0 ? () => onPage(pageIndex - 1) : null,
                icon: const Icon(Icons.chevron_left_rounded, size: 18)),
            for (var i = start; i <= end; i++)
              Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 2),
                  child: InkWell(
                      onTap: () => onPage(i),
                      borderRadius: BorderRadius.circular(6),
                      child: Container(
                          width: 25,
                          height: 25,
                          alignment: Alignment.center,
                          decoration: BoxDecoration(
                              color: i == pageIndex
                                  ? QueueColors.blue
                                  : Colors.transparent,
                              borderRadius: BorderRadius.circular(6)),
                          child: Text('${i + 1}',
                              style: TextStyle(
                                  color: i == pageIndex
                                      ? Colors.white
                                      : QueueColors.muted,
                                  fontSize: 10,
                                  fontWeight: FontWeight.w600))))),
            IconButton(
                tooltip: 'Próxima página',
                visualDensity: VisualDensity.compact,
                onPressed: pageIndex + 1 < page.totalPages
                    ? () => onPage(pageIndex + 1)
                    : null,
                icon: const Icon(Icons.chevron_right_rounded, size: 18)),
          ]),
        ]);
  }
}

class _QueueError extends StatelessWidget {
  const _QueueError({required this.message, required this.onRetry});
  final String message;
  final VoidCallback onRetry;
  @override
  Widget build(BuildContext context) => Padding(
      padding: const EdgeInsets.all(28),
      child: Column(children: [
        const Icon(Icons.cloud_off_rounded, color: QueueColors.amber, size: 32),
        const SizedBox(height: 8),
        Text(message,
            textAlign: TextAlign.center,
            style: const TextStyle(color: QueueColors.muted, fontSize: 11)),
        const SizedBox(height: 9),
        OutlinedButton.icon(
            onPressed: onRetry,
            icon: const Icon(Icons.refresh_rounded, size: 15),
            label: const Text('Tentar novamente'))
      ]));
}

String _initials(String value) {
  final clean = value.trim();
  return clean.length <= 2
      ? clean.toUpperCase()
      : clean.substring(0, 2).toUpperCase();
}

String _number(int value) => value
    .toString()
    .replaceAllMapped(RegExp(r'\B(?=(\d{3})+(?!\d))'), (_) => '.');

String _formattedDate(DateTime date) {
  const months = [
    'janeiro',
    'fevereiro',
    'março',
    'abril',
    'maio',
    'junho',
    'julho',
    'agosto',
    'setembro',
    'outubro',
    'novembro',
    'dezembro'
  ];
  return '${date.day} de ${months[date.month - 1]} de ${date.year}';
}
