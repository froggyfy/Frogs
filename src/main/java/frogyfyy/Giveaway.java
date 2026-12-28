package frogyfyy;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class Giveaway {
    static final String[] GAMES = {"Frog Feast", "50/50 Doors", "Lucky Block"};
    enum State { IDLE, JOINING, PLAYING }

    static State state = State.IDLE;
    static final LinkedHashSet<String> players = new LinkedHashSet<>();
    private static final List<String> alive = new ArrayList<>();
    static final List<String> round = new ArrayList<>();
    static final Set<String> safe = new HashSet<>();
    static int safeDoor;
    private static long roundStart, roundLength;
    private static final Random random = new Random();
    private static long endsAt, nextRound, recentUntil, resultUntil;
    private static String recentName = "", result = "";

    static void start() {
        players.clear();
        result = "";
        recentName = "";
        state = State.JOINING;
        endsAt = System.currentTimeMillis() + Config.get().countdown * 1000L;
        TwitchChat.connect(Config.get().channel);
    }

    static void join(String name) {
        if (state != State.JOINING || !name.matches("\\.?\\w{3,16}") || !players.add(name)) return;
        recentName = "+ " + name;
        recentUntil = System.currentTimeMillis() + 3000;
    }

    static void addTime(int seconds) {
        if (state == State.JOINING) endsAt += seconds * 1000L;
    }

    static void startNow() {
        if (state == State.JOINING) endsAt = System.currentTimeMillis();
    }

    static void cancel() {
        state = State.IDLE;
        round.clear();
        result = "";
        TwitchChat.close();
    }

    static void tick() {
        long now = System.currentTimeMillis();
        if (state == State.JOINING && now >= endsAt) {
            TwitchChat.close();
            alive.clear();
            alive.addAll(players);
            if (alive.isEmpty()) { finish("Nobody joined"); return; }
            state = State.PLAYING;
            round.clear();
            nextRound = now;
        } else if (state == State.PLAYING && now >= nextRound) {
            if (!round.isEmpty()) {
                alive.retainAll(safe);
                round.clear();
            }
            int winners = Math.max(1, Config.get().winners);
            if (alive.size() <= winners) {
                finish("Winners: " + String.join(", ", alive));
                return;
            }
            round.addAll(alive);
            Collections.shuffle(round, random);
            safe.clear();
            safe.addAll(round.subList(0, Math.max(winners, round.size() / 2)));
            Collections.shuffle(round, random);
            safeDoor = random.nextInt(2);
            int rounds = 1;
            for (int n = players.size(); n / 2 > winners; n /= 2) rounds++;
            roundLength = Math.max(3000, Math.min(10000, Config.get().gameLength * 1000L / rounds));
            roundStart = now;
            nextRound = now + roundLength;
        }
    }

    static boolean showGame() { return state == State.PLAYING && !round.isEmpty(); }

    static float progress() {
        return Math.min(1f, (System.currentTimeMillis() - roundStart) / (float) roundLength);
    }

    private static void finish(String text) {
        state = State.IDLE;
        result = text;
        resultUntil = System.currentTimeMillis() + 15000;
        var player = Minecraft.getInstance().player;
        if (player != null) player.displayClientMessage(Component.literal("[Giveaway] " + text), false);
    }

    static boolean visible() {
        return state != State.IDLE || System.currentTimeMillis() < resultUntil && !result.isEmpty();
    }

    static String status() {
        long left = Math.max(0, (endsAt - System.currentTimeMillis() + 999) / 1000);
        if (state == State.JOINING) return String.format("Starts in %d:%02d", left / 60, left % 60);
        if (state == State.PLAYING) return "Alive: " + alive.size();
        return result.isEmpty() ? "Ready" : result;
    }

    static String recent() {
        if (state == State.PLAYING) return "";
        return System.currentTimeMillis() < recentUntil ? recentName : "";
    }
}
