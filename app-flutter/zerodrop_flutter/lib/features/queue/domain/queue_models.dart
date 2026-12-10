class QueueItem {
  const QueueItem({
    required this.customerId,
    required this.score,
    required this.position,
    required this.queue,
    required this.dominantFactor,
    required this.suggestedAction,
    required this.contract,
    required this.internetService,
    required this.tenure,
    required this.monthlyCharges,
    this.latestActionOutcome,
  });

  final String customerId,
      queue,
      dominantFactor,
      suggestedAction,
      contract,
      internetService;
  final double score, monthlyCharges;
  final int position, tenure;
  final String? latestActionOutcome;

  factory QueueItem.fromJson(Map<String, dynamic> json) => QueueItem(
    customerId: json['customerId']?.toString() ?? '',
    score: _double(json['score']),
    position: _int(json['position']),
    queue: json['queue']?.toString() ?? '',
    dominantFactor: json['dominantFactor']?.toString() ?? '',
    suggestedAction: json['suggestedAction']?.toString() ?? '',
    contract: json['contract']?.toString() ?? '',
    internetService: json['internetService']?.toString() ?? '',
    tenure: _int(json['tenure']),
    monthlyCharges: _double(json['monthlyCharges']),
    latestActionOutcome: json['latestActionOutcome']?.toString(),
  );
}

class QueuePage {
  const QueuePage({
    required this.items,
    required this.totalElements,
    required this.totalPages,
    required this.page,
  });
  final List<QueueItem> items;
  final int totalElements, totalPages, page;
  factory QueuePage.fromJson(Map<String, dynamic> json) => QueuePage(
    items: (json['content'] as List? ?? [])
        .whereType<Map<String, dynamic>>()
        .map(QueueItem.fromJson)
        .toList(),
    totalElements: _int(json['totalElements']),
    totalPages: _int(json['totalPages']),
    page: _int(json['number']),
  );
}

class QueueSummary {
  const QueueSummary({
    required this.totalClients,
    required this.actNow,
    required this.lowCostAction,
    required this.leaveAlone,
    required this.highRiskNotApproached,
    required this.pendingApproaches,
    required this.concludedApproaches,
    required this.actionsLoggedToday,
  });
  final int totalClients,
      actNow,
      lowCostAction,
      leaveAlone,
      highRiskNotApproached,
      pendingApproaches,
      concludedApproaches,
      actionsLoggedToday;
  factory QueueSummary.fromJson(Map<String, dynamic> j) => QueueSummary(
    totalClients: _int(j['totalClients']),
    actNow: _int(j['actNow']),
    lowCostAction: _int(j['lowCostAction']),
    leaveAlone: _int(j['leaveAlone']),
    highRiskNotApproached: _int(j['highRiskNotApproached']),
    pendingApproaches: _int(j['pendingApproaches']),
    concludedApproaches: _int(j['concludedApproaches']),
    actionsLoggedToday: _int(j['actionsLoggedToday']),
  );
}

class ClientSheet {
  const ClientSheet({
    required this.client,
    required this.score,
    required this.actionHistory,
    required this.suggestedActionDetails,
  });
  final Map<String, dynamic> client, score, suggestedActionDetails;
  final List<Map<String, dynamic>> actionHistory;
  factory ClientSheet.fromJson(Map<String, dynamic> j) => ClientSheet(
    client: Map<String, dynamic>.from(j['client'] as Map? ?? {}),
    score: Map<String, dynamic>.from(j['score'] as Map? ?? {}),
    suggestedActionDetails: Map<String, dynamic>.from(
      j['suggestedActionDetails'] as Map? ?? {},
    ),
    actionHistory: (j['actionHistory'] as List? ?? [])
        .whereType<Map>()
        .map((e) => Map<String, dynamic>.from(e))
        .toList(),
  );
}

class ActionOption {
  const ActionOption({
    required this.action,
    required this.contactCost,
    required this.offerCost,
    required this.totalCost,
    required this.saveRate,
  });
  final String action;
  final double contactCost, offerCost, totalCost, saveRate;
  factory ActionOption.fromJson(Map<String, dynamic> j) => ActionOption(
    action: j['action']?.toString() ?? '',
    contactCost: _double(j['contactCost']),
    offerCost: _double(j['offerCost']),
    totalCost: _double(j['totalCost']),
    saveRate: _double(j['saveRate']),
  );
}

double _double(dynamic value) =>
    value is num ? value.toDouble() : double.tryParse('$value') ?? 0;
int _int(dynamic value) =>
    value is num ? value.toInt() : int.tryParse('$value') ?? 0;
