FROM quay.io/keycloak/keycloak:latest

ADD --chown=keycloak:keycloak \
    https://github.com/aznamier/keycloak-event-listener-rabbitmq/releases/download/3.0.5/keycloak-to-rabbit-3.0.5.jar \
    /opt/keycloak/providers/keycloak-to-rabbit-3.0.5.jar

RUN /opt/keycloak/bin/kc.sh build