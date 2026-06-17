# Camunda 8 Testing Blueprint

Arquitectura base para el testing automatizado de procesos en **Camunda 8.9**, diseñada para garantizar una cobertura del 100% mediante el uso de `camunda-process-test-java`.

## 🎯 Objetivo
Este repositorio demuestra cómo implementar una estructura de tests mantenible, separando la lógica de infraestructura de la lógica de negocio mediante el uso de clases abstractas y métodos helper, facilitando la validación de caminos críticos en flujos BPMN.

## 🚀 Características
* **Arquitectura Pro-Code:** Uso de `BaseProcessTests` para encapsular la configuración técnica y la gestión de workers, manteniendo los tests de negocio limpios.
* **Cobertura total:** Implementación de pruebas que aseguran la ejecución de cada rama de decisión (Gateway) del proceso.
* **Stack Tecnológico:**
    * **Java:** 25
    * **Spring Boot:** 4.1.0
    * **Camunda:** 8.9.1
    * **Testing:** JUnit 5, Mockito

## 🛠 Cómo ejecutar las pruebas
1. Asegúrate de tener instalado Java 25.
2. Clona el repositorio y navega a la carpeta raíz.
3. Ejecuta el siguiente comando en tu terminal:
```bash
mvn clean test
```
5. Al finalizar, el reporte consolidado de cobertura estará disponible en:
   target/coverage-report/report.html


