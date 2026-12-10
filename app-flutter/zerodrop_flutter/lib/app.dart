import 'package:flutter/material.dart';

import 'core/api_client.dart';
import 'core/app_theme.dart';
import 'features/queue/data/queue_repository.dart';
import 'features/queue/presentation/queue_screen.dart';

class ZeroDropApp extends StatelessWidget {
  const ZeroDropApp({super.key});

  @override
  Widget build(BuildContext context) {
    final repository = QueueRepository(ApiClient());
    return MaterialApp(
      title: 'ZeroDrop | Retenção',
      debugShowCheckedModeBanner: false,
      theme: AppTheme.light,
      home: QueueScreen(repository: repository),
    );
  }
}
