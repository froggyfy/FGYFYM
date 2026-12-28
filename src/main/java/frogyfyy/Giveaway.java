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
            endsAt = now + Config.get().gameLength * 1000L;
            nextRound = now + 2000;
        } else if (state == State.PLAYING && now >= nextRound) {
            int winners = Math.max(1, Config.get().winners);
            if (alive.size() <= winners) {
                finish("Winners: " + String.join(", ", alive));
                return;
            }
            int roundsLeft = (int) Math.max(1, (endsAt - now) / 2000);
            int remove = (int) Math.ceil((alive.size() - winners) / (double) roundsLeft);
            String last = "";
            for (int i = 0; i < remove; i++) last = alive.remove(random.nextInt(alive.size()));
            result = switch (Config.get().game) {
                case 0 -> "Frog ate " + last;
                case 1 -> "Wrong door: " + last;
                default -> "Bad block: " + last;
            };
            nextRound = now + 2000;
        }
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
        if (state == State.PLAYING) return result;
        return System.currentTimeMillis() < recentUntil ? recentName : "";
    }
}
