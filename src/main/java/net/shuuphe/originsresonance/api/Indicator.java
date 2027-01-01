package net.shuuphe.originsresonance.api;

/**
 * indicators above the hunger bar.
 *
 * @param label translation key of wat the indicator is for
 * @param value ticks left, or the number of stacks
 * @param max   total ticks, or the most stacks
 */
public record Indicator(String label, Kind kind, int value, int max) {
    public enum Kind {
        COOLDOWN,
        TIMER,
        STACKS
    }

    public static Indicator cooldown(String label, int left, int total) {
        return new Indicator(label, Kind.COOLDOWN, left, total);
    }

    public static Indicator timer(String label, int left, int total) {
        return new Indicator(label, Kind.TIMER, left, total);
    }

    public static Indicator stacks(String label, int count, int most) {
        return new Indicator(label, Kind.STACKS, count, most);
    }
}