import '../../../core/api_client.dart';
import '../domain/queue_models.dart';

class QueueRepository {
  QueueRepository(this._api);
  final ApiClient _api;

  Future<QueuePage> fetchQueue({
    String? queue,
    String? contract,
    String? internetService,
    String? search,
    String? status,
    int page = 0,
    int size = 6,
  }) async {
    final params = <String, String>{'page': '$page', 'size': '$size'};
    if (queue != null && queue.isNotEmpty) params['queue'] = queue;
    if (contract != null && contract.isNotEmpty) params['contract'] = contract;
    if (internetService != null && internetService.isNotEmpty) {
      params['internetService'] = internetService;
    }
    if (search != null && search.isNotEmpty) params['search'] = search;
    if (status != null && status.isNotEmpty) params['approachStatus'] = status;
    return QueuePage.fromJson(
      await _api.get('/queue', params) as Map<String, dynamic>,
    );
  }

  Future<QueueSummary> fetchSummary() async => QueueSummary.fromJson(
        await _api.get('/queue/summary') as Map<String, dynamic>,
      );
  Future<ClientSheet> fetchClient(String customerId) async =>
      ClientSheet.fromJson(
        await _api.get('/queue/${Uri.encodeComponent(customerId)}')
            as Map<String, dynamic>,
      );
  Future<List<ActionOption>> fetchCatalog() async =>
      (await _api.get('/catalog') as List)
          .whereType<Map<String, dynamic>>()
          .map(ActionOption.fromJson)
          .toList();
  Future<void> createAction({
    required String customerId,
    required String type,
    required String owner,
    required String outcome,
    String? notes,
  }) async {
    await _api.post('/actions', {
      'customerId': customerId,
      'type': type,
      'owner': owner,
      'outcome': outcome,
      if (notes != null && notes.trim().isNotEmpty) 'notes': notes.trim(),
    });
  }
}
