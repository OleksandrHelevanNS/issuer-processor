# Issuer Processing

Імітація процесингу банку-емітента Visa. Головне — авторизація картки: термінал або еквайр надсилає запит,
емітент вирішує «так/ні» і переводить гроші в холд.

Справжня логіка лише у двох сервісах: **authorization-service** і **ledger-service** (обидва на PostgreSQL).
Решта сервісів — імітації на сід-даних з `application.yaml`, щоб ланцюжок виглядав як у реальному процесингу.

## Сервіси

| Сервіс | Порт | Що робить | Справжній? |
|---|---|---|---|
| `visa-gateway-service` | 8087, ISO 8000 | Приймає ISO 8583 (0100/0400) і REST, ходить у vault → HSM → authorization | вхідна точка |
| `authorization-service` | 8081 | Рішення по авторизації, зберігає кожну в `auth.card_authorization` | **так** |
| `ledger-service` | 8083 | Рахунки, холди, вивільнення й закінчення холдів, схема `ledger` | **так** |
| `card-service` | 8082 | Статус картки, строк дії, ліміт на операцію | мок |
| `fincrime-service` | 8084 | Прості правила: сума, заборонений MCC, країна | мок |
| `token-vault-service` | 8086 | PAN → токен і маскований PAN | мок |
| `hsm-simulator` | 8088 | Перевірка CVV2 | мок |

## Як іде авторизація

```
термінал ── ISO 0100 / REST ──▶ gateway
                                 ├─ token-vault: PAN → panToken      (невідома картка → 14)
                                 ├─ hsm: CVV2 PASS/FAIL
                                 └─ authorization-service
                                      ├─ дубль (acquirerId + STAN + час)? → та сама відповідь із бази
                                      ├─ запис PENDING
                                      ├─ CVV2 FAIL → 82
                                      ├─ card-service: картка, строк, ліміт → 14 / 62 / 54 / 61
                                      ├─ fincrime-service: BLOCK → 59
                                      ├─ ledger-service: холд → 51 / 62 / 00 + approval code
                                      └─ запис APPROVED / DECLINED
```

- Повний PAN бачать лише gateway, vault і HSM. Authorization і ledger знають картку тільки за `panToken`
  і маскованим PAN.
- **Холд у ledger** резервує суму в рахунку (`reserved`), а доступний залишок = `balance - reserved`.
  Холд ідемпотентний за `authorizationId`. Рядок рахунку блокується (`FOR UPDATE`), тож паралельні холди
  не дадуть овердрафт. Холд закінчується через 7 днів (`issuer.holds.ttl`), планувальник його вивільняє.
- **Реверсал (0400)** вивільняє холд і переводить авторизацію в `REVERSED`. Повторний реверсал повертає `00`.
- **Таймаути.** Якщо ledger не відповів, authorization відхиляє з `91` і одразу просить ledger вивільнити холд.
  Якщо вивільнення прийшло раніше за сам холд, ledger запам'ятовує це, і пізній холд уже не створиться.
  Якщо authorization не відповів gateway, gateway відповідає `91` і сам надсилає реверсал.

## Сід-дані

| PAN | Строк | CVV2 | Що буде |
|---|---|---|---|
| 4111111111111111 | 2812 | 123 | рахунок 10 000.00 UAH, ліміт 20 000.00 → `00` |
| 4242424242424242 | 2709 | 456 | рахунок 50.00 UAH → `51` на суму понад 50.00 |
| 4000056655665556 | 2811 | 789 | картка заблокована → `62` |
| 4012888888881881 | 2412 | 321 | картка прострочена → `54` |
| 4000000000000002 | 2905 | 555 | рахунок заблокований → `62` |

Fincrime блокує (`59`) суми понад 5 000.00, MCC 7995 (казино) і країну 408.
Будь-який інший PAN → `14`. Неправильний CVV2 → `82`.

## Запуск

```bash
cp .env.example .env
docker compose up -d postgres
./mvnw verify
docker compose --profile app up --build
```

Без Docker для сервісів: `./mvnw package -DskipTests`, а потім `java -jar <module>/target/<module>-0.0.1-SNAPSHOT.jar`
для кожного модуля (потрібні `DB_PASSWORD` для authorization і ledger).

## Спробувати

```bash
curl -s -X POST localhost:8087/api/v1/authorizations -H 'Content-Type: application/json' \
  -d '{"pan":"4111111111111111","expiry":"2812","cvv2":"123","amount":15000,"currency":"980","merchantName":"Silpo Kyiv"}'

curl -s localhost:8083/internal/v1/accounts/a0000000-0000-4000-8000-000000000001
curl -s localhost:8083/internal/v1/accounts/a0000000-0000-4000-8000-000000000001/holds

curl -s -X POST localhost:8087/api/v1/reversals -H 'Content-Type: application/json' \
  -d '{"acquirerId":"400001","stan":"<stan з відповіді>","transmittedAt":"<transmittedAt з відповіді>"}'
```

ISO 8583: NAC-канал (2 байти довжини) + `ISO87BPackager` на порту 8000. Поля запиту 0100:
2, 3, 4, 7, 11, 14, 18, 19 (країна), 22, 32, 37, 41, 42, 43, 48 (CVV2), 49.
Для 0400 оригінал задає поле 90. Відповідь — 0110/0410 з полями 39 і 38.

## Коди відповіді

`00` схвалено · `05` не обслуговувати · `12` недійсна операція · `14` невідома картка · `25` оригіналу немає ·
`30` помилка формату · `51` недостатньо коштів · `54` строк дії · `55` PIN · `59` підозра на шахрайство ·
`61` ліміт · `62` картка або рахунок заблоковані · `82` CVV2 · `91` емітент недоступний · `96` системна помилка

## Код

- Шари: `controller` → `service` / `service.impl` → `repository`; `dto`, `model`, `mapper`, `client`, `config`,
  `exception`. Моки тонші: контролер, сервіс і сід-дані.
- Lombok і біни: `@RequiredArgsConstructor`, `@Slf4j`, `@Getter`, без `lombok.config`.
  Налаштування — record з `@ConfigurationProperties`. HTTP-клієнти створюються як `@Bean` у `config`.
- Міграції Liquibase (YAML). Застосовані міграції не редагуються: кожна зміна — новий файл.
- Коментарів і `package-info.java` у коді немає.
- Clearing, застосунок клієнта і Kafka — наступні ітерації.
