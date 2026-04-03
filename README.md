# Тестовое задание для стажировки в ВК
Это GRPC-сервис, реализующий необходимое API:
- Put(key, value)
- Get(key)
- Delete(key)
- Range(key_since, key_to)
- Count()

Используемые библиотеки:
- Spring Boot Starter
- GRPC Server Spring Boot Starter
- Tarantool Java SDK
- Lombok

---
## Запуск проекта с помощью Docker Compose:
- Склонируйте репозиторий и перейдите в него
- Запустите контейнеры командой `docker compose up -d`

После запуска контейнеров, GRPC сервис будет доступен на хосте localhost с портом 6565. Проверить работоспособность сервиса можно утилитой `grpcurl`. Примеры запросов:
- `grpcurl -plaintext -d '{"key":"hello","value":"d29ybGQ="}' localhost:6565 kvstore:KvStore/Put`
- `grpcurl -plaintext -d '{"key":"hello"}' localhost:6565 kvstore.KvStore/Get`
- `grpcurl -plaintext -d '{"key":"hello"}' localhost:6565 kvstore.KvStore/Delete`
- `grpcurl -plaintext -d '{"key_since":"hello","key_to":"hellow"}' localhost:6565 kvstore.KvStore/Range`
- `grpcurl -plaintext -d '{}' localhost:6565 kvstore.KvStore/Count`
