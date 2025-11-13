FROM python:3.8-slim
ARG HTTP_PROXY
ARG HTTPS_PROXY
RUN pip install paho-mqtt
RUN pip install pytz

COPY activepart.py /activepart.py

CMD ["python", "/activepart.py"]