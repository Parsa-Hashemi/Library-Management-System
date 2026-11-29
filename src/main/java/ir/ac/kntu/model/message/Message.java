package ir.ac.kntu.model.message;

import ir.ac.kntu.api.SoftDeletable;
import ir.ac.kntu.api.Storable;
import ir.ac.kntu.service.system.DayContainer;

import java.time.LocalDate;

public class Message implements SoftDeletable, Storable {
    private final String senderId;
    private final String content;
    private final LocalDate date;
    private String reply;
    private final Department department;
    private MessageStatus status;
    private LocalDate resolvedDate;
    private boolean isActive = true;

    public Message(
            String senderId, String content, Department department
    ) {
        this.senderId = senderId;
        this.content = content;
        this.date = DayContainer.getCurrentDate();
        this.reply = null;
        this.department = department;
        this.status = MessageStatus.PENDING;
        this.resolvedDate = null;
    }

    public Message(
            String senderId, String content, LocalDate date,
            String reply, MessageStatus status, Department department
    ) {
        this.senderId = senderId;
        this.content = content;
        this.date = date;
        this.reply = reply;
        this.status = status;
        this.department = department;
        this.resolvedDate = null;
    }

    @Override
    public String toFileString() {
        //If there was '|' in the message
        String cleanContent = content.replace("|", " ");
        String replyStr = (reply == null) ? "NO_REPLY" : reply.replace("|", " ");

        String resolvedDateStr = resolvedDate == null
                ? "NO_DATE" : resolvedDate.toString();

        return senderId + "|" + cleanContent + "|" + date + "|"
                + replyStr + "|" + status + "|" + isActive + "|"
                + department + "|" + resolvedDateStr;
    }

    @Override
    public void fromFileString(String data) {
        String[] input = data.split("\\|");
        this.setStatus(MessageStatus.valueOf(input[4]));
        this.setActive(Boolean.parseBoolean(input[5]));
        this.resolvedDate = null;
        if (input.length > 7 && !input[7].equals("NO_DATE")) {
            this.resolvedDate = LocalDate.parse(input[7]);
        }
    }

    @Override
    public boolean isActive() {
        return isActive;
    }

    @Override
    public void setActive(boolean active) {
        this.isActive = active;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getContent() {
        return content;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    public LocalDate getResolvedDate() {
        return resolvedDate;
    }

    public void setResolvedDate(LocalDate resolvedDate) {
        this.resolvedDate = resolvedDate;
    }

    public void answer(String answerText) {
        reply = answerText;
        status = MessageStatus.ANSWERED;
        resolvedDate = DayContainer.getCurrentDate();
    }

    public Department getDepartment() {
        return department;
    }

    @Override
    public String toString() {
        return "[" + date + "] [" + department + "] [" + status
                + "] User (" + senderId + "): " + content;
    }

}
