package com.mobnamehider;

import java.util.Locale;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * One "hide the name of ..." rule. Stored in config/mobnamehider.json.
 *
 * kind = TYPE  : pattern is an entity id such as Zombie, Creeper, ArmorStand, Player
 * kind = NAME  : the plain (colour-code-free) name must contain the pattern
 * kind = REGEX : the plain name must match the regular expression (find())
 */
public class Rule {
    public static final String TYPE = "TYPE";
    public static final String NAME = "NAME";
    public static final String REGEX = "REGEX";

    public boolean enabled = true;
    public String kind = TYPE;
    public String pattern = "";
    public boolean matchCase = false;

    private transient boolean ready;
    private transient String preparedKind;
    private transient String preparedPattern;
    private transient boolean preparedCase;
    private transient String lowerPattern = "";
    private transient Pattern regex;

    public Rule() {
    }

    public Rule(String kind, String pattern) {
        this.kind = kind;
        this.pattern = pattern;
    }

    public static String nextKind(String kind) {
        if (TYPE.equals(kind)) {
            return NAME;
        }
        if (NAME.equals(kind)) {
            return REGEX;
        }
        return TYPE;
    }

    public static String label(String kind) {
        if (NAME.equals(kind)) {
            return "Name";
        }
        if (REGEX.equals(kind)) {
            return "Regex";
        }
        return "Type";
    }

    public boolean isRegexInvalid() {
        if (!REGEX.equals(kind) || pattern == null || pattern.isEmpty()) {
            return false;
        }
        prepare();
        return regex == null;
    }

    public boolean matches(String typeId, String plainName) {
        if (!enabled || pattern == null || pattern.isEmpty()) {
            return false;
        }
        prepare();
        if (TYPE.equals(kind)) {
            return typeId != null && typeId.equalsIgnoreCase(pattern.trim());
        }
        if (plainName == null) {
            return false;
        }
        if (NAME.equals(kind)) {
            if (matchCase) {
                return plainName.contains(pattern);
            }
            return plainName.toLowerCase(Locale.ROOT).contains(lowerPattern);
        }
        if (REGEX.equals(kind)) {
            return regex != null && regex.matcher(plainName).find();
        }
        return false;
    }

    private void prepare() {
        if (ready && preparedKind == kind && preparedPattern == pattern && preparedCase == matchCase) {
            return;
        }
        ready = true;
        preparedKind = kind;
        preparedPattern = pattern;
        preparedCase = matchCase;
        lowerPattern = pattern == null ? "" : pattern.toLowerCase(Locale.ROOT);
        regex = null;
        if (REGEX.equals(kind) && pattern != null && !pattern.isEmpty()) {
            try {
                int flags = matchCase ? 0 : (Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
                regex = Pattern.compile(pattern, flags);
            } catch (PatternSyntaxException ex) {
                regex = null;
            }
        }
    }
}
