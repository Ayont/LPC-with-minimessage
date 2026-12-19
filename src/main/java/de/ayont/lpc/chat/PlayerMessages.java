package de.ayont.lpc.chat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;

import java.util.function.Supplier;

/**
 * Builds safe {@link Component}s from raw player chat input.
 *
 * <p>The key security property: a player's message is never deserialized with the full MiniMessage
 * tag set. Interactive tags ({@code click}, {@code hover}, {@code insertion}, {@code selector},
 * ...) are excluded, so a player can never inject a component that runs a command or shows
 * arbitrary tooltips on click.
 */
public final class PlayerMessages {

    /**
     * {@code <shadow>} and {@code <pride>} only exist since Adventure 4.18 (Paper 1.21.4). Paper 1.21 –
     * 1.21.3 bundle an older Adventure, where these {@link StandardTags} methods are missing and
     * calling them would abort the plugin start with a {@link NoSuchMethodError}. On those servers
     * the tags are simply skipped.
     */
    // Lambdas, not method references: a method reference is linked eagerly (outside the try below),
    // a lambda body only when it runs.
    private static final TagResolver SHADOW_COLOR = optional(() -> StandardTags.shadowColor());
    private static final TagResolver PRIDE = optional(() -> StandardTags.pride());

    private PlayerMessages() {
    }

    private static TagResolver optional(Supplier<TagResolver> tag) {
        try {
            return tag.get();
        } catch (LinkageError olderAdventure) {
            return TagResolver.empty();
        }
    }

    /**
     * Creates a MiniMessage instance that only understands cosmetic tags: colors, decorations,
     * gradients, rainbow and reset. Everything else is treated as literal text.
     *
     * @param allowGradients whether {@code <gradient>}, {@code <transition>}, {@code <rainbow>},
     *        and {@code <pride>} are permitted
     * @return a restricted MiniMessage instance suitable for player-supplied input
     */
    public static MiniMessage colorParser(boolean allowGradients) {
        TagResolver resolver = allowGradients
                ? TagResolver.resolver(
                        StandardTags.color(),
                        SHADOW_COLOR,
                        StandardTags.decorations(),
                        StandardTags.gradient(),
                        StandardTags.transition(),
                        StandardTags.rainbow(),
                        PRIDE,
                        StandardTags.reset())
                : TagResolver.resolver(
                        StandardTags.color(),
                        SHADOW_COLOR,
                        StandardTags.decorations(),
                        StandardTags.reset());
        return MiniMessage.builder().tags(resolver).build();
    }

    /**
     * Renders a raw player chat message into a safe component.
     *
     * @param colorParser the restricted parser from {@link #colorParser(boolean)}
     * @param raw         the raw chat input (may be {@code null})
     * @param allowColor  whether the player is permitted to use color codes / cosmetic tags
     * @return a component; literal text when {@code allowColor} is false, otherwise cosmetically
     *         formatted with legacy codes converted and only safe MiniMessage tags honoured
     */
    public static Component render(MiniMessage colorParser, String raw, boolean allowColor) {
        String text = raw == null ? "" : raw;
        if (!allowColor) {
            return Component.text(text);
        }
        // Defence in depth: the restricted parser already rejects interactive tags, but stripInteractive
        // guarantees no click/hover/insertion can ever survive into a player's message component.
        return ComponentSanitizer.stripInteractive(colorParser.deserialize(LegacyColors.toMiniMessage(text)));
    }
}
