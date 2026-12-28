package frogyfyy;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.*;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;

public class Pay {
    static class Payment {
        final String name;
        final BigDecimal amount;
        boolean done;
        Payment(String name, BigDecimal amount) { this.name = name; this.amount = amount; }
    }

    private static final Pattern PAID = Pattern.compile("(\\.?\\w{3,16}) paid you \\$ ?([\\d.,]+[KMBTkmbt]?)\\.?(?: \\[2x\\] \\[Bal\\])?");
    private static final List<Payment> payments = new ArrayList<>();
    private static String approved, pending;

    static List<Payment> recent() { return payments; }

    static void register() {
        ClientSendMessageEvents.ALLOW_COMMAND.register(command -> {
            if (command.equals(approved)) { approved = null; return true; }
            String[] p = command.trim().split("\\s+");
            if (p.length < 3 || !(p[0].equalsIgnoreCase("pay") || p[0].equalsIgnoreCase("epay"))) return true;
            BigDecimal amount = parse(p[2]), limit = parse(Config.get().payLimit);
            if (amount != null && limit != null && amount.compareTo(limit) <= 0) return true;
            pending = command;
            return false;
        });
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            Matcher m = match(message);
            if (overlay || m == null) return message;
            BigDecimal value = parse(m.group(2));
            if (value == null) return message;
            String twice = "/pay " + m.group(1) + " " + format(value.multiply(BigDecimal.valueOf(2)));
            return Component.literal(m.group(1)).withColor(0x55FFFF)
                    .append(Component.literal(" paid you ").withColor(0xFFFFFF))
                    .append(Component.literal("$" + m.group(2)).withColor(Config.COLORS[Config.get().moneyColor] & 0xFFFFFF))
                    .append(clickable(" [2x]", 0x55FF55, twice))
                    .append(clickable(" [Bal]", 0xFFDD33, "/bal " + m.group(1)));
        });
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            Matcher m = overlay ? null : match(message);
            if (m == null) return;
            BigDecimal amount = parse(m.group(2));
            if (amount == null) return;
            payments.add(0, new Payment(m.group(1), amount));
            if (payments.size() > 8) payments.remove(payments.size() - 1);
        });
    }

    private static Component clickable(String label, int color, String command) {
        return Component.literal(label).withStyle(s -> s.withColor(color).withClickEvent(new ClickEvent.SuggestCommand(command)));
    }

    private static Matcher match(Component message) {
        Matcher m = PAID.matcher(ChatFormatting.stripFormatting(message.getString()).trim());
        return m.matches() ? m : null;
    }

    static BigDecimal parse(String text) {
        String t = text.trim().replace(",", "").replace("$", "").toUpperCase(Locale.ROOT);
        if (!t.matches("\\d+(\\.\\d+)?[KMBT]?")) return null;
        int power = "KMBT".indexOf(t.charAt(t.length() - 1)) + 1;
        if (power > 0) t = t.substring(0, t.length() - 1);
        return new BigDecimal(t).movePointRight(power * 3);
    }

    static String format(BigDecimal value) {
        String[] units = {"", "K", "M", "B", "T"};
        int i = 0;
        while (i < 4 && value.compareTo(BigDecimal.valueOf(1000)) >= 0) { value = value.movePointLeft(3); i++; }
        return value.stripTrailingZeros().toPlainString() + units[i];
    }

    static void send(String command) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.connection.sendCommand(command);
    }

    static void doubleIt(Payment p) {
        p.done = true;
        send("pay " + p.name + " " + format(p.amount.multiply(BigDecimal.valueOf(2))));
    }

    static void tick(Minecraft mc) {
        if (pending == null) return;
        String command = pending;
        pending = null;
        mc.setScreen(new ConfirmScreen(yes -> {
            mc.setScreen(null);
            if (yes) { approved = command; send(command); }
        }, Component.literal("Send this payment?"), Component.literal("/" + command)));
    }
}
