package com.prismaconsulting.testing_process;

import io.camunda.client.CamundaClient;
import io.camunda.client.api.response.ProcessInstanceEvent;
import io.camunda.process.test.api.CamundaProcessTest;
import io.camunda.process.test.api.CamundaProcessTestContext;

import java.util.Map;

@CamundaProcessTest
public abstract class BaseProcessTests {

    protected CamundaClient camundaClient;
    protected CamundaProcessTestContext processTestContext;

    // Metodo para iniciar desde el principio (Happy Path)
    protected ProcessInstanceEvent startInstance(String bpmnProcessId, Map<String, Object> variables){
        return camundaClient.newCreateInstanceCommand()
                .bpmnProcessId(bpmnProcessId)
                .latestVersion()
                .variables(variables)
                .send()
                .join();
    }

    // Metodo para iniciar desde un punto especifico
    protected ProcessInstanceEvent startInstanceBefore (String bpmnProcessId, String elementId, Map<String, Object> variables){
        return camundaClient.newCreateInstanceCommand()
                .bpmnProcessId(bpmnProcessId)
                .latestVersion()
                .startBeforeElement(elementId)
                .variables(variables)
                .send()
                .join();
    }


    protected void registerWorker(String jobType){
        camundaClient.newWorker()
                .jobType(jobType)
                .handler( (client, job) -> client.newCompleteCommand(job).send().join())
                        .open();
    }
}