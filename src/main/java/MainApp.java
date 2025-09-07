import common.ConfigLoader;
import common.RabbitMQConnection;
import io.vertx.core.Vertx;

public class MainApp {

    public static void main(String[] args) {
        Vertx vertx = Vertx.vertx();
        RabbitMQConnection.getClient(vertx);
    }

}
