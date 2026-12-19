/*
 * Copyright (c) 2021
 *
 * This file is part of ReplayStudio.
 *
 * ReplayStudio is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * ReplayStudio is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with ReplayStudio.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.replaymod.replaystudio.protocol.packets;

import com.replaymod.replaystudio.protocol.ExtraProtocolVersions;
import com.replaymod.replaystudio.protocol.Packet;
import com.replaymod.replaystudio.protocol.PacketType;
import com.replaymod.replaystudio.protocol.PacketTypeRegistry;
import com.replaymod.replaystudio.lib.viaversion.api.protocol.version.ProtocolVersion;
import com.replaymod.replaystudio.util.Property;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class PacketLoginSuccess {
    private final UUID id;
    private final String name;
    private final List<Property> properties; // 1.19+
    private final boolean strictErrorHandling; // 1.20.5 - 1.21.1
    private final UUID sessionId; // 26.2+

    public PacketLoginSuccess(UUID id, String name, List<Property> properties, boolean strictErrorHandling, UUID sessionId) {
        this.id = id;
        this.name = name;
        this.properties = properties;
        this.strictErrorHandling = strictErrorHandling;
        this.sessionId = sessionId;
    }

    public static PacketLoginSuccess read(Packet packet) throws IOException {
        try (Packet.Reader in = packet.reader()) {
            UUID id;
            if (packet.atLeast(ProtocolVersion.v1_16)) {
                id = in.readUUID();
            } else {
                id = UUID.fromString(in.readString());
            }
            String name = in.readString();
            List<Property> properties = null;
            if (packet.atLeast(ProtocolVersion.v1_19)) {
                properties = in.readList(() -> Property.read(in));
            }
            boolean strictErrorHandling = false;
            if (packet.atLeast(ProtocolVersion.v1_20_5) && packet.olderThan(ProtocolVersion.v1_21_2)) {
                strictErrorHandling = in.readBoolean();
            }
            UUID sessionId = null;
            if (packet.atLeast(ProtocolVersion.v26_2)) {
                sessionId = in.readUUID();
            }
            // 26.4+: a trailing byte with the connection options (encryption, compression) follows. It describes the
            // original connection, never the replay one, so it is dropped here and written as 0.
            return new PacketLoginSuccess(id, name, properties, strictErrorHandling, sessionId);
        }
    }

    public Packet write(PacketTypeRegistry registry) throws IOException {
        Packet packet = new Packet(registry, PacketType.LoginSuccess);
        try (Packet.Writer out = packet.overwrite()) {
            if (packet.atLeast(ProtocolVersion.v1_16)) {
                out.writeUUID(id);
            } else {
                out.writeString(id.toString());
            }
            out.writeString(name);
            if (packet.atLeast(ProtocolVersion.v1_19)) {
                out.writeList(properties, it -> it.write(out));
            }
            if (packet.atLeast(ProtocolVersion.v1_20_5) && packet.olderThan(ProtocolVersion.v1_21_2)) {
                out.writeBoolean(strictErrorHandling);
            }
            if (packet.atLeast(ProtocolVersion.v26_2)) {
                out.writeUUID(sessionId);
            }
            if (packet.atLeast(ExtraProtocolVersions.v26_4)) {
                out.writeByte(0); // connection options
            }
        }
        return packet;
    }
}
