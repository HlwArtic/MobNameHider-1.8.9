package com.mobnamehider;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.EntityLivingBase;

/** Client-side chat command: /mobnames (aliases /mnh, /mobnamehider). */
public class MobNamesCommand extends CommandBase {
    @Override
    public String getCommandName() {
        return "mobnames";
    }

    @Override
    public List<String> getCommandAliases() {
        return Arrays.asList("mnh", "mobnamehider");
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/mobnames [gui|toggle|list|add <type|name|regex> <text>|addlook|remove <n>|clear|reload]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        Config c = Config.get();
        if (args.length == 0 || args[0].equalsIgnoreCase("gui") || args[0].equalsIgnoreCase("open")) {
            MobNameHider.requestGui();
            return;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("toggle")) {
            c.enabled = !c.enabled;
            Config.save();
            MobNameHider.chat("Name hiding is now " + (c.enabled ? "ON" : "OFF"));
        } else if (sub.equals("on") || sub.equals("off")) {
            c.enabled = sub.equals("on");
            Config.save();
            MobNameHider.chat("Name hiding is now " + (c.enabled ? "ON" : "OFF"));
        } else if (sub.equals("list")) {
            if (c.rules.isEmpty()) {
                MobNameHider.chat("No rules yet. Use /mobnames add type Zombie");
            }
            for (int i = 0; i < c.rules.size(); i++) {
                Rule r = c.rules.get(i);
                MobNameHider.chat((i + 1) + ". [" + (r.enabled ? "on" : "off") + "] " + r.kind + ": " + r.pattern);
            }
        } else if (sub.equals("add")) {
            if (args.length < 3) {
                MobNameHider.chat("Usage: /mobnames add <type|name|regex> <text>");
                return;
            }
            String kind = args[1].toUpperCase(Locale.ROOT);
            if (!kind.equals(Rule.TYPE) && !kind.equals(Rule.NAME) && !kind.equals(Rule.REGEX)) {
                MobNameHider.chat("The first word must be type, name or regex.");
                return;
            }
            String text = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
            Rule rule = new Rule(kind, text);
            if (rule.isRegexInvalid()) {
                MobNameHider.chat("That regular expression is not valid.");
                return;
            }
            MobNameHider.chat(c.addRule(rule) ? "Added " + kind.toLowerCase(Locale.ROOT) + " rule: " + text
                    : "That rule already exists.");
        } else if (sub.equals("addlook")) {
            EntityLivingBase target = NameLogic.findLookedAt(96.0);
            if (target == null) {
                MobNameHider.chat("No mob under your crosshair.");
                return;
            }
            String id = NameLogic.typeId(target);
            MobNameHider.chat(c.addRule(new Rule(Rule.TYPE, id)) ? "Added type rule: " + id
                    : "Type " + id + " is already in the list.");
        } else if (sub.equals("remove")) {
            int n = -1;
            if (args.length >= 2) {
                try {
                    n = Integer.parseInt(args[1]);
                } catch (NumberFormatException ignored) {
                    n = -1;
                }
            }
            if (n < 1 || n > c.rules.size()) {
                MobNameHider.chat("Usage: /mobnames remove <number from /mobnames list>");
                return;
            }
            Rule removed = c.rules.remove(n - 1);
            Config.save();
            MobNameHider.chat("Removed " + removed.kind + ": " + removed.pattern);
        } else if (sub.equals("clear")) {
            c.rules.clear();
            Config.save();
            MobNameHider.chat("All rules removed.");
        } else if (sub.equals("reload")) {
            Config.load();
            MobNameHider.chat("Config reloaded (" + Config.get().rules.size() + " rules).");
        } else {
            MobNameHider.chat(getCommandUsage(sender));
        }
    }
}
