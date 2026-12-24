package io.github.bagdad.util;

import io.github.bagdad.model.IFormattable;
import jade.core.AID;
import jade.lang.acl.ACLMessage;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class Logger {

    public static void logSend(ACLMessage msg) {
        AID to = firstReceiver(msg);
        print(msg, msg.getSender(), to != null ? to.getLocalName() : "?");
    }

    public static void logReceive(ACLMessage msg, String receiverName) {
        print(msg, msg.getSender(), receiverName);
    }


    public static void log(String agent, String text) {
        System.out.printf("[%s] %s%n", agent, text);
    }

    private static void print(ACLMessage msg, AID from, String toName) {
        String fromName = from != null ? from.getLocalName() : "?";
        System.out.printf("%n(%s) %s -> %s:%n%s%n",
                ACLMessage.getPerformative(msg.getPerformative()),
                fromName,
                toName != null ? toName : "?",
                formatContent(msg));
    }

    private static AID firstReceiver(ACLMessage msg) {
        if (!msg.getAllReceiver().hasNext()) {
            return null;
        }
        Object next = msg.getAllReceiver().next();
        return next instanceof AID ? (AID) next : null;
    }

    private static String formatContent(ACLMessage msg) {
        try {
            Object obj = msg.getContentObject();
            if (obj != null) {
                return formatObject(obj);
            }
        }
        catch (Exception ignored) { }
        String content = msg.getContent();
        if (content == null || content.isBlank()) {
            return "  <empty>";
        }
        return "  " + content;
    }

    private static String formatObject(Object obj) {
        String text = (obj instanceof IFormattable f) ? f.format() : obj.toString();
        return text;
    }

}