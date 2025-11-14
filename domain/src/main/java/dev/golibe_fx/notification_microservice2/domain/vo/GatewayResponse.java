package dev.golibe_fx.notification_microservice2.domain.vo;

public class GatewayResponse {

    private final boolean success;
    private final String gatewayName;
    private final String gatewayIp;
    private final String messageId;
    private final String errorMessage;


    private GatewayResponse(boolean success, String gatewayName, String gatewayIp, String messageId, String errorMessage) {
        this.success = success;
        this.gatewayName = gatewayName;
        this.gatewayIp = gatewayIp;
        this.messageId = messageId;
        this.errorMessage = errorMessage;
    }

    public static GatewayResponse success(String gatewayName, String gatewayIp, String messageId) {
        return new GatewayResponse(true, gatewayName, gatewayIp, messageId, null);
    }

    public static GatewayResponse failure(String gatewayName, String gatewayIp, String errorMessage) {
        return new GatewayResponse(false, gatewayName, gatewayIp, null, errorMessage);
    }



    public boolean isSuccess() {
        return success;
    }

    public boolean isSuccessful() { return success; }
    public String getGatewayName() { return gatewayName; }
    public String getGatewayIp() { return gatewayIp; }
    public String getMessageId() { return messageId; }
    public String getErrorMessage() { return errorMessage; }
}

