package UnitTests;

import cz.cvut.fel.pjv.keyquest_gameengine.Model.Tile;
import cz.cvut.fel.pjv.keyquest_gameengine.Model.TileMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TileMapTest {

    private TileMap tileMap;

    @Mock
    private Tile mockSolidTile;

    @Mock
    private Tile mockNonSolidTile;

    @Mock
    private Tile mockDeadlyTile;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Create a simple 3x3 tile map for testing
        int[][] mapData = {
                {0, 1, 2},
                {1, 2, 0},
                {2, 0, 1}
        };

        tileMap = new TileMap(mapData, 32, 32);

        // Setup mock behaviors
        // Solid tile: blocks movement, not deadly
        when(mockSolidTile.isSolid()).thenReturn(true);
        when(mockSolidTile.isDeadly()).thenReturn(false);

        // Non-solid tile: allows movement, not deadly
        when(mockNonSolidTile.isSolid()).thenReturn(false);
        when(mockNonSolidTile.isDeadly()).thenReturn(false);

        // Deadly tile: can be solid or non-solid, but always deadly
        when(mockDeadlyTile.isDeadly()).thenReturn(true);
    }

    @Test
    void getTileAt_ValidCoordinates_ReturnsTile() {
        // ARRANGE
        Map<Integer, Tile> tileDefinitions = new HashMap<>();
        tileDefinitions.put(0, mockNonSolidTile);
        tileDefinitions.put(1, mockSolidTile);
        tileDefinitions.put(2, mockDeadlyTile);

        tileMap.populateTileMap(tileDefinitions);

        // ACT
        Tile tile = tileMap.getTileAt(1, 0);

        // ASSERT
        assertNotNull(tile);
        assertEquals(mockSolidTile, tile);
    }

    @Test
    void getTileAt_OutOfBoundsCoordinates_ReturnsNull() {
        // ARRANGE
        Map<Integer, Tile> tileDefinitions = new HashMap<>();
        tileDefinitions.put(0, mockNonSolidTile);

        tileMap.populateTileMap(tileDefinitions);

        // ACT & ASSERT
        assertNull(tileMap.getTileAt(-1, 0)); // Negative x
        assertNull(tileMap.getTileAt(0, -1)); // Negative y
        assertNull(tileMap.getTileAt(3, 0));  // x beyond width
        assertNull(tileMap.getTileAt(0, 3));  // y beyond height
    }

    @Test
    void isSolidAt_SolidTile_ReturnsTrue() {
        // ARRANGE
        Map<Integer, Tile> tileDefinitions = new HashMap<>();
        tileDefinitions.put(0, mockNonSolidTile);
        tileDefinitions.put(1, mockSolidTile);

        tileMap.populateTileMap(tileDefinitions);

        // ACT & ASSERT
        assertTrue(tileMap.isSolidAt(0, 1)); // Position with solid tile (value 1)

        // Verify that isSolid() was called on the mock
        verify(mockSolidTile, atLeastOnce()).isSolid();
    }

    @Test
    void isSolidAt_OutOfBounds_ReturnsTrue() {
        // ARRANGE
        Map<Integer, Tile> tileDefinitions = new HashMap<>();
        tileDefinitions.put(0, mockNonSolidTile);

        tileMap.populateTileMap(tileDefinitions);

        // ACT & ASSERT
        // Out of bounds coordinates return true (treated as solid walls)
        assertTrue(tileMap.isSolidAt(-1, 0));
        assertTrue(tileMap.isSolidAt(10, 10));
    }

    @Test
    void populateTileMap_WithTileDefinitions_PopulatesCorrectly() {
        // ARRANGE
        Map<Integer, Tile> tileDefinitions = new HashMap<>();
        Tile tile0 = mock(Tile.class);
        Tile tile1 = mock(Tile.class);
        Tile tile2 = mock(Tile.class);

        tileDefinitions.put(0, tile0);
        tileDefinitions.put(1, tile1);
        tileDefinitions.put(2, tile2);

        // ACT
        tileMap.populateTileMap(tileDefinitions);

        // ASSERT - Test the map structure according to mapData
        assertEquals(tile0, tileMap.getTileAt(0, 0)); // mapData[0][0] = 0
        assertEquals(tile1, tileMap.getTileAt(1, 0)); // mapData[0][1] = 1
        assertEquals(tile2, tileMap.getTileAt(2, 0)); // mapData[0][2] = 2
    }

    @Test
    void isDeadlyAt_DeadlyTile_ReturnsTrue() {
        // ARRANGE
        Map<Integer, Tile> tileDefinitions = new HashMap<>();
        tileDefinitions.put(0, mockNonSolidTile);
        tileDefinitions.put(2, mockDeadlyTile);

        tileMap.populateTileMap(tileDefinitions);

        // ACT & ASSERT
        assertTrue(tileMap.isDeadlyAt(2, 0)); // Position with deadly tile
        assertFalse(tileMap.isDeadlyAt(0, 0)); // Position with non-deadly tile

        // Verify that isDeadly() was called
        verify(mockDeadlyTile, atLeastOnce()).isDeadly();
    }
}