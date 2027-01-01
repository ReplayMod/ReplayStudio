/*
 * Copyright (c) 2026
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
package com.replaymod.replaystudio.filter;

import com.google.gson.JsonObject;
import com.replaymod.replaystudio.PacketData;
import com.replaymod.replaystudio.Studio;
import com.replaymod.replaystudio.stream.IteratorStream;
import com.replaymod.replaystudio.stream.PacketStream;
import com.replaymod.replaystudio.studio.ReplayStudio;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.ServiceLoader;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class StreamFilterServiceTest {

    @Test
    public void loadAllServiceProviders() {
        Set<Class<? extends StreamFilter>> discoveredClasses = new HashSet<>();
        Set<String> discoveredNames = new HashSet<>();

        for (StreamFilter filter : ServiceLoader.load(StreamFilter.class)) {
            assertNotNull("ServiceLoader returned null StreamFilter", filter);
            discoveredClasses.add(filter.getClass());
            String name = filter.getName();
            assertNotNull("Filter name must not be null", name);
            assertTrue("Duplicate filter name: " + name, discoveredNames.add(name));
        }

        Set<Class<? extends StreamFilter>> expected = new HashSet<>(Arrays.asList(
                PacketCountFilter.class,
                RemoveFilter.class,
                SquashFilter.class,
                ChangeTimestampFilter.class,
                DimensionTracker.class
        ));
        assertEquals(expected, discoveredClasses);
    }

    @Test
    public void loadStreamFilterByName() {
        Studio studio = new ReplayStudio();

        assertFilterLoaded(studio, "packet_count", PacketCountFilter.class);
        assertFilterLoaded(studio, "remove", RemoveFilter.class);
        assertFilterLoaded(studio, "squash", SquashFilter.class);
        assertFilterLoaded(studio, "SQUASH", SquashFilter.class);
        assertFilterLoaded(studio, "timestamp", ChangeTimestampFilter.class);
        assertFilterLoaded(studio, "track_dimension", DimensionTracker.class);

        assertNull(studio.loadStreamFilter("nonexistent_filter"));
    }

    @Test
    public void squashFilterLoadedViaServiceCanInitializeAndRun() throws Exception {
        Studio studio = new ReplayStudio();
        StreamFilter filter = studio.loadStreamFilter("squash");
        assertTrue(filter instanceof SquashFilter);

        SquashFilter squash = (SquashFilter) filter;
        squash.init(studio, new JsonObject());

        PacketStream stream = new IteratorStream(new ArrayList<PacketData>().listIterator(), (PacketStream.FilterInfo) null);
        squash.onStart(stream);
        squash.onEnd(stream, 0L);

        SquashFilter copy = squash.copy();
        assertNotNull(copy);
        copy.release();
        squash.release();
    }

    @Test
    public void obsoleteFilterServiceFileRemoved() {
        assertNull(getClass().getClassLoader().getResource("META-INF/services/com.replaymod.replaystudio.filter.Filter"));
    }

    private void assertFilterLoaded(Studio studio, String name, Class<? extends StreamFilter> expectedClass) {
        StreamFilter first = studio.loadStreamFilter(name);
        StreamFilter second = studio.loadStreamFilter(name);
        assertNotNull("Expected filter to load: " + name, first);
        assertNotNull("Expected filter to load on second call: " + name, second);
        assertEquals(expectedClass, first.getClass());
        assertEquals(expectedClass, second.getClass());
        assertNotSame("loadStreamFilter should return a fresh instance", first, second);
    }
}
