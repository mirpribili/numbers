# grpc-numbers

## 0. короткая карта

Это gRPC-задача, и основной контракт между клиентом и сервером живёт в `numbers.proto`.

Проект сделан как один Gradle-модуль с двумя main-классами:

- `numbers.server.NumbersServerApp`
- `numbers.client.NumbersClientApp`

## 1. как запустить
Сначала сервер:
```bash
./gradlew runServer
```

Потом клиент в другом терминале:
```bash
./gradlew runClient
```

## 2. как прогнать тесты
```bash
./gradlew clean test
```

## 3. что проверяется тестами
Самая большая проблема
в том, что клиент должен корректно обработать последнее значение от сервера.

Поэтому тесты разделены так:

1. `GenerateNumbersServiceTest` проверяет генерацию `firstValue + 1 ... lastValue`.
2. `CurrentValueServiceTest` проверяет формулу `currentValue = currentValue + latestServerValue + 1`.
3. `AtomicLatestServerValueStorageTest` проверяет, что значение сервера используется только один раз, и если пришло несколько значений, остаётся только последнее.
4. `GrpcNumbersIntegrationTest` поднимает настоящий gRPC server на случайном порту и проверяет server-streaming.

## 4. контракт gRPC

`numbers.proto` — это контракт gRPC.
Это файл, из которого Gradle генерирует Java-классы для клиента и сервера:
- `NumbersRequest`
- `NumbersResponse`
- `NumbersServiceGrpc`

## 5. важная деталь клиента
Клиент хранит последнее число от сервера через `AtomicReference`.
```java
latestValue.getAndSet(null)
```
