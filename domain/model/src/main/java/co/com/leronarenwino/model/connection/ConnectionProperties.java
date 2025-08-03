package co.com.leronarenwino.model.connection;

public record ConnectionProperties(
        String hostname,
        String password,
        String username,
        Integer port,
        String virtualhost,
        boolean ssl
) {
    public void validateRequiredFields() {
        if (hostname == null || password == null || username == null || port == null || virtualhost == null) {
            throw new IllegalArgumentException("Some required RabbitMQ connection properties are null");
        }
    }
}
