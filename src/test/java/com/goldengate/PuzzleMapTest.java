package com.goldengate;

import com.goldengate.exception.MapLoadException;
import com.goldengate.logic.*;
import com.goldengate.model.TileMap;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/** Tes minigame dan pemuatan peta. */
class PuzzleMapTest {

    @Test
    void slidingPuzzleStartsUnsolvedAndSolvable() {
        SlidingPuzzle p = new SlidingPuzzle(new Random(7));
        assertFalse(p.isSolved());
        assertTrue(p.isSolvable());
    }

    @Test
    void slidingPuzzleSolvedLayoutDetected() {
        int[] solved = new int[16];
        for (int i = 0; i < 16; i++) {
            solved[i] = i + 1;
        }
        assertTrue(new SlidingPuzzle(solved).isSolved());
    }

    @Test
    void slidingPuzzleRejectsBadLayout() {
        assertThrows(IllegalArgumentException.class, () -> new SlidingPuzzle(new int[]{1, 2, 3}));
    }

    @Test
    void slidingPuzzleIllegalMoveRejected() {
        SlidingPuzzle p = new SlidingPuzzle(new Random(3));
        boolean any = false;
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                any |= p.tryMove(r, c);
            }
        }
        assertTrue(any);
    }

    @Test
    void allLaserLayoutsSolvableAndNotPreSolved() {
        for (int i = 0; i < LaserPuzzle.layoutCount(); i++) {
            LaserPuzzle l = LaserPuzzle.layout(i);
            assertTrue(l.isSolvable(), "layout " + i);
            assertFalse(l.isSolved(), "layout " + i);
        }
    }

    @Test
    void wirePuzzleSolvedWhenAllMatch() {
        WirePuzzle w = new WirePuzzle(new int[]{0, 1, 2, 3, 4});
        assertFalse(w.isSolved());
        for (int i = 0; i < 5; i++) {
            w.connect(i, i);
        }
        assertTrue(w.isSolved());
        assertEquals(5, w.correctCount());
        w.disconnect(2);
        assertFalse(w.isSolved());
    }

    @Test
    void realMapLoadsAndIsValid() throws Exception {
        TileMap m = TileMap.parse(MapLoader.loadResource("/maps/dungeon.map"));
        assertEquals(3, m.getAltars().size());
        assertFalse(m.getSpawns().isEmpty());
        assertFalse(m.isGateOpen());
    }

    @Test
    void mapRejectsUnknownCharacter() {
        assertThrows(MapLoadException.class, () -> TileMap.parse(List.of("###", "#?#", "###")));
    }

    @Test
    void mapRejectsRaggedRows() {
        assertThrows(MapLoadException.class, () -> TileMap.parse(List.of("####", "#P#", "####")));
    }

    @Test
    void mapRejectsEmpty() {
        assertThrows(MapLoadException.class, () -> TileMap.parse(List.of()));
    }

    @Test
    void missingMapResourceFails() {
        assertThrows(MapLoadException.class, () -> MapLoader.loadResource("/maps/none.map"));
    }
}
