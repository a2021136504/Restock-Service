# OMS Bruno collection

Open this folder as a collection in Bruno and select the `local` environment.

## Environment variables
- `gatewayUrl`: http://localhost:8080 (gateway started with `--oms.security.enabled=false`)
- `restockUrl`: port of restock-service (random; see `Tomcat started on port` in its log). Actuator is not behind the gateway.
- `inventoryUrl`: port of inventory-service (random; changes on every restart)

## Run order (use Run on each folder)
1. `restock-service/01-normal`
2. `restock-service/02-business-error`
3. `restock-service/03-inventory-down`: STOP inventory-service first
4. `restock-service/04-recovery`: start inventory (normal), wait ~60 s
5. `restock-service/05-inventory-slow`: start inventory with `--inventory.restock.delay-ms=3000`, wait ~60 s
6. Restart inventory normally, update `inventoryUrl`, then run `inventory`, `products`, `orders`, `customers`

Do not restart restock-service between folders: its port changes and the breaker state is reset.