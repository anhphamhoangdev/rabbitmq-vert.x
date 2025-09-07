package common;

import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.rabbitmq.RabbitMQClient;
import io.vertx.rabbitmq.RabbitMQOptions;

public class RabbitMQConnection {

    private static final Logger log = Logger.getLogger(RabbitMQConnection.class);
    private static RabbitMQClient client;

    public static RabbitMQClient getClient(Vertx vertx) {
        if (client == null) {
            JsonObject rabbitConfig = ConfigLoader.getRabbitMQConfig();

            RabbitMQOptions options = new RabbitMQOptions()
                    .setHost(rabbitConfig.getString("host", "localhost"))
                    .setPort(rabbitConfig.getInteger("port", 5672))
                    .setUser(rabbitConfig.getString("username", "guest"))
                    .setPassword(rabbitConfig.getString("password", "guest"))
                    .setVirtualHost(rabbitConfig.getString("virtualHost", "/"))
                    .setConnectionTimeout(rabbitConfig.getInteger("connectionTimeout", 6000))
                    .setRequestedHeartbeat(rabbitConfig.getInteger("heartbeat", 60))
                    .setHandshakeTimeout(6000)
                    .setRequestedChannelMax(5)
                    .setNetworkRecoveryInterval(500)
                    .setAutomaticRecoveryEnabled(rabbitConfig.getBoolean("automaticRecovery"));

            client = RabbitMQClient.create(vertx, options);

            log.connection("Client created: {}:{}",
                    rabbitConfig.getString("host"),
                    rabbitConfig.getInteger("port"));
        }
        return client;
    }

    public static void testConnection(Vertx vertx) {
        RabbitMQClient client = getClient(vertx);

        log.info("Testing connection...");

        client.start()
                .onSuccess(v -> {
                    log.success("Connection established");

                    // Test basic operation
                    client.queueDeclare("test-connection-queue", false, false, true)
                            .onSuccess(declareResult -> {
                                log.info("Test queue created");

                                // Clean up
                                client.queueDelete("test-connection-queue")
                                        .onSuccess(deleteResult -> {
                                            log.success("Connection test completed");
                                        })
                                        .onFailure(deleteErr -> {
                                            log.warn("Could not delete test queue: {}", deleteErr.getMessage());
                                        });
                            })
                            .onFailure(declareErr -> {
                                log.error("Failed to create test queue: {}", declareErr.getMessage());
                            });
                })
                .onFailure(err -> {
                    JsonObject rabbitConfig = ConfigLoader.getRabbitMQConfig();

                    log.error("Connection failed: {}", err.getMessage());
                    log.info("Check RabbitMQ server at {}:{}",
                            rabbitConfig.getString("host"),
                            rabbitConfig.getInteger("port"));
                });
    }

    public static void closeConnection() {
        if (client != null) {
            client.stop()
                    .onSuccess(v -> log.info("Connection closed"))
                    .onFailure(err -> log.error("Error closing connection: {}", err.getMessage()));
        }
    }
}