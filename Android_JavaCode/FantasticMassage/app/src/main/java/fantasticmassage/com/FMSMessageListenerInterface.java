package fantasticmassage.com;

public interface FMSMessageListenerInterface {
    /**
     * To call this method when new message received and send back
     * @param message Message
     */
    void messageReceived(String message);
}
