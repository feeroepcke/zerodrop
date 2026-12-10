# ZeroDrop Flutter

Tela Flutter componetizada da fila priorizada, integrada à API Spring Boot do repositório.

## Executar

Com Flutter instalado, gere os diretórios de plataforma uma vez e baixe as dependências:

```sh
flutter create . --project-name zerodrop_app --platforms android,web,windows
flutter pub get
flutter run --dart-define=API_BASE_URL=http://localhost:8080/api
```

No emulador Android, use `--dart-define=API_BASE_URL=http://10.0.2.2:8080/api`. Em um dispositivo físico, use o endereço de rede do computador que executa a API.

## Integração

- `GET /queue` com busca, fila, status e paginação.
- `GET /queue/summary` para os indicadores.
- `GET /queue/{customerId}` para a ficha, score, fatores e histórico.
- `GET /catalog` e `POST /actions` para registrar uma abordagem.

O endereço pode ser configurado em tempo de execução por `API_BASE_URL`; o padrão local é `http://localhost:8080/api`.
