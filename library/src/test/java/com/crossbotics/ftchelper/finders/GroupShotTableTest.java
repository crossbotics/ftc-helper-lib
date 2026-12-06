package com.crossbotics.ftchelper.finders;

import static org.junit.Assert.assertEquals;

import com.crossbotics.ftchelper.launcher.ShotTable;
import java.util.List;
import org.junit.Test;

/** The Group Shot Tuner's new table lines from the speed changes at its spots. */
public class GroupShotTableTest {

    private static ShotTable r1() {
        return new ShotTable().add(27, 2500).add(32, 2550).add(35, 2615).add(41, 2780).add(45, 2918);
    }

    @Test public void noChangeKeepsTheTable() {
        List<ShotTable.Shot> rows = GroupShotTunerOpMode.newTable(r1(), new double[] {27, 36, 45}, new double[] {0, 0, 0});
        assertEquals("{{27, 2500}, {32, 2550}, {35, 2615}, {41, 2780}, {45, 2918}}", GroupShotTunerOpMode.tableValue(rows, false));
    }

    @Test public void aChangeAtTheEndRowMovesTheRowsBetweenInProportion() {
        // 45 in: -2%. 36 in: 0. Row 41 is 5/9 of the way: -1.11%.
        List<ShotTable.Shot> rows = GroupShotTunerOpMode.newTable(r1(), new double[] {27, 36, 45}, new double[] {0, 0, -2});
        assertEquals("{{27, 2500}, {32, 2550}, {35, 2615}, {41, 2749}, {45, 2860}}", GroupShotTunerOpMode.tableValue(rows, false));
    }

    @Test public void aChangeAtASpotThatIsNotARowAddsThatRow() {
        // 36 in is between 35 (2615) and 41 (2780): 2642.5 in the table, +2% = 2695.
        List<ShotTable.Shot> rows = GroupShotTunerOpMode.newTable(r1(), new double[] {27, 36, 45}, new double[] {0, 2, 0});
        String v = GroupShotTunerOpMode.tableValue(rows, false);
        assertEquals(6, rows.size());
        assertEquals(36, rows.get(3).distance, 1e-9);
        assertEquals(Math.round(2642.5 * 1.02), rows.get(3).rpm, 1e-9);
        assertEquals("{27, 2500}", v.substring(1, 11));
    }

    @Test public void theChangeIsAStraightLineBetweenSpotsAndTheEndsPastThem() {
        double[] spots = {27, 36, 45}, ch = {-4, 0, 2};
        assertEquals(-4, GroupShotTunerOpMode.changeAt(20, spots, ch), 1e-9);
        assertEquals(-2, GroupShotTunerOpMode.changeAt(31.5, spots, ch), 1e-9);
        assertEquals(1, GroupShotTunerOpMode.changeAt(40.5, spots, ch), 1e-9);
        assertEquals(2, GroupShotTunerOpMode.changeAt(60, spots, ch), 1e-9);
    }
}
