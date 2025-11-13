
from datetime import datetime
import pytz
import time
import json
import paho.mqtt.client as mqtt

broker_address = "mosquitto"
port = 1883
base_topic = "EnvironmentalSensor/"
property_to_monitor = "AverageCqiDL"  
threshold = 25  
action_topic = "EnvironmentalSensor/Action" 

def on_message(client, userdata, message):
    try:
        payload = message.payload.decode("utf-8")
        print(f"Ricevuto: {message.topic} -> {payload}")

        if message.topic.endswith("CombinedData"):
            data = json.loads(payload)
            monitored_value = float(data.get(property_to_monitor, 0))
        else:
            monitored_value = float(payload)
        if monitored_value > threshold:
            print(f"ATTENZIONE: {property_to_monitor} = {monitored_value} (soglia superata)")
            action_data = {"message": "Azione avviata il "+str(datetime.now(pytz.timezone("Europe/Rome")).strftime("%d-%m-%Y %H:%M:%S"))+"!", "Valore critico ricevuto": monitored_value}
            client.publish(action_topic, json.dumps(action_data))
            print("Azione inviata su MQTT!")

    except Exception as e:
        print(f"Errore nel parsing del messaggio: {e}")

client = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2, "ClientListener")
client.connect(broker_address, port)

client.on_message = on_message

client.subscribe(base_topic + property_to_monitor)  
client.subscribe(base_topic + "CombinedData") 

print(f"In ascolto su {base_topic}{property_to_monitor}...")
client.loop_forever()





