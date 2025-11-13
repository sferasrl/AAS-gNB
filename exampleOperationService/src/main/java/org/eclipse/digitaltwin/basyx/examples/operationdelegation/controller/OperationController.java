/*******************************************************************************
 * Copyright (C) 2024 the Eclipse BaSyx Authors
 *
 * Permission is hereby granted, free of charge, to any person obtaining
 * a copy of this software and associated documentation files (the
 * "Software"), to deal in the Software without restriction, including
 * without limitation the rights to use, copy, modify, merge, publish,
 * distribute, sublicense, and/or sell copies of the Software, and to
 * permit persons to whom the Software is furnished to do so, subject to
 * the following conditions:
 *
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
 * MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 *
 * SPDX-License-Identifier: MIT
 ******************************************************************************/

package org.eclipse.digitaltwin.basyx.examples.operationdelegation.controller;

import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.Property;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultOperationVariable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController; 
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;
import org.eclipse.milo.opcua.stack.core.types.builtin.DataValue;
import org.eclipse.milo.opcua.stack.core.types.builtin.Variant;
import org.eclipse.milo.opcua.stack.core.types.structured.EndpointDescription;
import org.eclipse.milo.opcua.stack.core.security.SecurityPolicy;
import org.eclipse.milo.opcua.sdk.client.api.config.OpcUaClientConfig;
import org.eclipse.milo.opcua.stack.core.UaException;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;
import org.eclipse.milo.opcua.stack.core.types.builtin.ByteString;
import org.eclipse.milo.opcua.stack.core.types.builtin.DataValue;
import org.eclipse.milo.opcua.stack.core.types.builtin.Variant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;




@RestController
public class OperationController {
	int mediaT=0;
	int i=0;
	private static final String BROKER_URL = "tcp://mosquitto:1883"; 
	private static final String CLIENT_ID = "OperationControllerClient";
	private static final String TOPIC = "operation/results";
	private static final String OPC_UA_SERVER_URL = "opc.tcp://opcua-server:4334/UA/MyLittleServer";
	private static final String NODE_ID = "ns=1;s=free_memory2";

	@PostMapping("/new-operation")
	public ResponseEntity<OperationVariable[]> newOperation(@RequestBody OperationVariable[] requestData) {
	    sendMqttMessage("Accendi PLC");
	    //updateOpcUaNode("Accendi PLC");
	    return new ResponseEntity<>(media(requestData), HttpStatus.OK);
	}
	
	@PostMapping("/operation-invocation")
    public ResponseEntity<OperationVariable[]> invokeOperation(@RequestBody OperationVariable[] requestData) {
        
		return new ResponseEntity<OperationVariable[]>(square(requestData), HttpStatus.OK);
    }
    
   
    private OperationVariable[] square(OperationVariable[] input) {
        if (input == null || input.length < 2) {
            throw new IllegalArgumentException("Input must contain at least two elements");
        }

        // Estrarre e validare i valori
        Property property1 = (Property) input[0].getValue();
        Property property2 = (Property) input[1].getValue();
        
        Integer val1 = Integer.valueOf(property1.getValue());
        Integer val2 = Integer.valueOf(property2.getValue());
        
        // Calcolare il risultato
        int squared = val1 * val2;
        
        // Aggiornare la proprietà con il risultato
        property1.setValue(Integer.toString(squared));
        property1.setIdShort("result");

        // Creare l'output
        OperationVariable[] output = new OperationVariable[1];
        output[0] = new DefaultOperationVariable.Builder().value(property1).build();
        
        return output;
	
}
    private OperationVariable[] media(OperationVariable[] input) {
        if (input == null || input.length < 2) {
            throw new IllegalArgumentException("Input must contain at least two elements");
        }

        // Estrarre e validare i valori
        Property property1 = (Property) input[0].getValue();
        Property property2 = (Property) input[1].getValue();
        
        Integer val1 = Integer.valueOf(property1.getValue());
        Integer val2 = Integer.valueOf(property2.getValue());
        i++;
        mediaT=(mediaT+val1)/i;
        
        // Calcolare il risultato
        int squared = val1 * val2;
        
        // Aggiornare la proprietà con il risultato
        property1.setValue(Integer.toString(mediaT));
        property1.setIdShort("result");

        // Creare l'output
        OperationVariable[] output = new OperationVariable[1];
        output[0] = new DefaultOperationVariable.Builder().value(property1).build();
        
        return output;
	
}
    
    private void sendMqttMessage(String message) {
        try {
            MqttClient client = new MqttClient(BROKER_URL, CLIENT_ID, new MemoryPersistence());
            client.connect();
            MqttMessage mqttMessage = new MqttMessage(message.getBytes());
            mqttMessage.setQos(2);
            client.publish(TOPIC, mqttMessage);
            client.disconnect();
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }
    
    private void updateOpcUaNode(String value) {
        try {
            OpcUaClient client = OpcUaClient.create(OPC_UA_SERVER_URL);
            client.connect().get();
            NodeId nodeId = new NodeId(1, "free_memory2");
            client.writeValue(nodeId, new DataValue(new org.eclipse.milo.opcua.stack.core.types.builtin.Variant(value))).get();
            client.disconnect().get();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}