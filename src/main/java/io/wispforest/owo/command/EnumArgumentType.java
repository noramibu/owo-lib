package io.wispforest.owo.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.wispforest.owo.Owo;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/**
 * A simple implementation of {@link ArgumentType} that works with any {@code enum}.
 * It is recommended to create one instance of this and use it both in the call
 * to {@link net.minecraft.commands.Commands#argument(String, ArgumentType)}
 * as well as for getting the supplied argument via {@link #get(CommandContext, String)}
 *
 * @param <T> The {@code enum} this instance can parse
 */
public class EnumArgumentType<T extends Enum<T>> implements SerializableArgument.BrigadierWrapper<Enum<T>> {

    private final DynamicCommandExceptionType noValueException;
    private final String noElementMessage;
    private final Class<T> enumClass;
    private final SerializedArgument<T> serialized;

    private EnumArgumentType(Class<T> enumClass, String noElementMessage) {
        this.enumClass = enumClass;
        this.serialized = new SerializedArgument<>(this);
        this.noElementMessage = noElementMessage;
        this.noValueException = new DynamicCommandExceptionType(o -> Component.literal(this.noElementMessage.replace("{}", o.toString())));
    }

    /**
     * Creates a new instance that uses {@code Invalid enum value '{}'} as the
     * error message if an invalid value is supplied. This <b>must</b> be called
     * on both <b>server and client</b> so the serializer can be registered correctly.
     * Since the instance is added to the type registry, this must happen during mod
     * initialization when the registries are mutable
     *
     * @param enumClass The {@code enum} type to parse for
     * @param <T>       The {@code enum} type to parse for
     * @return A new argument type that can parse instances of {@code T}
     */
    public static <T extends Enum<T>> EnumArgumentType<T> create(Class<T> enumClass) {
        return create(enumClass, "Invalid enum value '{}'");
    }

    /**
     * Creates a new instance that uses {@code noElementMessage} as the
     * error message if an invalid value is supplied. This <b>must</b> be called
     * on both <b>server and client</b> so the serializer can be registered correctly
     * Since the instance is added to the type registry, this must happen during mod
     * initialization when the registries are mutable
     *
     * @param enumClass        The {@code enum} type to parse for
     * @param noElementMessage The error message to send if an invalid value is
     *                         supplied, with an optional {@code {}} placeholder
     *                         for the supplied value
     * @param <T>              The {@code enum} type to parse for
     * @return A new argument type that can parse instances of {@code T}
     */
    public static <T extends Enum<T>> EnumArgumentType<T> create(Class<T> enumClass, String noElementMessage) {
        final var type = new EnumArgumentType<>(enumClass, noElementMessage);
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE,
            Owo.id("enum_" + enumClass.getName().toLowerCase(Locale.ROOT)), type.serialized.type());
        return type;
    }

    @Override
    public SerializableArgument<Enum<T>> argument() {
        return this.serialized;
    }

    public T get(CommandContext<?> context, String name) {
        return context.getArgument(name, enumClass);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return this.suggest(builder);
    }

    @Override
    public T parse(StringReader reader) throws CommandSyntaxException {
        final var name = reader.readString();
        try {
            return Enum.valueOf(enumClass, name);
        } catch (IllegalArgumentException e) {
            throw noValueException.create(name);
        }
    }

    private CompletableFuture<Suggestions> suggest(SuggestionsBuilder builder) {
        return SuggestionContext.suggest(Arrays.stream(this.enumClass.getEnumConstants()).map(Enum::toString), builder);
    }

    private static final class SerializedArgument<T extends Enum<T>>
        implements SerializableArgument.ContextFree<Enum<T>> {

        private final EnumArgumentType<T> argument;
        private final SerializableArgument.Type<SerializedArgument<T>> type = SerializableArgument.singletonType(this);

        private SerializedArgument(EnumArgumentType<T> argument) {
            this.argument = argument;
        }

        @Override
        public T parse(StringReader reader) throws CommandSyntaxException {
            return this.argument.parse(reader);
        }

        @Override
        public CompletableFuture<Suggestions> listSuggestions(
            CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder
        ) {
            return this.argument.suggest(builder);
        }

        @Override
        public SerializableArgument.Type<SerializedArgument<T>> type() {
            return this.type;
        }
    }
}
