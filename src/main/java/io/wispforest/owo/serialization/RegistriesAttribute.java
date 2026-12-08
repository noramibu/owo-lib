package io.wispforest.owo.serialization;

import io.wispforest.endec.SerializationAttribute;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.IdMapProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RegistriesAttribute implements SerializationAttribute.Instance {

    public static final SerializationAttribute.WithValue<RegistriesAttribute> REGISTRIES = SerializationAttribute.withValue("registries");

    private final HolderGetter.Provider infoLookup;
    private final @Nullable IdMapProvider ids;

    private RegistriesAttribute(HolderGetter.Provider infoLookup, @Nullable IdMapProvider ids) {
        this.infoLookup = infoLookup;
        this.ids = ids;
    }

    public static RegistriesAttribute of(RegistryAccess registryAccess) {
        return new RegistriesAttribute(registryAccess, registryAccess);
    }

    public static RegistriesAttribute fromBuffer(RegistryFriendlyByteBuf buffer) {
        return new RegistriesAttribute(buffer.registries(), buffer.ids());
    }

    public static RegistriesAttribute fromInfoGetter(HolderGetter.Provider lookup) {
        return new RegistriesAttribute(lookup, lookup instanceof IdMapProvider provider ? provider : null);
    }

    RegistryFriendlyByteBuf wrapBuffer(ByteBuf buffer) {
        if (this.ids == null) {
            throw new IllegalStateException("This instance of RegistriesAttribute does not supply registry ID maps");
        }
        return new RegistryFriendlyByteBuf(buffer, this.infoLookup, this.ids);
    }

    public HolderGetter.Provider infoGetter() {
        return this.infoLookup;
    }

    public boolean hasRegistryAccess() {
        return this.infoLookup instanceof RegistryAccess;
    }

    public @NotNull RegistryAccess registryAccess() {
        if (!this.hasRegistryAccess()) {
            throw new IllegalStateException("This instance of RegistriesAttribute does not supply RegistryAccess");
        }

        return (RegistryAccess) this.infoLookup;
    }

    @Override
    public SerializationAttribute attribute() {
        return REGISTRIES;
    }

    @Override
    public Object value() {
        return this;
    }
}
