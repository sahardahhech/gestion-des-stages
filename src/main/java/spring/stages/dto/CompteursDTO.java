package spring.stages.dto;

/**
 * Nombres affichés sur la cloche et sur le lien « Messages ».
 */
public class CompteursDTO {

    private long notifications;

    private long messages;

    public CompteursDTO() {
        super();
    }

    public long getNotifications() {
        return notifications;
    }

    public void setNotifications(long notifications) {
        this.notifications = notifications;
    }

    public long getMessages() {
        return messages;
    }

    public void setMessages(long messages) {
        this.messages = messages;
    }
}
