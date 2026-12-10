import 'dart:async';
import 'package:flutter/material.dart';
import '../data/queue_repository.dart';
import '../domain/queue_models.dart';
import 'widgets/client_detail_sheet.dart';
import 'widgets/queue_widgets.dart';

class QueueScreen extends StatefulWidget {
  const QueueScreen({super.key, required this.repository});
  final QueueRepository repository;

  @override
  State<QueueScreen> createState() => _QueueScreenState();
}

class _QueueScreenState extends State<QueueScreen> {
  final _queueSectionKey = GlobalKey();
  QueuePage? _page;
  QueueSummary? _summary;
  String _queue = '';
  String _contract = '';
  String _internetService = '';
  String _status = '';
  String _search = '';
  int _pageIndex = 0;
  int _pageSize = 6;
  bool _loading = true;
  String? _error;
  Timer? _debounce;

  @override
  void initState() {
    super.initState();
    _load();
  }

  @override
  void dispose() {
    _debounce?.cancel();
    super.dispose();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final results = await Future.wait([
        widget.repository.fetchQueue(
          queue: _queue,
          contract: _contract,
          internetService: _internetService,
          search: _search,
          status: _status,
          page: _pageIndex,
          size: _pageSize,
        ),
        widget.repository.fetchSummary(),
      ]);
      if (!mounted) return;
      setState(() {
        _page = results[0] as QueuePage;
        _summary = results[1] as QueueSummary;
        _loading = false;
      });
    } catch (error) {
      if (!mounted) return;
      setState(() {
        _error = error.toString();
        _loading = false;
      });
    }
  }

  void _searchChanged(String value) {
    _search = value;
    _debounce?.cancel();
    _debounce = Timer(const Duration(milliseconds: 350), () {
      _pageIndex = 0;
      _load();
    });
  }

  void _openClient(QueueItem item) {
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      useSafeArea: true,
      backgroundColor: Colors.transparent,
      builder: (_) => ClientDetailSheet(
        customerId: item.customerId,
        repository: widget.repository,
        onActionSaved: _load,
      ),
    );
  }

  void _startQueue() {
    final target = _queueSectionKey.currentContext;
    if (target != null) {
      Scrollable.ensureVisible(
        target,
        duration: const Duration(milliseconds: 450),
        curve: Curves.easeOutCubic,
      );
    }
  }

  void _updateFilter(VoidCallback update) {
    setState(() {
      update();
      _pageIndex = 0;
    });
    _load();
  }

  @override
  Widget build(BuildContext context) {
    final wide = MediaQuery.sizeOf(context).width >= 980;
    return Scaffold(
      backgroundColor: QueueColors.canvas,
      body: Row(
        children: [
          if (wide) const QueueSidebar(),
          Expanded(
            child: SafeArea(
              child: Column(
                children: [
                  QueueTopBar(
                    wide: wide,
                    connected: _error == null && !_loading,
                  ),
                  Expanded(
                    child: RefreshIndicator(
                      onRefresh: _load,
                      color: QueueColors.blue,
                      child: ListView(
                        padding: EdgeInsets.fromLTRB(
                          wide ? 32 : 16,
                          24,
                          wide ? 32 : 16,
                          36,
                        ),
                        children: [
                          QueueHero(onStart: _startQueue),
                          const SizedBox(height: 16),
                          if (_summary != null)
                            QueueSummaryCards(
                              summary: _summary!,
                              totalInQueue: _page?.totalElements,
                            ),
                          const SizedBox(height: 22),
                          Container(
                            key: _queueSectionKey,
                            child: QueuePanel(
                              page: _page,
                              loading: _loading,
                              error: _error,
                              pageIndex: _pageIndex,
                              pageSize: _pageSize,
                              queue: _queue,
                              contract: _contract,
                              internetService: _internetService,
                              status: _status,
                              onSearch: _searchChanged,
                              onQueue: (value) =>
                                  _updateFilter(() => _queue = value),
                              onContract: (value) =>
                                  _updateFilter(() => _contract = value),
                              onInternetService: (value) =>
                                  _updateFilter(() => _internetService = value),
                              onStatus: (value) =>
                                  _updateFilter(() => _status = value),
                              onRetry: _load,
                              onOpenClient: _openClient,
                              onPage: (value) =>
                                  _updateFilter(() => _pageIndex = value),
                              onPageSize: (value) => _updateFilter(() {
                                _pageSize = value;
                                _pageIndex = 0;
                              }),
                            ),
                          ),
                          const SizedBox(height: 18),
                          const Center(
                            child: Text(
                              'ZeroDrop · Fila priorizada',
                              style: TextStyle(
                                color: QueueColors.muted,
                                fontSize: 11,
                              ),
                            ),
                          ),
                        ],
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
}
