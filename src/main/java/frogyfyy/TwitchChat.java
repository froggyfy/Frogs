package frogyfyy;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public class TwitchChat {
    private static volatile Socket socket;
    private static volatile int generation;

    static void connect(String channel) {
        close();
        if (channel.isBlank()) return;
        int mine = generation;
        Thread t = new Thread(() -> {
            try (Socket s = new Socket("irc.chat.twitch.tv", 6667)) {
                if (mine != generation) return;
                socket = s;
                var in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                var out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
                out.print("NICK justinfan" + (10000 + (int) (Math.random() * 80000)) + "\r\n");
                out.print("JOIN #" + channel.trim().toLowerCase(Locale.ROOT) + "\r\n");
                out.flush();
                String line;
                while (mine == generation && (line = in.readLine()) != null) {
                    if (line.startsWith("PING")) { out.print("PONG :tmi.twitch.tv\r\n"); out.flush(); continue; }
                    int i = line.indexOf(" PRIVMSG ");
                    if (i < 0) continue;
                    int m = line.indexOf(" :", i);
                    if (m < 0) continue;
                    String[] words = line.substring(m + 2).trim().split("\\s+");
                    if (words.length >= 2 && words[0].equalsIgnoreCase(Config.get().joinWord))
                        Minecraft.getInstance().execute(() -> { if (mine == generation) Giveaway.join(words[1]); });
                }
            } catch (IOException ignored) { }
        }, "frogify-twitch");
        t.setDaemon(true);
        t.start();
    }

    static void close() {
        generation++;
        try { if (socket != null) socket.close(); } catch (IOException ignored) { }
    }
}
