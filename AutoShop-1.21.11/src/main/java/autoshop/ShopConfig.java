package autoshop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

public class ShopConfig {
    /** Perintah shop tanpa garis miring. */
    public String command = "shop";
    /** Urutan item yang diklik di menu. */
    public List<String> steps = List.of("minecraft:grass_block", "minecraft:oak_log");
    /** Berapa kali langkah terakhir diklik (jumlah pembelian). */
    public int buyCount = 1;
    public int delayTicks = 8;
    public int timeoutTicks = 100;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static ShopConfig load() throws IOException {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("autoshop.json");
        if (Files.notExists(file)) {
            Files.writeString(file, GSON.toJson(new ShopConfig()));
        }
        ShopConfig config = GSON.fromJson(Files.readString(file), ShopConfig.class);
        if (config == null || config.command == null || config.steps == null || config.steps.isEmpty()) {
            throw new IOException("command atau steps kosong");
        }
        config.delayTicks = Math.max(2, config.delayTicks);
        config.timeoutTicks = Math.max(config.delayTicks + 20, config.timeoutTicks);
        config.buyCount = Math.max(1, config.buyCount);
        return config;
    }
}
