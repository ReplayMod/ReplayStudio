/*
 * This file is part of ReplayStudio.
 *
 * ReplayStudio is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package com.replaymod.replaystudio.protocol;

import com.replaymod.replaystudio.lib.viaversion.api.protocol.version.ProtocolVersion;

/**
 * Minecraft versions which the bundled ViaVersion does not know about yet.
 * There is no ViaVersion protocol for them, so {@link PacketTypeRegistry} derives their packet ids from the
 * previous version, and replays from other versions cannot be converted to them.
 */
public class ExtraProtocolVersions {
    public static final ProtocolVersion v26_4 = register(778, "26.4");

    private static ProtocolVersion register(int version, String name) {
        if (ProtocolVersion.isRegistered(version)) {
            return ProtocolVersion.getProtocol(version);
        }
        return ProtocolVersion.register(version, name);
    }

    /** Makes sure all versions above are registered. */
    public static void init() {
    }
}
