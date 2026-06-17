package com.prismaconsulting.testing_process;

import io.camunda.client.api.response.ProcessInstanceEvent;
import io.camunda.process.test.api.CamundaProcessTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import java.util.Map;

import static io.camunda.process.test.api.CamundaAssert.*;

@CamundaProcessTest
public class PaymentProcessTests extends BaseProcessTests {

    @BeforeEach
    public void setup(){
        // --- ARRANGE ---
        // El despliegue es el setup necesario para todos los tests de esta clase
        camundaClient.newDeployResourceCommand()
                .addResourceFromClasspath("payment.bpmn")
                .send()
                .join();

    }

    @DisplayName("Test de despliegue e instanciación de procesos")
    @Test
    public void testDeployment(){
        // -- ACT ----
        // Iniciar el proceso
        final ProcessInstanceEvent processInstance = camundaClient
                        .newCreateInstanceCommand()
                        .bpmnProcessId("PaymentProcess")
                        .latestVersion()
                        .send()
                        .join();

        // --- ASSERT ---
        // Verificar resultados
        assertThat(processInstance).isActive();
    }

    @DisplayName("Test de enrutamiento cuando el Cliente tiene crédito suficiente")
    @Test
    public void testHappyPath(){
        // --- ARRANGE ----
        // Utilizando el Helper
        registerWorker("credit-deduction");

        // Preparar los datos de entrada y el estado inicial
        Map<String, Object> startVars = Map.of( "openAmount", 0.0 );

        // -- ACT ---
        // Iniciar la instancia del proceso
        ProcessInstanceEvent processInstance = startInstance("PaymentProcess", startVars);

        // -- ASSERT ----
        // Verificar que el estado resultante sea el esperado
        assertThat(processInstance)
                .hasVariable("openAmount", 0.0)
                .hasCompletedElements("Task_DeductCredit", "EndEvent_PaymentCompleted")
                .isCompleted();
    }

    @DisplayName("Test de enrutamiento cuando se requiere cobro en la tarjeta de crédito")
    @Test
    public void testCreditCardPath(){

        // --- ARRANGE ---

        // 1. Usamos el Helper
        registerWorker("credit-card-charging");

        // 2. Datos necesarios para el proceso
        Map<String, Object> startVars = Map.of(
                "openAmount", 50.0,
                "cardNumber", "1234-5678",
                "cvc", "123",
                "expiryDate", "12/18"
        );


        // --- ACT ---
        // 1. Iniciamos la instancia justo antes del Gateway para forzar el flujo de secuencia del "no"
        ProcessInstanceEvent processInstance = startInstanceBefore(
                "PaymentProcess",
                "Gateway_CreditSufficient",
                startVars);

        // Completamos la tarea humana que está justo después del Gateway
        processTestContext.completeUserTask("Task_VerifyCreditCardData");


        // -- ASSERT ---
        // Verificamos el estado final del proceso
        assertThat(processInstance)
                .hasCompletedElements("Task_VerifyCreditCardData", "Task_ChargeCreditCard")
                .hasCompletedElements("EndEvent_PaymentCompleted")
                .isCompleted();

    }
}