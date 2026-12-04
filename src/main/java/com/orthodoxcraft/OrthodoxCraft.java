package com.orthodoxcraft;

import com.orthodoxcraft.calendar.CalendarJoinListener;
import com.orthodoxcraft.calendar.CalendarView;
import com.orthodoxcraft.calendar.ChatCalendarView;
import com.orthodoxcraft.calendar.FastCommand;
import com.orthodoxcraft.calendar.FeastAnnouncer;
import com.orthodoxcraft.calendar.FeastEvents;
import com.orthodoxcraft.calendar.OrthodoxCalendar;
import com.orthodoxcraft.chat.PaschalGreetingListener;
import com.orthodoxcraft.chat.ProfanityListener;
import com.orthodoxcraft.core.AdminCommand;
import com.orthodoxcraft.core.ConfigUpgrade;
import com.orthodoxcraft.core.Cooldowns;
import com.orthodoxcraft.core.Messages;
import com.orthodoxcraft.core.Sounds;
import com.orthodoxcraft.devotion.AlmsListener;
import com.orthodoxcraft.devotion.ConfessCommand;
import com.orthodoxcraft.devotion.DevotionService;
import com.orthodoxcraft.devotion.PrayCommand;
import com.orthodoxcraft.devotion.PriestListener;
import com.orthodoxcraft.devotion.PriestSubcommand;
import com.orthodoxcraft.devotion.Priests;
import com.orthodoxcraft.fasting.FastingListener;
import com.orthodoxcraft.integrations.PlaceholderHook;
import com.orthodoxcraft.virtue.AttributeVirtueEffects;
import com.orthodoxcraft.virtue.ChatVirtueView;
import com.orthodoxcraft.virtue.PdcVirtueStore;
import com.orthodoxcraft.virtue.ScoreIndex;
import com.orthodoxcraft.virtue.ScoreLookup;
import com.orthodoxcraft.virtue.SinListener;
import com.orthodoxcraft.virtue.TabVirtueDisplay;
import com.orthodoxcraft.virtue.VirtueCommand;
import com.orthodoxcraft.virtue.VirtueJoinListener;
import com.orthodoxcraft.virtue.VirtueService;
import com.orthodoxcraft.virtue.YamlScoreIndex;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

/**
 * Plugin entry point. Holds the current {@link Settings}, {@link Messages} and calendar, all of which are replaced
 * atomically on {@code /oc reload}; features read them per event rather than caching them.
 */
// Not final: MockBukkit subclasses the plugin in tests.
public class OrthodoxCraft extends JavaPlugin {

    private static final long DISPLAY_REFRESH_TICKS = 20L * 60;
    private static final long FEAST_CHECK_TICKS = 20L * 30;

    private volatile Settings settings;
    private volatile OrthodoxCalendar calendar;
    private volatile int configVersion;
    private Messages messages;
    private Cooldowns cooldowns;
    private VirtueService virtue;
    private ScoreIndex scores;
    private @Nullable Runnable unregisterPlaceholders;
    private DevotionService devotion;
    private Priests priests;
    private Sounds sounds;
    private CalendarView calendarView;
    private final SettableClock clock = new SettableClock(Clock.systemUTC());

    @Override
    public void onEnable() {
        saveDefaultConfig();
        messages = new Messages(this);
        loadSettings();
        createServices();
        registerListeners();
        getServer().getOnlinePlayers().forEach(virtue::refresh);
        scheduleTasks();
        hookIntegrations();
        registerCommands();
        logToday();
    }

    private void createServices() {
        sounds = new Sounds(() -> settings().sounds());
        calendarView = new ChatCalendarView(messages, sounds);
        cooldowns = new Cooldowns(this, clock, c -> settings().cooldown(c));
        scores = new YamlScoreIndex(new File(getDataFolder(), "scores.yml"), getLogger(), clock);
        virtue = new VirtueService(
                this::settings,
                new PdcVirtueStore(this),
                new ChatVirtueView(messages),
                new AttributeVirtueEffects(this),
                new TabVirtueDisplay(messages),
                scores,
                clock,
                this::isGreatFeast);
        priests = new Priests(this);
        devotion = new DevotionService(this::settings, virtue, cooldowns, priests);
    }

    private void registerListeners() {
        var pm = getServer().getPluginManager();
        pm.registerEvents(new PriestListener(priests, devotion, messages, sounds), this);
        pm.registerEvents(new SinListener(this), this);
        pm.registerEvents(new VirtueJoinListener(this), this);
        pm.registerEvents(new FastingListener(this), this);
        pm.registerEvents(
                new CalendarJoinListener(this, this::calendar, this::settings, this::raisedCap, calendarView), this);
        pm.registerEvents(new ProfanityListener(this), this);
        pm.registerEvents(new PaschalGreetingListener(this), this);
        pm.registerEvents(new AlmsListener(this), this);
    }

    private void scheduleTasks() {
        var scheduler = getServer().getScheduler();
        // Keeps "today" on the HUD right across midnight, and saves the score index.
        scheduler.runTaskTimer(this, this::everyMinute, DISPLAY_REFRESH_TICKS, DISPLAY_REFRESH_TICKS);
        var feasts = new FeastAnnouncer(this::calendar, this::settings, this::raisedCap, getServer(), calendarView);
        scheduler.runTaskTimer(this, feasts, FEAST_CHECK_TICKS, FEAST_CHECK_TICKS);
    }

    private void hookIntegrations() {
        // PlaceholderHook is the only class that touches PlaceholderAPI; it's never loaded without it.
        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            unregisterPlaceholders = PlaceholderHook.register(this);
        }
    }

    private void registerCommands() {
        var admin = new AdminCommand(
                        messages, this::reload, () -> getPluginMeta().getVersion())
                .register("priest", new PriestSubcommand(messages, priests));
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            var reg = event.registrar();
            reg.register("pray", "Pray", new PrayCommand(devotion, messages, sounds));
            reg.register(
                    "confess", "Confess (near a lectern or priest)", new ConfessCommand(devotion, messages, sounds));
            reg.register("virtue", "Show virtue scores", new VirtueCommand(this));
            reg.register("fast", "Today's fasting rule and feast", new FastCommand(this));
            reg.register("orthodoxcraft", "OrthodoxCraft admin", List.of("oc"), admin);
        });
    }

    private void logToday() {
        var today = calendar.todayInfo();
        getLogger()
                .info("Today: " + today.fast() + (today.period() == null ? "" : " (" + today.period() + ")")
                        + (today.feast() == null ? "" : ", feast: " + today.feast()));
    }

    @Override
    public void onDisable() {
        if (unregisterPlaceholders != null) unregisterPlaceholders.run();
        if (virtue == null) return;
        // Save first: a failure clearing one player mustn't lose the index.
        scores.flush();
        for (var p : getServer().getOnlinePlayers()) {
            try {
                virtue.clearEffects(p);
                virtue.clearDisplay(p);
            } catch (RuntimeException e) {
                getLogger().log(Level.WARNING, "Couldn't clear virtue from " + p.getName(), e);
            }
        }
    }

    /** Re-reads config.yml and messages.yml. Main thread only. */
    public void reload() {
        reloadConfig();
        messages.reload();
        loadSettings();
        getServer().getOnlinePlayers().forEach(virtue::refresh);
    }

    /** A great feast with feast events on: the day the virtue cap rises. */
    private boolean isGreatFeast(LocalDate date) {
        return FeastEvents.on(settings, calendar, date);
    }

    /** The feast-day virtue cap, if it's above the daily one. Calendar code reads it from here, not from virtue. */
    private OptionalInt raisedCap() {
        return settings.virtue().balance().raisedCap();
    }

    private void everyMinute() {
        getServer().getOnlinePlayers().forEach(virtue::refreshDisplay);
        // Snapshot here, write off the main thread.
        scores.pendingWrite().ifPresent(w -> getServer().getScheduler().runTaskAsynchronously(this, w));
    }

    /** Warns about keys missing from the server's config.yml, then parses it. */
    private void loadSettings() {
        configVersion = ConfigUpgrade.check(bundledConfig(), getConfig(), getLogger());
        Settings s = Settings.load(getConfig(), getLogger());
        settings = s;
        calendar = new OrthodoxCalendar(s.zone(), clock);
    }

    /** The config.yml inside the jar. */
    private YamlConfiguration bundledConfig() {
        var in = getResource("config.yml");
        if (in == null) return new YamlConfiguration();
        try (var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return YamlConfiguration.loadConfiguration(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Settings settings() {
        return settings;
    }

    public OrthodoxCalendar calendar() {
        return calendar;
    }

    /** The server's {@code config-version}; below {@link ConfigUpgrade#CURRENT_VERSION}, keys may be missing. */
    public int configVersion() {
        return configVersion;
    }

    public Cooldowns cooldowns() {
        return cooldowns;
    }

    public Messages messages() {
        return messages;
    }

    public VirtueService virtue() {
        return virtue;
    }

    /** Last known names and scores, online or not. Safe from any thread. */
    public ScoreLookup scores() {
        return scores;
    }

    public DevotionService devotion() {
        return devotion;
    }

    public Priests priests() {
        return priests;
    }

    public Sounds sounds() {
        return sounds;
    }

    /** The one clock every feature reads. Tests replace its time with {@link #setClock}. */
    public Clock clock() {
        return clock;
    }

    /** Test hook: every feature's clock now reads {@code time}. */
    void setClock(Clock time) {
        clock.source.set(time);
    }

    /** A clock whose source can be swapped after features captured it, including copies made by {@code withZone}. */
    private static final class SettableClock extends Clock {
        private final AtomicReference<Clock> source;
        private final ZoneId zone;

        SettableClock(Clock source) {
            this(new AtomicReference<>(source), source.getZone());
        }

        private SettableClock(AtomicReference<Clock> source, ZoneId zone) {
            this.source = source;
            this.zone = zone;
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new SettableClock(source, zone);
        }

        @Override
        public Instant instant() {
            return source.get().instant();
        }
    }
}
