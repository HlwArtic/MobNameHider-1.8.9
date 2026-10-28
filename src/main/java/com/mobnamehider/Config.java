package com.mobnamehider;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** All settings. Saved as config/mobnamehider.json (edit it by hand or use the GUI). */
public class Config {
    public static final String HIDE_LISTED = "HIDE_LISTED";
    public static final String HIDE_ALL_EXCEPT = "HIDE_ALL_EXCEPT";

    private static final Logger LOG = LogManager.getLogger("MobNameHider");
    private static Config instance = new Config();
    private static File file;

    /** Master switch. */
    public boolean enabled = true;
    /** HIDE_LISTED = hide names that match a rule, HIDE_ALL_EXCEPT = hide every name that does NOT match a rule. */
    public String mode = HIDE_LISTED;
    /** Rules may affect other players' name tags. */
    public boolean affectPlayers = false;
    /** Rules may affect armor stands (many servers show mob names / health bars as armor stands). */
    public boolean affectArmorStands = true;
    /** Rules may affect all other living entities (zombies, pigs, villagers, ...). */
    public boolean affectMobs = true;
    /** Only affect entities that have a custom name tag (players are exempt from this check). */
    public boolean onlyCustomNamed = false;
    /** Only hide when the entity is at least this many blocks away (0 = no minimum). */
    public double minDistance = 0.0;
    /** Only hide when the entity is at most this many blocks away (0 = no maximum). */
    public double maxDistance = 0.0;
    /** Print a chat message when the toggle key flips the mod on/off. */
    public boolean chatFeedback = true;
    public List<Rule> rules = new ArrayList<Rule>();

    public static Config get() {
        return instance;
    }

    public static void init(File configFile) {
        file = configFile;
        load();
    }

    public static void load() {
        if (file == null) {
            return;
        }
        if (!file.exists()) {
            save();
            return;
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Config loaded = new GsonBuilder().create().fromJson(reader, Config.class);
            if (loaded != null) {
                loaded.sanitize();
                instance = loaded;
            }
        } catch (Exception e) {
            LOG.error("Could not read " + file + " - using defaults for this session", e);
        }
    }

    public static void save() {
        if (file == null) {
            return;
        }
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                gson.toJson(instance, writer);
            }
        } catch (Exception e) {
            LOG.error("Could not write " + file, e);
        }
    }

    private void sanitize() {
        if (rules == null) {
            rules = new ArrayList<Rule>();
        }
        for (Iterator<Rule> it = rules.iterator(); it.hasNext();) {
            if (it.next() == null) {
                it.remove();
            }
        }
        for (Rule r : rules) {
            if (r.pattern == null) {
                r.pattern = "";
            }
            String k = r.kind == null ? Rule.TYPE : r.kind.toUpperCase(Locale.ROOT);
            if (!k.equals(Rule.TYPE) && !k.equals(Rule.NAME) && !k.equals(Rule.REGEX)) {
                k = Rule.TYPE;
            }
            r.kind = k;
        }
        if (mode == null || (!mode.equals(HIDE_LISTED) && !mode.equals(HIDE_ALL_EXCEPT))) {
            mode = HIDE_LISTED;
        }
        if (minDistance < 0 || Double.isNaN(minDistance)) {
            minDistance = 0;
        }
        if (maxDistance < 0 || Double.isNaN(maxDistance)) {
            maxDistance = 0;
        }
    }

    public boolean hasRule(String kind, String pattern) {
        for (Rule r : rules) {
            if (r != null && r.kind != null && r.kind.equals(kind)
                    && r.pattern != null && r.pattern.equalsIgnoreCase(pattern)) {
                return true;
            }
        }
        return false;
    }

    /** Adds the rule and saves. Returns false if it is empty or already present. */
    public boolean addRule(Rule rule) {
        if (rule == null || rule.pattern == null || rule.pattern.trim().isEmpty()) {
            return false;
        }
        if (hasRule(rule.kind, rule.pattern)) {
            return false;
        }
        rules.add(rule);
        save();
        return true;
    }
}
