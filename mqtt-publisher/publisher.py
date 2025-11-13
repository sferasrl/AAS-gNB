import time
import random
import json
import paho.mqtt.client as mqtt

broker_address = "192.168.178.46"
port = 1883
base_topic = "SDNOnos/"

client = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2, "Client")
client.connect(broker_address, port)

client.loop_start()

try:
    while True:
        complete_device = random.uniform(0, 30)
        hosts = random.uniform(0, 30)
        links = random.uniform(0, 30)
        

        data = {
            "complete_device": complete_device,
            "hosts": hosts,
            "links": links,
            
        }

        json_data = json.dumps(data)

        client.publish(base_topic + "complete_device", complete_device)
        client.publish(base_topic + "hosts", hosts)
        client.publish(base_topic + "links", links)
        
        client.publish(base_topic + "CombinedData", json_data)

        time.sleep(1)
except KeyboardInterrupt:
    client.loop_stop()
    client.disconnect()
