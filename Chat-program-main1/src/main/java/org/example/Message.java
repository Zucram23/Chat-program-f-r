package org.example;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

enum MessageType {
    TEXT, EMOJI, FILE_TRANSFER, LOGIN, JOIN_ROOM, PRIVATE
}

public class Message {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String clientId;
    private final MessageType type;
    private final LocalDateTime timestamp;
    private final List<String> payloadParts;

    // --- Constructors ---

    public Message(String clientId, MessageType type, LocalDateTime timestamp, List<String> payloadParts) {

        this.clientId = Objects.requireNonNull(clientId);

        this.type = Objects.requireNonNull(type);

        this.timestamp = Objects.requireNonNull(timestamp);

        this.payloadParts = Collections.unmodifiableList(new ArrayList<>(payloadParts));

    }


    // Convenience builder for single-payload messages

    public static Message of(String clientId, MessageType type, String payload) {

        return new Message(clientId, type, LocalDateTime.now(), List.of(payload));

    }


    // --- Parse from a raw line: clientId|timestamp|TYPE|payload( |payload2 |payload3 ...) ---

    public static Message parse(String raw) throws IllegalArgumentException {

        if (raw == null || raw.isBlank()) throw new IllegalArgumentException("Empty message line");


        String[] parts = raw.split("\\|");

        if (parts.length < 4) throw new IllegalArgumentException("Malformed message (need >=4 parts)");


        String clientId = parts[0].trim();

        LocalDateTime ts = LocalDateTime.parse(parts[1].trim(), FMT);

        MessageType type = MessageType.valueOf(parts[2].trim()); // throws if unknown



        List<String> payload = new ArrayList<>();

        for (int i = 3; i < parts.length; i++) payload.add(parts[i]);



        return new Message(clientId, type, ts, payload);
    }


    // --- Serialize to line ---

    public String toLine() {

        StringBuilder sb = new StringBuilder();

        sb.append(clientId).append("|")

                .append(timestamp.format(FMT)).append("|")
                .append(type.name());
        for (String p : payloadParts) {

            sb.append("|").append(p);
        }
        return sb.toString();
    }


    // --- Getters ---

    public String getClientId() { return clientId; }

    public MessageType getType() { return type; }

    public LocalDateTime getTimestamp() { return timestamp; }

    public List<String> getPayloadParts() { return payloadParts; }

    // Helpers for common patterns

    public String firstPayload() { return payloadParts.isEmpty() ? "" : payloadParts.get(0); }

}