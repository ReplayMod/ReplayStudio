package com.replaymod.replaystudio.protocol;

import com.replaymod.replaystudio.lib.viaversion.api.protocol.packet.State;
import com.replaymod.replaystudio.lib.viaversion.api.protocol.version.ProtocolVersion;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ExtraProtocolVersionsTest {
    @Test
    public void v26_4IsRegistered() {
        ExtraProtocolVersions.init();
        assertTrue(ProtocolVersion.isRegistered(778));
        assertEquals(ExtraProtocolVersions.v26_4, ProtocolVersion.getProtocol(778));
    }

    /** Ids taken from the order of GameProtocols in the 26.3 and 26.4 client jars. */
    @Test
    public void v26_4PlayIds() {
        PacketTypeRegistry v26_3 = PacketTypeRegistry.get(ProtocolVersion.v26_3, State.PLAY);
        PacketTypeRegistry v26_4 = PacketTypeRegistry.get(ExtraProtocolVersions.v26_4, State.PLAY);
        assertEquals(50, (int) v26_3.getId(PacketType.JoinGame));
        assertEquals(51, (int) v26_4.getId(PacketType.JoinGame));
        assertEquals(85, (int) v26_4.getId(PacketType.Respawn));
        assertEquals(47, (int) v26_4.getId(PacketType.ChunkData));
        assertEquals(36, (int) v26_4.getId(PacketType.EntityTeleport));
        assertEquals(116, (int) v26_4.getId(PacketType.UpdateTime));
        assertEquals(1, (int) v26_4.getId(PacketType.SpawnObject));
        assertEquals(46, (int) v26_4.getId(PacketType.KeepAlive));
        assertEquals(74, (int) v26_4.getId(PacketType.PlayerPositionRotation));
        assertEquals(121, (int) v26_4.getId(PacketType.Reconfigure));
        assertEquals(PacketType.JoinGame, v26_4.getType(51));
    }

    @Test
    public void v26_4OtherStatesUnchanged() {
        for (State state : new State[]{State.LOGIN, State.CONFIGURATION}) {
            PacketTypeRegistry v26_3 = PacketTypeRegistry.get(ProtocolVersion.v26_3, state);
            PacketTypeRegistry v26_4 = PacketTypeRegistry.get(ExtraProtocolVersions.v26_4, state);
            for (PacketType type : PacketType.values()) {
                assertEquals(type.toString(), v26_3.getId(type), v26_4.getId(type));
            }
        }
    }
}
