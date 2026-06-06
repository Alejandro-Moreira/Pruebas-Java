# Prueba Java - Ejercicios A, B y C

Este proyecto contiene los tres ejercicios solicitados en el laboratorio de pruebas:

- **Ejercicio A:** lógica de negocio aislada con pruebas unitarias + Mockito y enfoque de Mutation Testing con PIT.
- **Ejercicio B:** prueba de persistencia contra base de datos real usando Testcontainers y PostgreSQL.
- **Ejercicio C:** prueba de contrato consumidor con Pact para asegurar la integración con un servicio de pagos externo.

---

## Ejercicio A: Unit + Mockito y Mutation Testing con PIT

### Qué cubre
- `CommissionService` implementa la lógica de negocio pura.
- Comisiones:
  - hasta `1000.00` -> `5%`
  - sobre el excedente -> `10%`
- Redondeo financiero con `RoundingMode.HALF_UP` a 2 decimales.

### Por qué es importante
Este es el nivel más bajo de la pirámide de pruebas: la lógica aislada.
Se prueba exactamente el cálculo de comisiones en los puntos de corte, donde ocurren los errores financieros:
- `1000.00` exactos
- redondeos como `10.555`

### Qué se probó
- límite inferior de Tier 1 (`500.00`)
- límite exacto (`1000.00`)
- transición a Tier 2 (`1500.00`)
- redondeo con `HALF_UP`
- manejo de inputs inválidos (monto negativo)

### Sobre Mockito
Aunque `CommissionService` no necesita dependencias externas, el test está diseñado con JUnit 5 y Mockito para reforzar el patrón de unidad.
Esto deja claro que la prueba no depende de infraestructura ni contexto extra.

### Sobre PIT
La cobertura tradicional te dice qué líneas se ejecutaron, pero no si las aserciones son buenas.
PIT introduce mutantes en el código y confirma si las pruebas detectan esos cambios incorrectos.
Eso es crítico en cálculos financieros, porque un método puede ejecutar líneas pero aún así aceptar resultados erróneos.

---

## Ejercicio B: Integración + DB (Testcontainers)

### Qué cubre
- `TransactionRepository` es la pieza que habla con la base de datos.
- Se prueba la consulta `findByTransactionDateBetween(start, end)`.

### Por qué usar Testcontainers
Probar una consulta SQL contra H2 es peligroso cuando la producción usa PostgreSQL.
H2 puede comportarse distinto en tipos, funciones, comparación de fechas y SQL dialect.

### Qué hace la prueba
- levanta un contenedor PostgreSQL real con Testcontainers
- borra y crea datos de prueba en un entorno aislado
- ejecuta la consulta por rango de fechas
- valida que solo se recuperen las transacciones del rango esperado

### Beneficio real
La prueba es reproductible y no depende de que un desarrollador tenga una base de datos local ya levantada.
El contenedor se crea y destruye automáticamente en cada ejecución, garantizando un entorno limpio.

---

## Ejercicio C: Contratos + Pact

### Qué cubre
- `PaymentClient` consume un endpoint externo `/payments/authorize`.
- Se define un contrato estricto sobre el JSON enviado y el JSON esperado.

### Por qué es necesario
En arquitecturas distribuidas, los equipos que mantienen el servicio de pagos pueden cambiar campos como `amount` a `totalAmount`.
Una prueba unitaria no detecta eso porque no valida el contrato real entre servicios.

### Qué hace Pact
- crea un servidor mock que simula al proveedor de pagos
- verifica que el consumidor envía la request esperada
- valida que el consumidor interpreta correctamente la respuesta
- genera un contrato físico en JSON que puede ser compartido con el equipo proveedor

### Valor del contrato
Si el equipo de pagos modifica su API y no cumple el contrato, ese cambio puede fallar en el pipeline antes de llegar a producción.
Así se evita que un cambio de nombre de campo rompa el servicio en vivo.

---

## Cómo ejecutar

### Ejecutar todo el suite de pruebas
```bash
./mvnw test
```

### Ejecutar solo el Ejercicio A (unidad + Mockito)
```bash
./mvnw -Dtest=CommissionServiceTest test
```

### Ejecutar solo el Ejercicio B (integración DB)
```bash
./mvnw -Dtest=TransactionRepositoryTest test
```

> Nota: si Docker no está disponible localmente, la prueba de Ejercicio B usa H2 en memoria como fallback.

### Ejecutar solo el Ejercicio C (contrato Pact)
```bash
./mvnw -Dtest=PaymentClientContractTest test
```

### Mutation testing con PIT
```bash
./mvnw org.pitest:pitest-maven:mutationCoverage
```

---

## Notas adicionales
- El código de producción está en `src/main/java`
- Los tests están en `src/test/java`
- La prueba de contrato usa Pact y genera un contrato que puede ser publicado en CI/CD
- La prueba de base de datos usa PostgreSQL real en Docker a través de Testcontainers
