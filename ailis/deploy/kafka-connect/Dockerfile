FROM quay.io/strimzi/kafka:0.50.1-kafka-4.0.0

USER root

RUN mkdir -p /opt/kafka/plugins/debezium-sqlserver

ADD https://repo1.maven.org/maven2/io/debezium/debezium-connector-sqlserver/2.7.4.Final/debezium-connector-sqlserver-2.7.4.Final-plugin.tar.gz /tmp/
RUN tar -xzf /tmp/debezium-connector-sqlserver-2.7.4.Final-plugin.tar.gz \
    -C /opt/kafka/plugins/debezium-sqlserver \
    && rm /tmp/*.tar.gz

USER 1001
